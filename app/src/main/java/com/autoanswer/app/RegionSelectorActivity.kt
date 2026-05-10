package com.autoanswer.app

import android.app.Activity
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import com.autoanswer.app.data.model.CaptureRegion
import com.autoanswer.app.data.repository.ConfigRepository

class RegionSelectorActivity : Activity() {

    private lateinit var selectionView: View
    private lateinit var hintText: TextView
    private lateinit var coordText: TextView
    private lateinit var container: FrameLayout
    private lateinit var configRepository: ConfigRepository

    private var startX = 0f
    private var startY = 0f
    private var endX = 0f
    private var endY = 0f
    private var isSelecting = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        configRepository = ConfigRepository(this)

        container = FrameLayout(this).apply {
            setBackgroundResource(R.drawable.bg_region_selector)
        }

        hintText = TextView(this).apply {
            text = "按住屏幕框选区域\n松开确认选择"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 16f
            setPadding(40, 30, 40, 30)
            setBackgroundColor(0xCC000000.toInt())
        }

        coordText = TextView(this).apply {
            text = ""
            setTextColor(0xFF00FF88.toInt())
            textSize = 14f
            setPadding(30, 20, 30, 20)
            setBackgroundColor(0xCC000000.toInt())
            visibility = View.GONE
        }

        selectionView = View(this).apply {
            setBackgroundResource(R.drawable.bg_selection_rect)
            visibility = View.GONE
        }

        container.addView(selectionView)
        container.addView(hintText)
        container.addView(coordText)

        setContentView(container)

        hintText.x = 50f
        hintText.y = 100f
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                startX = event.rawX
                startY = event.rawY
                endX = startX
                endY = startY
                isSelecting = true
                selectionView.visibility = View.VISIBLE
                coordText.visibility = View.VISIBLE
                updateSelection()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (isSelecting) {
                    endX = event.rawX
                    endY = event.rawY
                    updateSelection()
                    updateCoordinateText(event.rawX, event.rawY)
                    return true
                }
            }
            MotionEvent.ACTION_UP -> {
                if (isSelecting) {
                    endX = event.rawX
                    endY = event.rawY
                    isSelecting = false
                    saveRegion()
                    return true
                }
            }
        }
        return super.onTouchEvent(event)
    }

    private fun updateSelection() {
        val left = minOf(startX, endX)
        val top = minOf(startY, endY)
        val right = maxOf(startX, endX)
        val bottom = maxOf(startY, endY)

        selectionView.layoutParams = FrameLayout.LayoutParams(
            (right - left).toInt().coerceAtLeast(1),
            (bottom - top).toInt().coerceAtLeast(1)
        ).apply {
            setMargins(left.toInt(), top.toInt(), 0, 0)
        }
        selectionView.requestLayout()
    }

    private fun updateCoordinateText(touchX: Float, touchY: Float) {
        val left = minOf(startX, endX).toInt()
        val top = minOf(startY, endY).toInt()
        val width = kotlin.math.abs(endX - startX).toInt()
        val height = kotlin.math.abs(endY - startY).toInt()

        coordText.text = "X: $left  Y: $top  W: $width  H: $height"
        coordText.x = touchX + 20
        coordText.y = touchY + 20
    }

    private fun saveRegion() {
        val left = minOf(startX, endX).toInt().coerceAtLeast(0)
        val top = minOf(startY, endY).toInt().coerceAtLeast(0)
        val width = kotlin.math.abs(endX - startX).toInt()
        val height = kotlin.math.abs(endY - startY).toInt()

        if (width < 10 || height < 10) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }

        val region = CaptureRegion(left, top, width, height)
        configRepository.saveCaptureRegion(region)

        val resultIntent = Intent().putExtra("region", region)
        setResult(RESULT_OK, resultIntent)
        finish()
    }
}
