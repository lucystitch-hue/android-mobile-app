package com.imt.test.ui.profile.information_member

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.PopupWindow
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.imt.test.R


class SpinnerPopupWindow {
    @SuppressLint("InflateParams", "InternalInsetResource", "DiscouragedApi")
    fun show(
        activity: Activity,
        width: Int,
        height: Int,
        view: View,
        itemList: ArrayList<String>,
//        offsetX: Int,
//        offsetY: Int,
        type: SpinnerType,
        textView: TextView,
        dayTextView: TextView,
        monthTextView: TextView,
        yearTextView: TextView,
        dateArray: ArrayList<String>,
        callback: () -> Unit,
        anchor: View
    ) {
//        val toolbarHeight = activity.findViewById<MaterialToolbar>(R.id.toolbar_auth).measuredHeight
//        val statusBarHeight = Rect().apply {
//            activity.window.decorView.getWindowVisibleDisplayFrame(this)
//        }.top

        PopupWindow(width, height).apply {
            isFocusable = true
            isOutsideTouchable = true
            val inflater = view.context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            contentView = inflater.inflate(R.layout.popupwindow_dropdown, null)
            contentView.apply {
                val adapter = SpinnerAdapter(
                    itemList,
                    textView,
                    dayTextView,
                    monthTextView,
                    yearTextView,
                    type,
                    dateArray,
                    callback
                ) { dismiss() }
                val recyclerView = contentView.findViewById<RecyclerView>(R.id.rv_dropdown)
                recyclerView.adapter = adapter
                recyclerView.layoutManager = LinearLayoutManager(activity.applicationContext)
                isFocusable = true
                if (type == SpinnerType.YearSpinner) recyclerView.scrollToPosition(91)
            }
        }.also {
//            it.showAtLocation(view, Gravity.NO_GRAVITY, offsetX, offsetY + statusBarHeight)
            it.showAsDropDown(anchor)
        }
    }
}

sealed class SpinnerType {
    object YearSpinner : SpinnerType()
    object MonthSpinner : SpinnerType()
    object DateSpinner : SpinnerType()
}