package com.example.health.ui.view

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.health.R

class DonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    
    private var progress: Float = 0f
    private var centerX: Float = 0f
    private var centerY: Float = 0f
    private var radius: Float = 0f
    
    private val strokeWidth = 20f
    private val innerRadius = 30f
    
    init {
        setupPaints()
    }
    
    private fun setupPaints() {
        // Background circle paint
        paint.color = ContextCompat.getColor(context, R.color.primary_60_dark)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = strokeWidth
        paint.strokeCap = Paint.Cap.ROUND
        
        // Text paint
        textPaint.color = ContextCompat.getColor(context, R.color.accent_10)
        textPaint.textSize = 24f
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.typeface = Typeface.DEFAULT_BOLD
    }
    
    fun setProgress(progressPercent: Float) {
        progress = progressPercent.coerceIn(0f, 100f)
        invalidate()
    }
    
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        centerX = w / 2f
        centerY = h / 2f
        radius = minOf(w, h) / 2f - strokeWidth / 2f
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        // Draw background circle
        canvas.drawCircle(centerX, centerY, radius, paint)
        
        // Draw progress arc
        if (progress > 0) {
            paint.color = ContextCompat.getColor(context, R.color.accent_10)
            val sweepAngle = (progress / 100f) * 360f
            val rectF = RectF(
                centerX - radius,
                centerY - radius,
                centerX + radius,
                centerY + radius
            )
            canvas.drawArc(rectF, -90f, sweepAngle, false, paint)
        }
        
        // Draw center text
        val textY = centerY - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText("${progress.toInt()}%", centerX, textY, textPaint)
    }
}
