package com.autoanswer.app

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.autoanswer.app.ai.DeepSeekSolver
import com.autoanswer.app.data.model.AnswerResult
import com.autoanswer.app.data.model.CaptureRegion
import com.autoanswer.app.data.repository.ConfigRepository
import com.autoanswer.app.databinding.ActivityMainBinding
import com.autoanswer.app.ocr.OCREngine
import com.autoanswer.app.service.CaptureService
import com.autoanswer.app.service.FloatingOverlayService
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var configRepository: ConfigRepository
    private var ocrEngine: OCREngine? = null
    private var aiSolver: DeepSeekSolver? = null

    private var captureService: CaptureService? = null
    private var overlayService: FloatingOverlayService? = null

    private var isScanning = false
    private var apiCount = 0
    private var hitCount = 0
    private var lastText = ""

    private val captureConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as CaptureService.LocalBinder
            captureService = binder.getService()
            captureService?.addCaptureListener { bitmap ->
                processCapture(bitmap)
            }
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            captureService = null
        }
    }

    private val overlayConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as FloatingOverlayService.LocalBinder
            overlayService = binder.getService()
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            overlayService = null
        }
    }

    private val projectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            startCaptureService(result.resultCode, result.data!!)
        } else {
            Toast.makeText(this, "需要屏幕录制权限", Toast.LENGTH_SHORT).show()
        }
    }

    private val regionSelectorLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            updateRegionInfo()
            overlayService?.showMessage("区域已更新")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configRepository = ConfigRepository(this)
        ocrEngine = OCREngine(this)

        initServices()
        setupButtons()
        updateRegionInfo()
        checkOverlayPermission()
    }

    private fun initServices() {
        bindService(
            Intent(this, FloatingOverlayService::class.java),
            overlayConnection,
            Context.BIND_AUTO_CREATE
        )
    }

    private fun setupButtons() {
        binding.btnToggle.setOnClickListener {
            if (isScanning) {
                stopScanning()
            } else {
                startScanning()
            }
        }

        binding.btnSelectRegion.setOnClickListener {
            val intent = Intent(this, RegionSelectorActivity::class.java)
            regionSelectorLauncher.launch(intent)
        }

        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.btnCaptureOnce.setOnClickListener {
            triggerSingleCapture()
        }
    }

    private fun startScanning() {
        if (!configRepository.hasValidApiKey()) {
            Toast.makeText(this, "请先设置 API Key", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, SettingsActivity::class.java))
            return
        }

        val config = configRepository.getConfig()
        aiSolver = DeepSeekSolver(
            apiKey = config.apiKey,
            baseUrl = config.baseUrl,
            model = config.model,
            enableSearch = config.enableSearch
        )

        val projectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projectionLauncher.launch(projectionManager.createScreenCaptureIntent())
    }

    private fun startCaptureService(resultCode: Int, data: Intent) {
        val serviceIntent = Intent(this, CaptureService::class.java).apply {
            action = CaptureService.ACTION_START
            putExtra(CaptureService.EXTRA_RESULT_CODE, resultCode)
            putExtra(CaptureService.EXTRA_DATA, data)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }

        bindService(serviceIntent, captureConnection, Context.BIND_AUTO_CREATE)

        isScanning = true
        updateUIState()
        overlayService?.updateStatus("连续扫描中 ▶")
    }

    private fun stopScanning() {
        isScanning = false
        captureService?.let {
            unbindService(captureConnection)
        }
        captureService = null

        val intent = Intent(this, CaptureService::class.java).apply {
            action = CaptureService.ACTION_STOP
        }
        stopService(intent)

        updateUIState()
        overlayService?.updateStatus("已暂停 ⏸")
        overlayService?.showMessage("已停止")
    }

    private fun triggerSingleCapture() {
        if (!configRepository.hasValidApiKey()) {
            Toast.makeText(this, "请先设置 API Key", Toast.LENGTH_LONG).show()
            return
        }

        if (!isScanning) {
            val config = configRepository.getConfig()
            aiSolver = DeepSeekSolver(
                apiKey = config.apiKey,
                baseUrl = config.baseUrl,
                model = config.model,
                enableSearch = config.enableSearch
            )

            val projectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            projectionLauncher.launch(projectionManager.createScreenCaptureIntent())
        } else {
            val intent = Intent(this, CaptureService::class.java).apply {
                action = CaptureService.ACTION_SINGLE_SHOT
            }
            startService(intent)
        }
        overlayService?.showMessage("正在识别...")
    }

    private fun processCapture(bitmap: android.graphics.Bitmap) {
        lifecycleScope.launch {
            try {
                val ocrResult = ocrEngine?.recognize(bitmap)
                bitmap.recycle()

                if (ocrResult == null || !ocrResult.isValid) {
                    return@launch
                }

                val current = ocrResult.rawText.take(50)
                if (current == lastText) {
                    return@launch
                }
                lastText = current

                val solver = aiSolver ?: return@launch
                val answer = solver.solve(ocrResult)

                if (answer.source == "DeepSeek") {
                    apiCount++
                } else if (answer.source == "本地库") {
                    hitCount++
                }

                overlayService?.showAnswer(answer)
                updateStats()

            } catch (e: Exception) {
                e.printStackTrace()
                overlayService?.showMessage("识别失败: ${e.message}")
            }
        }
    }

    private fun updateUIState() {
        binding.btnToggle.text = if (isScanning) "停止识别" else "开始识别"
        binding.tvStatus.text = if (isScanning) "扫描中..." else "准备就绪"
    }

    private fun updateStats() {
        val stats = "API: ${apiCount}次 | 本地: ${hitCount}次"
        binding.tvStats.text = stats
    }

    private fun updateRegionInfo() {
        val region = configRepository.getCaptureRegion()
        val info = if (region.width > 0 && region.height > 0) {
            "捕获区域: ${region.left},${region.top} ${region.width}x${region.height}"
        } else {
            "捕获区域: 未设置 (全屏)"
        }
        binding.tvRegionInfo.text = info
    }

    private fun checkOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ocrEngine?.close()
        try {
            unbindService(overlayConnection)
        } catch (e: Exception) {
            // ignore
        }
    }
}
