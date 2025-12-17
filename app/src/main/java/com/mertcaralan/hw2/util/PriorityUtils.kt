package com.mertcaralan.hw2.util

import android.content.Context
import androidx.annotation.ColorInt
import androidx.core.content.ContextCompat
import com.mertcaralan.hw2.R

object PriorityUtils {
    const val PRIORITY_LOW = 1
    const val PRIORITY_MEDIUM = 2
    const val PRIORITY_HIGH = 3

    fun toLabel(context: Context, priority: Int): String {
        return when (priority) {
            PRIORITY_LOW -> context.getString(R.string.priority_low)
            PRIORITY_MEDIUM -> context.getString(R.string.priority_medium)
            else -> context.getString(R.string.priority_high)
        }
    }

    @ColorInt
    fun toColor(context: Context, priority: Int): Int {
        return when (priority) {
            PRIORITY_LOW -> ContextCompat.getColor(context, R.color.priority_low)
            PRIORITY_MEDIUM -> ContextCompat.getColor(context, R.color.priority_medium)
            else -> ContextCompat.getColor(context, R.color.priority_high)
        }
    }
}

