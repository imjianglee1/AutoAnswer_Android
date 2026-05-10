package com.autoanswer.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.autoanswer.app.MainActivity
import com.autoanswer.app.R
import com.autoanswer.app.data.model.CaptureRegion
import com.autoanswer.app.data.repository.ConfigRepository
import kotlinx.coroutines.*
import java.nio.ByteBuffer

class CaptureService : Service() {

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private val handler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var configRepository: ConfigRepository

    private var isRunning = false
    private var isPaused = true
    private var singleShot = false
    private var scanJob: Job? = null

    private val captureListeners = mutableListOf<(Bitmap) -> Unit>()

    override fun onCreate() {
        super.onCreate()
        configRepository = ConfigRepository(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, -1)
                val data = intent.getParcelableExtra<Intent>(EXTRA_DATA)
                if (resultCode != -1 && data != null) {
                    startCapture(resultCode, data)
                }
            }
            ACTION_STOP -> stopCapture()
            ACTION_PAUSE -> isPaused = true
            ACTION_RESUME -> isPaused = false
            ACTION_SINGLE_SHOT -> singleShot = true
        }
        return START_STICKY
    }

    private fun startCapture(resultCode: Int, data: Intent) {
        val projectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjection = projectionManager.getMediaProjection(resultCode, data)

        if (mediaProjection == null) {
            stopSelf()
            return
        }

        setupImageReader()
        startForeground(NOTIFICATION_ID, createNotification())
        isRunning = true
        isPaused = false
        startScanLoop()
    }

    private fun setupImageReader() {
        val windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val metrics = DisplayMetrics()
        windowManager.defaultDisplay.getRealMetrics(metrics)

        val density = metrics.densityDpi
        val width = metrics.widthPixels
        val height = metrics.heightPixels

        imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)

        virtualDisplay = mediaProjection?.createVirtualDisplay(
            "AutoAnswerCapture",
            width, height, density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader?.surface, null, handler
        )
    }

    private fun startScanLoop() {
        scanJob = scope.launch {
            while (isRunning) {
                if (singleShot) {
                    singleShot = false
                    captureScreen()
                } else if (!isPaused) {
                    captureScreen()
                }
                val interval = (configRepository.getConfig().scanInterval * 1000).toLong()
                delay(interval.coerceAtLeast(500))
            }
        }
    }

    private suspend fun captureScreen() {
        val bitmap = withContext(Dispatchers.IO) {
            imageReader?.acquireLatestImage()?.use { image ->
                imageToBitmap(image)
            }
        }

        bitmap?.let { bmp ->
            val region = configRepository.getCaptureRegion()
            if (region.width > 0 && region.height > 0) {
                val cropped = cropBitmap(bmp, region)
                bmp.recycle()
                cropped?.let { croppedBmp ->
                    withContext(Dispatchers.Main) {
                        captureListeners.forEach { it(croppedBmp) }
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    captureListeners.forEach { it(bmp) }
                }
            }
        }
    }

    private fun imageToBitmap(image: Image): Bitmap? {
        val planes = image.planes
        val buffer: ByteBuffer = planes[0].buffer
        val pixelStride = planes[0].pixelStride
        val rowStride = planes[0].rowStride
        val rowPadding = rowStride - pixelStride * image.width

        val bitmap = Bitmap.createBitmap(
            image.width + rowPadding / pixelStride,
            image.height,
            Bitmap.Config.ARGB_8888
        )
        bitmap.copyPixelsFromBuffer(buffer)
        return bitmap
    }

    private fun cropBitmap(bitmap: Bitmap, region: CaptureRegion): Bitmap? {
        val rect = region.toRect()
        val safeLeft = rect.left.coerceIn(0, bitmap.width - 1)
        val safeTop = rect.top.coerceIn(0, bitmap.height - 1)
        val safeRight = rect.right.coerceIn(safeLeft + 1, bitmap.width)
        val safeBottom = rect.bottom.coerceIn(safeTop + 1, bitmap.height)
        val safeWidth = safeRight - safeLeft
        val safeHeight = safeBottom - safeTop

        if (safeWidth <= 0 || safeHeight <= 0) return null

        return Bitmap.createBitmap(bitmap, safeLeft, safeTop, safeWidth, safeHeight)
    }

    fun addCaptureListener(listener: (Bitmap) -> Unit) {
        captureListeners.add(listener)
    }

    fun removeCaptureListener(listener: (Bitmap) -> Unit) {
        captureListeners.remove(listener)
    }

    private fun stopCapture() {
        isRunning = false
        scanJob?.cancel()
        virtualDisplay?.release()
        imageReader?.close()
        mediaProjection?.stop()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onBind(intent: Intent?): IBinder? = LocalBinder()

    inner class LocalBinder : android.os.Binder() {
        fun getService(): CaptureService = this@CaptureService
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.channel_description)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_content))
            .setSmallIcon(android.R.drawable.ic_menu_search)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopCapture()
        scope.cancel()
    }

    companion object {
        private const val CHANNEL_ID = "autoanswer_channel"
        private const val NOTIFICATION_ID = 1
        const val ACTION_START = "action_start"
        const val ACTION_STOP = "action_stop"
        const val ACTION_PAUSE = "action_pause"
        const val ACTION_RESUME = "action_resume"
        const val ACTION_SINGLE_SHOT = "action_single_shot"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_DATA = "data"
    }
}
