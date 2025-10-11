package com.imt.test.common.extension

import android.annotation.SuppressLint
import android.view.View
import android.view.ViewGroup
import android.view.MotionEvent


fun View.setOnSingleClickListener(action: (View) -> Unit) {
    setOnClickListener { view ->
        view.isClickable = false
        action(view)
        view.postDelayed({
            view.isClickable = true
        }, 300L)
    }
}

@SuppressLint("ClickableViewAccessibility")
fun View.setOnDoubleClickListener(action: (View) -> Unit) {
    var lastTouchTime = -1L
    setOnTouchListener { view, motionEvent ->
        if (motionEvent.action == MotionEvent.ACTION_DOWN) {
            val thisTime = System.currentTimeMillis()
            if (thisTime - lastTouchTime < 250) {
                // Double click
                lastTouchTime = -1L
                action(view)
            } else {
                // too slow
                lastTouchTime = thisTime
            }
        }
        false
    }
}

fun View.setOnCustomClickListener(actionSingle: (View) -> Unit, actionDouble: (View) -> Unit) {
    var lastTouchTime = -1L
    setOnClickListener {
        val thisTime = System.currentTimeMillis()
        if (thisTime - lastTouchTime < 200) {
            // Double click
            lastTouchTime = -1L
            actionDouble(it)
        } else {
            // too slow
            lastTouchTime = thisTime
            actionSingle(it)
        }
    }
}

fun View.show() {
    visibility = View.VISIBLE
}

fun View.hide() {
    visibility = View.INVISIBLE
}

fun View.gone() {
    visibility = View.GONE
}

fun View.setMargins(left: Int, top: Int, right: Int, bottom: Int) {
    if (layoutParams is ViewGroup.MarginLayoutParams) {
        val marginLayoutParams = layoutParams as ViewGroup.MarginLayoutParams
        marginLayoutParams.setMargins(left, top, right, bottom)
        requestLayout()
    }
}

fun View.setHeight(height: Double) {
    if (layoutParams is ViewGroup.MarginLayoutParams) {
        val llp = layoutParams as ViewGroup.MarginLayoutParams
        llp.height = height.toInt()
        requestLayout()
    }
}