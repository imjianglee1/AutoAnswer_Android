package com.autoanswer.app.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import com.autoanswer.app.R
import com.autoanswer.app.data.model.AnswerResult

class FloatingOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private val handler = Handler(Looper.getMainLooper())

    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var isDragging = false

    private lateinit var tvAnswer: TextView
    private lateinit var tvDetail: TextView
    private lateinit var tvSource: TextView
    private lateinit var tvStatus: TextView

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createOverlayView()
    }

    private fun createOverlayView() {
        overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_floating, null)

        tvAnswer = overlayView!!.findViewById(R.id.tvAnswer)
        tvDetail = overlayView!!.findViewById(R.id.tvDetail)
        tvSource = overlayView!!.findViewById(R.id.tvSource)
        tvStatus = overlayView!!.findViewById(R.id.tvOverlayStatus)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 50
            y = 200
        }

        overlayView?.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    isDragging = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (kotlin.math.abs(dx) > 10 || kotlin.math.abs(dy) > 10) {
                        isDragging = true
                    }
                    params.x = initialX + dx
                    params.y = initialY + dy
                    windowManager?.updateViewLayout(overlayView, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!isDragging) {
                        overlayView?.performClick()
                    }
                    true
                }
                else -> false
            }
        }

        overlayView?.setOnClickListener {
            // 点击可以展开/收起详情
        }

        windowManager?.addView(overlayView, params)
    }

    fun showAnswer(result: AnswerResult) {
        handler.post {
            tvAnswer.text = "答案：${result.answer}"
            tvDetail.text = result.detail
            tvSource.text = "[${result.source}]"

            // 5秒后清除详情
            handler.removeCallbacksAndMessages(null)
            handler.postDelayed({
                tvDetail.text = ""
                tvSource.text = ""
            }, 5000)
        }
    }

    fun showMessage(message: String) {
        handler.post {
            tvDetail.text = message
            handler.removeCallbacksAndMessages(null)
            handler.postDelayed({
                tvDetail.text = ""
            }, 3000)
        }
    }

    fun updateStatus(status: String) {
        handler.post {
            tvStatus.text = status
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = LocalBinder()

    inner class LocalBinder : android.os.Binder() {
        fun getService(): FloatingOverlayService = this@FloatingOverlayService
    }

    override fun onDestroy() {
        super.onDestroy()
        overlayView?.let {
            windowManager?.removeView(it)
        }
    }
}
