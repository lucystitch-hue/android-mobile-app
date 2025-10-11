package com.imt.test.ui.home

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import com.imt.test.common.ui.BaseListAdapter
import com.imt.test.common.ui.BaseViewHolder
import com.imt.test.common.util.Utils
import com.imt.test.databinding.ItemNewsBinding
import com.imt.test.ui.models.NewsUiModel

//class NewsAdapter(private val callback: ((NewsUiModel) -> Unit)?) :
//    BaseListAdapter<NewsUiModel, NewsListViewHolder>(
//        diffCallback = object : DiffUtil.ItemCallback<NewsUiModel>() {
//            override fun areItemsTheSame(oldItem: NewsUiModel, newItem: NewsUiModel): Boolean {
//                return oldItem.id == newItem.id
//            }
//
//            override fun areContentsTheSame(oldItem: NewsUiModel, newItem: NewsUiModel): Boolean {
//                return oldItem.info == newItem.info
//            }
//
//        }
//    ) {
//    override fun createBinding(parent: ViewGroup): NewsListViewHolder {
//        val binding = ItemNewsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
//        return NewsListViewHolder(binding)
//    }
//
//    override fun bind(binding: NewsListViewHolder, item: NewsUiModel) {
//        binding.bind(item)
//    }
//}
//
//class NewsListViewHolder(private val binding: ItemNewsBinding) :
//    BaseViewHolder<NewsUiModel, View>(binding.root) {
//
//    public override fun bind(item: NewsUiModel) {
//        binding.tvDateNews.text = item.date
//        binding.tvTypeNews.text = item.type
//        when (item.type) {
//            "Voting related" -> binding.tvTypeNews.setBackgroundColor(Color.parseColor("#FAD2F4"))
//            else -> binding.tvTypeNews.setBackgroundColor(Color.parseColor("#D1F2B7"))
//        }
//        binding.tvInfoNews.text = item.info
//    }
//}

class NewsAdapter(private val callback: ((NewsUiModel) -> Unit)?) :
    BaseListAdapter<NewsUiModel, NewsListViewHolder>(
        diffCallback = object : DiffUtil.ItemCallback<NewsUiModel>() {
            override fun areItemsTheSame(oldItem: NewsUiModel, newItem: NewsUiModel): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(oldItem: NewsUiModel, newItem: NewsUiModel): Boolean {
                return oldItem.title == newItem.title
            }

        }
    ) {
    override fun createBinding(parent: ViewGroup): NewsListViewHolder {
        val binding = ItemNewsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NewsListViewHolder(binding)
    }

    override fun bind(binding: NewsListViewHolder, item: NewsUiModel) {
        binding.bind(item)
        binding.itemView.setOnClickListener{
            callback?.invoke(item)
        }
    }
}

class NewsListViewHolder(private val binding: ItemNewsBinding) :
    BaseViewHolder<NewsUiModel, View>(binding.root) {

    public override fun bind(item: NewsUiModel) {
        binding.tvDateNews.text = Utils.convertIsoToLocalDate(item.date)
        binding.tvInfoNews.text = item.title
    }
}