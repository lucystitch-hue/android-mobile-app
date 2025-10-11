package com.imt.test.common.ui

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.recyclerview.widget.RecyclerView

class NoDragRecyclerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : RecyclerView(context, attrs, defStyle) {

    var isDragEnabled: Boolean = true

    override fun onInterceptTouchEvent(e: MotionEvent?): Boolean {
        // Only intercept touch events if dragging is disabled
        return if (isDragEnabled) super.onInterceptTouchEvent(e) else false
    }

    override fun onTouchEvent(e: MotionEvent?): Boolean {
        // Only process touch events if dragging is enabled
        return if (isDragEnabled) super.onTouchEvent(e) else false
    }
}