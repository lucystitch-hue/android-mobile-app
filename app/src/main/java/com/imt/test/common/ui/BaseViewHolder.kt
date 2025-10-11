package com.imt.test.common.ui

import android.view.View
import androidx.recyclerview.widget.RecyclerView

abstract class BaseViewHolder<T, V : View> constructor(v: V) :
    RecyclerView.ViewHolder(v) {
    protected abstract fun bind(item: T)
}
