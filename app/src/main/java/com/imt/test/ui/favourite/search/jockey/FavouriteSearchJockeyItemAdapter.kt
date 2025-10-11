package com.imt.test.ui.favourite.search.jockey

import android.graphics.Canvas
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.imt.test.R
import com.imt.test.common.ui.BaseListAdapter
import com.imt.test.common.ui.BaseViewHolder
import com.imt.test.databinding.ItemFavouriteSearchJockeyResultBinding
import com.imt.test.ui.favourite.search.FavouriteSearchItemAdapter
import com.imt.test.ui.models.FavouriteItemUiModel

class FavouriteSearchJockeyItemAdapter(
    private val addToFavCallback: (FavouriteItemUiModel) -> Unit,
    private val viewDetailCallback: (FavouriteItemUiModel) -> Unit,
) :
    BaseListAdapter<Pair<String, List<FavouriteItemUiModel>>, FavouriteSearchJockeyItemAdapter.FavouriteSearchJockeyItemViewHolder>(
        diffCallback = object : DiffUtil.ItemCallback<Pair<String, List<FavouriteItemUiModel>>>() {
            override fun areItemsTheSame(
                oldItem: Pair<String, List<FavouriteItemUiModel>>,
                newItem: Pair<String, List<FavouriteItemUiModel>>
            ): Boolean {
                return oldItem.first == newItem.first
            }

            override fun areContentsTheSame(
                oldItem: Pair<String, List<FavouriteItemUiModel>>,
                newItem: Pair<String, List<FavouriteItemUiModel>>
            ): Boolean {
                return oldItem == newItem
            }
        }
    ) {
    override fun createBinding(parent: ViewGroup): FavouriteSearchJockeyItemViewHolder {
        val binding = ItemFavouriteSearchJockeyResultBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FavouriteSearchJockeyItemViewHolder(binding)
    }

    override fun bind(binding: FavouriteSearchJockeyItemViewHolder, item: Pair<String, List<FavouriteItemUiModel>>) {
        binding.bind(item)
    }

    inner class FavouriteSearchJockeyItemViewHolder(
        private val binding: ItemFavouriteSearchJockeyResultBinding
    ) : BaseViewHolder<Pair<String, List<FavouriteItemUiModel>>, View>(binding.root) {
        public override fun bind(item: Pair<String, List<FavouriteItemUiModel>>) {
            binding.tvTitleJockeyResult.text = item.first
            val adapter = FavouriteSearchItemAdapter(addToFavCallback, viewDetailCallback, false)
            binding.rvJockeyListItem.adapter = adapter
            adapter.submitList(item.second)

            binding.rvJockeyListItem.addItemDecoration(object : RecyclerView.ItemDecoration() {
                private var mDivider =
                    ResourcesCompat.getDrawable(itemView.resources, R.drawable.divider_race, null).also {
                        it?.setTint(Color.parseColor("#e6e6e6"))
                    }

                override fun onDrawOver(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
                    val dividerLeft = itemView.resources.getDimension(R.dimen.margin_screen_horizontal).toInt()
                    val dividerRight =
                        parent.width - itemView.resources.getDimension(R.dimen.margin_screen_horizontal).toInt()
                    val childCount = parent.childCount
                    for (i in 0..childCount - 2) {
                        val child = parent.getChildAt(i)
                        val params = child.layoutParams as RecyclerView.LayoutParams
                        val dividerTop = child.bottom + params.bottomMargin
                        val dividerBottom = dividerTop + mDivider!!.intrinsicHeight
                        mDivider!!.setBounds(dividerLeft, dividerTop, dividerRight, dividerBottom)
                        mDivider!!.draw(c)
                    }
                }
            })
        }
    }
}