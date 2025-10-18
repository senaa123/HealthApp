package com.example.health.ui.view

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.health.R
import java.text.SimpleDateFormat
import java.util.*

class ProgressGraphView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pointPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    
    private var progressData: List<Float> = emptyList()
    private var maxValue: Float = 100f
    private var minValue: Float = 0f
    
    private val padding = 60f
    private val pointRadius = 8f
    private val lineWidth = 4f
    
    init {
        setupPaints()
    }
    
    private fun setupPaints() {
        // Line paint
        linePaint.color = ContextCompat.getColor(context, R.color.colorPrimary)
        linePaint.strokeWidth = lineWidth
        linePaint.style = Paint.Style.STROKE
        linePaint.strokeCap = Paint.Cap.ROUND
        linePaint.strokeJoin = Paint.Join.ROUND
        
        // Point paint
        pointPaint.color = ContextCompat.getColor(context, R.color.colorPrimary)
        pointPaint.style = Paint.Style.FILL
        
        // Text paint
        textPaint.color = ContextCompat.getColor(context, android.R.color.darker_gray)
        textPaint.textSize = 32f
        textPaint.textAlign = Paint.Align.CENTER
        
        // Grid paint
        gridPaint.color = ContextCompat.getColor(context, android.R.color.darker_gray)
        gridPaint.strokeWidth = 2f
        gridPaint.alpha = 50
    }
    
    fun setProgressData(data: List<Float>, maxVal: Float = 100f, minVal: Float = 0f) {
        progressData = data
        maxValue = maxVal
        minValue = minVal
        invalidate()
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        if (progressData.isEmpty()) return
        
        val width = width.toFloat()
        val height = height.toFloat()
        val graphWidth = width - 2 * padding
        val graphHeight = height - 2 * padding
        
        // Draw grid lines
        drawGrid(canvas, width, height, graphWidth, graphHeight)
        
        // Draw progress line
        drawProgressLine(canvas, graphWidth, graphHeight)
        
        // Draw labels
        drawLabels(canvas, width, height, graphWidth, graphHeight)
    }
    
    private fun drawGrid(canvas: Canvas, width: Float, height: Float, graphWidth: Float, graphHeight: Float) {
        // Horizontal grid lines
        for (i in 0..4) {
            val y = padding + (graphHeight / 4) * i
            canvas.drawLine(padding, y, width - padding, y, gridPaint)
        }
        
        // Vertical grid lines (every 5 days)
        for (i in 0..6) {
            val x = padding + (graphWidth / 6) * i
            canvas.drawLine(x, padding, x, height - padding, gridPaint)
        }
    }
    
    private fun drawProgressLine(canvas: Canvas, graphWidth: Float, graphHeight: Float) {
        if (progressData.size < 2) return
        
        val path = Path()
        val pointCount = progressData.size
        val stepX = graphWidth / (pointCount - 1)
        
        // Create path
        for (i in progressData.indices) {
            val x = padding + i * stepX
            val normalizedValue = (progressData[i] - minValue) / (maxValue - minValue)
            val y = padding + graphHeight - (normalizedValue * graphHeight)
            
            if (i == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }
        
        // Draw line
        canvas.drawPath(path, linePaint)
        
        // Draw points
        for (i in progressData.indices) {
            val x = padding + i * stepX
            val normalizedValue = (progressData[i] - minValue) / (maxValue - minValue)
            val y = padding + graphHeight - (normalizedValue * graphHeight)
            
            canvas.drawCircle(x, y, pointRadius, pointPaint)
        }
    }
    
    private fun drawLabels(canvas: Canvas, width: Float, height: Float, graphWidth: Float, graphHeight: Float) {
        // Y-axis labels (percentage)
        for (i in 0..4) {
            val y = padding + (graphHeight / 4) * i
            val value = maxValue - (maxValue - minValue) * (i / 4f)
            val text = "${value.toInt()}%"
            
            val textBounds = Rect()
            textPaint.getTextBounds(text, 0, text.length, textBounds)
            canvas.drawText(text, padding - 20, y + textBounds.height() / 2, textPaint)
        }
        
        // X-axis labels (days)
        val pointCount = progressData.size
        val stepX = graphWidth / (pointCount - 1)
        
        for (i in 0 until pointCount step 5) {
            val x = padding + i * stepX
            val dayText = "Day ${i + 1}"
            canvas.drawText(dayText, x, height - padding + 40, textPaint)
        }
    }
}
