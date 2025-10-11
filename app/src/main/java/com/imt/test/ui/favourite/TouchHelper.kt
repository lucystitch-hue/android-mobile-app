package com.imt.test.ui.favourite

import android.annotation.SuppressLint
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.imt.test.R
import com.imt.test.common.ui.ButtonsState
import com.imt.test.common.ui.SwipeControllerActions

//@SuppressLint("ClickableViewAccessibility")
//abstract class SwipeHelper(
//    private val recyclerView: RecyclerView
//) : ItemTouchHelper.SimpleCallback(
//    ItemTouchHelper.ACTION_STATE_IDLE, ItemTouchHelper.LEFT
//) {
//    private var swipedPosition = -1
//    private val buttonsBuffer: MutableMap<Int, List<UnderlayButton>> = mutableMapOf()
//    private val recoverQueue = object : LinkedList<Int>() {
//        override fun add(element: Int): Boolean {
//            if (contains(element)) return false
//            return super.add(element)
//        }
//    }
//
//    init {
//        recyclerView.setOnTouchListener { _, event ->
//            if (swipedPosition < 0) return@setOnTouchListener false
//            buttonsBuffer[swipedPosition]?.forEach { it.handle(event) }
//            recoverQueue.add(swipedPosition)
//            swipedPosition = -1
//            recoverSwipedItem()
//            true
//        }
//    }
//
//    private fun recoverSwipedItem() {
//        while (!recoverQueue.isEmpty()) {
//            val position = recoverQueue.poll() ?: return
//            recyclerView.adapter?.notifyItemChanged(position)
//        }
//    }
//
//    private fun drawButtons(
//        canvas: Canvas, buttons: List<UnderlayButton>, itemView: View, dX: Float
//    ) {
//        var right = itemView.right
//        buttons.forEach { button ->
//            val width = button.intrinsicWidth / buttons.intrinsicWidth() * abs(dX)
//            val left = right - width
//            button.draw(
//                canvas, RectF(left, itemView.top.toFloat(), right.toFloat(), itemView.bottom.toFloat())
//            )
//
//            right = left.toInt()
//        }
//    }
//
//    override fun onChildDraw(
//        c: Canvas,
//        recyclerView: RecyclerView,
//        viewHolder: RecyclerView.ViewHolder,
//        dX: Float,
//        dY: Float,
//        actionState: Int,
//        isCurrentlyActive: Boolean
//    ) {
//        val position = viewHolder.bindingAdapterPosition
//        var maxDX = dX
//        val itemView = viewHolder.itemView
//
//        if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
//            if (dX < 0) {
//                if (!buttonsBuffer.containsKey(position)) {
//                    buttonsBuffer[position] = instantiateUnderlayButton(position)
//                }
//
//                val buttons = buttonsBuffer[position] ?: return
//                if (buttons.isEmpty()) return
//                maxDX = max(-buttons.intrinsicWidth(), dX)
//                drawButtons(c, buttons, itemView, maxDX)
//            }
//        }
//
//        super.onChildDraw(
//            c, recyclerView, viewHolder, maxDX, dY, actionState, isCurrentlyActive
//        )
//    }
//
//    override fun onMove(
//        recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder
//    ): Boolean {
//        return false
//    }
//
//    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
//        val position = viewHolder.bindingAdapterPosition
//        if (swipedPosition != position) recoverQueue.add(swipedPosition)
//        swipedPosition = position
//        recoverSwipedItem()
//    }
//
//    abstract fun instantiateUnderlayButton(position: Int): List<UnderlayButton>
//
//    //region UnderlayButton
//    interface UnderlayButtonClickListener {
//        fun onClick()
//    }
//
//    class UnderlayButton(
//        private val context: Context,
//        private val title: String,
//        textSize: Float,
//        @ColorRes private val colorRes: Int,
//        private val clickListener: UnderlayButtonClickListener
//    ) {
//        private var clickableRegion: RectF? = null
//        private val textSizeInPixel: Float = textSize * context.resources.displayMetrics.density // dp to px
//        private val horizontalPadding = 50.0f
//        val intrinsicWidth: Float
//
//        init {
//            val paint = Paint()
//            paint.textSize = textSizeInPixel
//            paint.typeface = Typeface.DEFAULT_BOLD
//            paint.textAlign = Paint.Align.LEFT
//            val titleBounds = Rect()
//            paint.getTextBounds(title, 0, title.length, titleBounds)
//            intrinsicWidth = titleBounds.width() + 2 * horizontalPadding
//        }
//
//        fun draw(canvas: Canvas, rect: RectF) {
//            val paint = Paint()
//
//            // Draw background
//            paint.color = ContextCompat.getColor(context, colorRes)
//            canvas.drawRect(rect, paint)
//
//            // Draw title
//            paint.color = ContextCompat.getColor(context, android.R.color.white)
//            paint.textSize = textSizeInPixel
//            paint.typeface = Typeface.DEFAULT_BOLD
//            paint.textAlign = Paint.Align.LEFT
//
//            val titleBounds = Rect()
//            paint.getTextBounds(title, 0, title.length, titleBounds)
//
//            val y = rect.height() / 2 + titleBounds.height() / 2 - titleBounds.bottom
//            canvas.drawText(title, rect.left + horizontalPadding, rect.top + y, paint)
//
//            clickableRegion = rect
//        }
//
//        fun handle(event: MotionEvent) {
//            clickableRegion?.let {
//                if (it.contains(event.x, event.y)) {
//                    clickListener.onClick()
//                }
//            }
//        }
//    }
//    //endregion
//}
//
//private fun List<SwipeHelper.UnderlayButton>.intrinsicWidth(): Float {
//    if (isEmpty()) return 0.0f
//    return map { it.intrinsicWidth }.reduce { acc, fl -> acc + fl }
//}


