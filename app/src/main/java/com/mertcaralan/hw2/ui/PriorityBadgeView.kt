package com.mertcaralan.hw2.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.util.AttributeSet
import android.view.View
import android.widget.Toast
import com.mertcaralan.hw2.R
import com.mertcaralan.hw2.util.PriorityUtils

class PriorityBadgeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var priorityLevel: Int = PriorityUtils.PRIORITY_LOW
    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = resources.getColor(R.color.white, null)
        textSize = 36f
        textAlign = Paint.Align.CENTER
    }
    private val textBounds = Rect()

    init {
        isClickable = true
        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.PriorityBadgeView)
            priorityLevel =
                typedArray.getInt(R.styleable.PriorityBadgeView_priorityLevel, PriorityUtils.PRIORITY_LOW)
            typedArray.recycle()
        }
        setOnClickListener { cyclePriority() }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val diameter = width.coerceAtMost(height).toFloat()
        val radius = diameter / 2f
        val centerX = width / 2f
        val centerY = height / 2f
        circlePaint.color = PriorityUtils.toColor(context, priorityLevel)
        canvas.drawCircle(centerX, centerY, radius, circlePaint)

        val label = when (priorityLevel) {
            PriorityUtils.PRIORITY_LOW -> context.getString(R.string.priority_low).first().toString()
            PriorityUtils.PRIORITY_MEDIUM -> context.getString(R.string.priority_medium).first().toString()
            else -> context.getString(R.string.priority_high).first().toString()
        }
        textPaint.getTextBounds(label, 0, label.length, textBounds)
        val textY = centerY + textBounds.height() / 2f
        canvas.drawText(label, centerX, textY, textPaint)
    }

    fun setPriorityLevel(level: Int) {
        priorityLevel = level
        invalidate()
    }

    fun getPriorityLevel(): Int = priorityLevel

    private fun cyclePriority() {
        priorityLevel = when (priorityLevel) {
            PriorityUtils.PRIORITY_LOW -> PriorityUtils.PRIORITY_MEDIUM
            PriorityUtils.PRIORITY_MEDIUM -> PriorityUtils.PRIORITY_HIGH
            else -> PriorityUtils.PRIORITY_LOW
        }
        Toast.makeText(context, PriorityUtils.toLabel(context, priorityLevel), Toast.LENGTH_SHORT).show()
        invalidate()
    }
}

