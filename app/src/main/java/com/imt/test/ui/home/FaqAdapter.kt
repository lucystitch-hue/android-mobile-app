package com.imt.test.ui.home

import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.imt.test.R
import com.imt.test.common.ui.BaseViewHolder
import com.imt.test.databinding.FaqItemBinding

class CustomAdapter(
    private val items: List<String>,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<CustomAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView), View.OnClickListener {
        init {
            itemView.setOnClickListener(this)
        }

        override fun onClick(v: View?) {
            listener.onItemClick(adapterPosition)
        }

        fun bind(item: String) {
            itemView.findViewById<TextView>(R.id.tv_text).text = item
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.faq_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int {
        return items.size
    }
}

class FaqListViewHolder(private val binding: FaqItemBinding) :
    BaseViewHolder<String, View>(binding.root) {

    public override fun bind(item: String) {
        binding.tvText.text = item
    }
}

class SpacesItemDecoration(private val space: Int) : RecyclerView.ItemDecoration() {override fun getItemOffsets(
    outRect: Rect,
    view: View,
    parent: RecyclerView,
    state: RecyclerView.State
) {
    outRect.left = space
//    outRect.right = space
//    outRect.bottom = space

    outRect.right = space
}
}

interface OnItemClickListener {
    fun onItemClick(position: Int)
}