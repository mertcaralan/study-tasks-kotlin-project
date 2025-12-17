package com.mertcaralan.hw2.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.widget.Toast
import com.mertcaralan.hw2.R
import kotlin.math.max

class ProgressBarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var completedCount: Int = 0
    private var totalCount: Int = 0
    private var showPercent: Boolean = true

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = resources.getColor(R.color.divider, null)
        style = Paint.Style.FILL
    }
    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = resources.getColor(R.color.purple_500, null)
        style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = resources.getColor(R.color.black, null)
        textSize = 32f
    }

    init {
        isClickable = true
        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.ProgressBarView)
            completedCount = typedArray.getInt(R.styleable.ProgressBarView_completedCount, 0)
            totalCount = typedArray.getInt(R.styleable.ProgressBarView_totalCount, 0)
            showPercent = typedArray.getBoolean(R.styleable.ProgressBarView_showPercent, true)
            typedArray.recycle()
        }
        setOnClickListener { togglePercent() }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val barHeight = height * 0.4f
        val top = (height - barHeight) / 2f
        val bottom = top + barHeight
        val radius = barHeight / 2f
        canvas.drawRoundRect(0f, top, width.toFloat(), bottom, radius, radius, backgroundPaint)

        val ratio = if (totalCount == 0) 0f else completedCount.toFloat() / max(totalCount, 1)
        val progressWidth = width * ratio
        canvas.drawRoundRect(0f, top, progressWidth, bottom, radius, radius, progressPaint)

        if (showPercent) {
            val percent = if (totalCount == 0) 0 else (ratio * 100).toInt()
            val label = resources.getString(R.string.progress_percent, percent)
            val textWidth = textPaint.measureText(label)
            val textX = (width - textWidth) / 2f
            val textY = (height / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
            canvas.drawText(label, textX, textY, textPaint)
        }
    }

    fun setData(completed: Int, total: Int) {
        completedCount = completed
        totalCount = total
        invalidate()
    }

    private fun togglePercent() {
        showPercent = !showPercent
        val message = if (showPercent) {
            context.getString(R.string.progress_show_percent)
        } else {
            context.getString(R.string.progress_hide_percent)
        }
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        invalidate()
    }
}