internal class SwipeControllerFav(
    private val callback: (Int) -> Unit,
    private val recyclerView: RecyclerView,
    buttonsActions: SwipeControllerActions
) : ItemTouchHelper.Callback() {
    private var swipeBack = false
    private var buttonShowedState = ButtonsState.GONE
    private var buttonInstance: RectF? = null
    private var currentItemViewHolder: RecyclerView.ViewHolder? = null
    private var buttonsActions: SwipeControllerActions? = null
    private val buttonWidth = recyclerView.context.resources.getDimension(R.dimen.width_fav_delete_btn)

    init {
        this.buttonsActions = buttonsActions
    }

    override fun getMovementFlags(
        recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder
    ): Int {
        return makeMovementFlags(0, ItemTouchHelper.LEFT)
    }

    override fun convertToAbsoluteDirection(flags: Int, layoutDirection: Int): Int {
        if (swipeBack) {
            swipeBack = buttonShowedState != ButtonsState.GONE
            return 0
        }
        return super.convertToAbsoluteDirection(flags, layoutDirection)
    }

    override fun onMove(
        recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder
    ): Boolean {
        return false
    }

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}

    override fun onChildDraw(
        c: Canvas,
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dX: Float,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean
    ) {
//        var deltaX = dX
        var deltaX = maxOf(dX, -buttonWidth - 0.1F)
        if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
            if (buttonShowedState != ButtonsState.GONE) {
                if (buttonShowedState == ButtonsState.LEFT_VISIBLE) deltaX = deltaX.coerceAtLeast(buttonWidth)
                if (buttonShowedState == ButtonsState.RIGHT_VISIBLE) deltaX = deltaX.coerceAtMost(-buttonWidth)
                super.onChildDraw(
                    c, recyclerView, viewHolder, deltaX, dY, actionState, isCurrentlyActive
                )
            } else {
                setTouchListener(
                    c, recyclerView, viewHolder, deltaX, dY, actionState, false
                )
                currentItemViewHolder?.let {
                    if (it != viewHolder) callback.invoke(it.bindingAdapterPosition)
                }
            }
        }
        if (buttonShowedState == ButtonsState.GONE) {
            super.onChildDraw(c, recyclerView, viewHolder, deltaX, dY, actionState, false)
        }
        currentItemViewHolder?.let {
            if (it != viewHolder) callback.invoke(it.bindingAdapterPosition)
        }
        currentItemViewHolder = viewHolder
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setTouchListener(
        c: Canvas,
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dX: Float,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean
    ) {
//        (viewHolder.itemView as? CardView)?.radius =
//            recyclerView.context.resources.getDimension(R.dimen.radius_fav_item)
        recyclerView.setOnTouchListener { _, event ->
            swipeBack = event.action == MotionEvent.ACTION_CANCEL || event.action == MotionEvent.ACTION_UP
            if (swipeBack) {
                if (dX < -buttonWidth) buttonShowedState =
                    ButtonsState.RIGHT_VISIBLE else if (dX > buttonWidth) buttonShowedState = ButtonsState.LEFT_VISIBLE
                if (buttonShowedState != ButtonsState.GONE) {
                    setTouchDownListener(
                        c, recyclerView, viewHolder, dY, actionState, isCurrentlyActive
                    )
                    setItemsClickable(recyclerView, false)
                }
//                else {
//                    Log.d("SwipeControllerFave", "Incomplete Swipe")
//                    Handler(Looper.getMainLooper()).postDelayed({
//                        (viewHolder.itemView as? CardView)?.radius = 0F
//                    }, 250L)
//                }
            }
            false
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setTouchDownListener(
        c: Canvas,
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean
    ) {
        recyclerView.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                setTouchUpListener(
                    c, recyclerView, viewHolder, dY, actionState, isCurrentlyActive
                )
            }
            false
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setTouchUpListener(
        c: Canvas,
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean
    ) {
        recyclerView.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                super@SwipeControllerFav.onChildDraw(
                    c, recyclerView, viewHolder, 0f, dY, actionState, isCurrentlyActive
                )
                recyclerView.setOnTouchListener { _, _ -> false }
                setItemsClickable(recyclerView, true)
                if (swipeBack) currentItemViewHolder?.let {
                    callback.invoke(it.bindingAdapterPosition)
                }
                swipeBack = false
                if (buttonInstance!!.contains(
                        event.x, event.y
                    )
                ) {
                    if (buttonShowedState == ButtonsState.LEFT_VISIBLE) {
                        buttonsActions?.onLeftClicked(viewHolder.absoluteAdapterPosition)
                    } else if (buttonShowedState == ButtonsState.RIGHT_VISIBLE) {
                        buttonsActions?.onRightClicked(viewHolder.absoluteAdapterPosition)
                    }
                }
                buttonShowedState = ButtonsState.GONE
                currentItemViewHolder = null
            }
            false
        }
    }

    private fun setItemsClickable(recyclerView: RecyclerView, isClickable: Boolean) {
        for (i in 0 until recyclerView.childCount) {
            recyclerView.getChildAt(i).isClickable = isClickable
        }
    }

    private fun drawButtons(c: Canvas, viewHolder: RecyclerView.ViewHolder) {
        val itemView: View = viewHolder.itemView
        val p = Paint()
        val rightButton = RectF(
            itemView.right - buttonWidth,
            if (viewHolder.bindingAdapterPosition != 0) itemView.top.toFloat() + 1 else itemView.top.toFloat(),
            itemView.right.toFloat(),
            itemView.bottom.toFloat()
        )
        p.color = itemView.context.resources.getColor(R.color.badge_red_notif, null)
        c.drawRoundRect(rightButton, 0F, 0F, p)
        drawText(c, rightButton, p)
        buttonInstance = null
        if (buttonShowedState == ButtonsState.RIGHT_VISIBLE) {
            buttonInstance = rightButton
        }
    }

    private fun drawText(c: Canvas, button: RectF, p: Paint) {
        val text = "Remove"
        val textSize = 40f
        p.color = Color.WHITE
        p.isAntiAlias = true
        p.textSize = textSize
        p.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD))
        val textWidth = p.measureText(text)
        c.drawText(text, button.centerX() - textWidth / 2.0F, button.centerY() + textSize / 2, p)
    }

    fun onDraw(c: Canvas) {
        currentItemViewHolder?.let { drawButtons(c, it) }
    }

    fun unDraw() {
        buttonShowedState = ButtonsState.GONE
        currentItemViewHolder?.let {
            clearView(recyclerView, it)
        }
        currentItemViewHolder = null
    }
}