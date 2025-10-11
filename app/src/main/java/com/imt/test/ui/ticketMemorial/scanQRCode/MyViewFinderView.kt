package com.imt.test.ui.ticketMemorial.scanQRCode

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Point
import android.graphics.Rect
import android.util.AttributeSet
import android.view.View
import com.imt.test.R

class MyViewFinderView : View {
    private val paint = Paint()

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(context, attrs, defStyle)

    override fun onDraw(canvas: Canvas) {
        val framingRect = createNewRect()
//        val paint = Paint()
        paint.setColor(Color.YELLOW)
        paint.strokeWidth = 2F
        canvas.drawLine(
            framingRect.left.toFloat(),
            framingRect.top.toFloat(),
            framingRect.right.toFloat(),
            framingRect.top.toFloat(),
            paint
        )
        canvas.drawLine(
            framingRect.left.toFloat(),
            framingRect.bottom.toFloat(),
            framingRect.right.toFloat(),
            framingRect.bottom.toFloat(),
            paint
        )
        canvas.drawLine(
            framingRect.left.toFloat(),
            framingRect.top.toFloat(),
            framingRect.left.toFloat(),
            framingRect.bottom.toFloat(),
            paint
        )
        canvas.drawLine(
            framingRect.right.toFloat(),
            framingRect.top.toFloat(),
            framingRect.right.toFloat(),
            framingRect.bottom.toFloat(),
            paint
        )
        val horizontal = (framingRect.top.toFloat() + framingRect.bottom.toFloat()) / 2
        canvas.drawLine(framingRect.left.toFloat(), horizontal, framingRect.left.toFloat() + 30F, horizontal, paint)
        canvas.drawLine(framingRect.right.toFloat(), horizontal, framingRect.right.toFloat() - 30F, horizontal, paint)
        val vertical = (framingRect.right.toFloat() + framingRect.left.toFloat()) / 2
        canvas.drawLine(vertical, framingRect.bottom.toFloat(), vertical, framingRect.bottom.toFloat() - 30F, paint)
        canvas.drawLine(vertical, framingRect.top.toFloat(), vertical, framingRect.top.toFloat() + 30F, paint)
    }

    private fun createNewRect(): Rect {
        val viewResolution = Point(this.width, this.height)
        val size = resources.getDimension(R.dimen.size_viewfinder).toInt()

        val leftOffset = (viewResolution.x - size) / 2
        val topOffset = (viewResolution.y - size) / 2
        return Rect(
            leftOffset,
            topOffset,
            leftOffset + size,
            topOffset + size
        )
    }
}