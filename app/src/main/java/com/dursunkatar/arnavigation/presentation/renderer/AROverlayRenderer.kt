package com.dursunkatar.arnavigation.presentation.renderer

import android.content.Context
import android.graphics.*
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.dursunkatar.arnavigation.domain.model.NavigationState
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

@Singleton
class AROverlayRenderer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var surfaceView: SurfaceView? = null
    private var currentState: NavigationState = NavigationState.Idle
    private var formattedDistance: String = ""

    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(220, 0, 200, 255)
        style = Paint.Style.FILL
        strokeWidth = 8f
    }

    private val arrowStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private val distancePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 56f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        setShadowLayer(8f, 2f, 2f, Color.BLACK)
    }

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(140, 0, 0, 0)
        style = Paint.Style.FILL
    }

    private val calibrationPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.YELLOW
        textSize = 36f
        textAlign = Paint.Align.CENTER
        setShadowLayer(4f, 1f, 1f, Color.BLACK)
    }

    private val arrivedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(220, 0, 255, 100)
        textSize = 72f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        setShadowLayer(12f, 2f, 2f, Color.BLACK)
    }

    fun attachSurface(sv: SurfaceView) {
        surfaceView = sv
    }

    fun detachSurface() {
        surfaceView = null
    }

    fun updateState(state: NavigationState, distanceText: String = "") {
        currentState = state
        formattedDistance = distanceText
        render()
    }

    private fun render() {
        val sv = surfaceView ?: return
        if (!sv.holder.surface.isValid) return

        val canvas = sv.holder.lockCanvas() ?: return
        try {
            canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            when (val state = currentState) {
                is NavigationState.Navigating -> drawNavigating(canvas, state)
                is NavigationState.Arrived -> drawArrived(canvas)
                is NavigationState.Error -> drawError(canvas, state.message)
                else -> { /* Idle — draw nothing */ }
            }
        } finally {
            sv.holder.unlockCanvasAndPost(canvas)
        }
    }

    private fun drawNavigating(canvas: Canvas, state: NavigationState.Navigating) {
        val w = canvas.width.toFloat()
        val h = canvas.height.toFloat()
        val cx = w / 2f
        val cy = h / 2f

        val angleRadians = Math.toRadians(state.relativeAngle.toDouble())
        val maxOffset = w * 0.35f
        val offsetX = (sin(angleRadians) * maxOffset).toFloat().coerceIn(-maxOffset, maxOffset)
        val arrowCx = cx + offsetX
        val arrowCy = cy

        drawArrow(canvas, arrowCx, arrowCy, 120f, state.relativeAngle)

        val labelY = arrowCy + 160f
        val labelText = formattedDistance.ifEmpty { "${state.distance.meters.toInt()} m" }

        val textBounds = Rect()
        distancePaint.getTextBounds(labelText, 0, labelText.length, textBounds)
        val padding = 20f
        val pillRect = RectF(
            arrowCx - textBounds.width() / 2f - padding,
            labelY - textBounds.height() - padding,
            arrowCx + textBounds.width() / 2f + padding,
            labelY + padding
        )
        canvas.drawRoundRect(pillRect, 16f, 16f, backgroundPaint)
        canvas.drawText(labelText, arrowCx, labelY, distancePaint)

        if (state.sensorData.accuracy < 2) {
            canvas.drawText("⚠ Calibration needed", cx, h - 80f, calibrationPaint)
        }
    }

    private fun drawArrow(canvas: Canvas, cx: Float, cy: Float, size: Float, angleDegrees: Float) {
        val path = Path()
        val tipX = 0f
        val tipY = -size
        val leftX = -size * 0.45f
        val leftY = size * 0.4f
        val rightX = size * 0.45f
        val rightY = size * 0.4f
        val notchLeftX = -size * 0.2f
        val notchY = size * 0.1f
        val notchRightX = size * 0.2f

        path.moveTo(tipX, tipY)
        path.lineTo(rightX, rightY)
        path.lineTo(notchRightX, notchY)
        path.lineTo(notchLeftX, notchY)
        path.lineTo(leftX, leftY)
        path.close()

        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(angleDegrees)
        canvas.drawPath(path, arrowPaint)
        canvas.drawPath(path, arrowStrokePaint)
        canvas.restore()
    }

    private fun drawArrived(canvas: Canvas) {
        val cx = canvas.width / 2f
        val cy = canvas.height / 2f
        canvas.drawText("✓", cx, cy, arrivedPaint)
        canvas.drawText("Arrived!", cx, cy + 90f, arrivedPaint)
    }

    private fun drawError(canvas: Canvas, message: String) {
        val cx = canvas.width / 2f
        val cy = canvas.height / 2f
        val errorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.RED
            textSize = 40f
            textAlign = Paint.Align.CENTER
            setShadowLayer(8f, 2f, 2f, Color.BLACK)
        }
        canvas.drawText("⚠ $message", cx, cy, errorPaint)
    }
}
