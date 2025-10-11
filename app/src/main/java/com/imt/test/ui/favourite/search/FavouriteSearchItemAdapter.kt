package com.imt.test.ui.favourite.search

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import com.imt.test.R
import com.imt.test.common.extension.hide
import com.imt.test.common.extension.show
import com.imt.test.common.ui.BaseListAdapter
import com.imt.test.common.ui.BaseViewHolder
import com.imt.test.common.util.HorseSex
import com.imt.test.common.util.JockeyAffiliation
import com.imt.test.databinding.ItemFavouriteSearchBinding
import com.imt.test.ui.models.FavouriteItemUiModel

class FavouriteSearchItemAdapter(
    private val addToFavCallback: (FavouriteItemUiModel) -> Unit,
    private val viewDetailCallback: (FavouriteItemUiModel) -> Unit,
    private val isHorse: Boolean
) :
    BaseListAdapter<FavouriteItemUiModel, FavouriteSearchItemAdapter.FavouriteSearchItemViewHolder>(
        diffCallback = object : DiffUtil.ItemCallback<FavouriteItemUiModel>() {
            override fun areItemsTheSame(
                oldItem: FavouriteItemUiModel,
                newItem: FavouriteItemUiModel
            ): Boolean {
                return if (isHorse) oldItem.blr == newItem.blr
                else oldItem.joccode == newItem.joccode
            }

            override fun areContentsTheSame(
                oldItem: FavouriteItemUiModel,
                newItem: FavouriteItemUiModel
            ): Boolean {
                return oldItem == newItem
            }
        }
    ) {
    override fun createBinding(parent: ViewGroup): FavouriteSearchItemViewHolder {
        val binding = ItemFavouriteSearchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FavouriteSearchItemViewHolder(binding)
    }

    override fun bind(binding: FavouriteSearchItemViewHolder, item: FavouriteItemUiModel) {
        binding.itemView.setOnClickListener {
            if (item.torokuzumi?.lowercase() == "true") viewDetailCallback.invoke(item)
            else addToFavCallback.invoke(item)
        }
        binding.bind(item)
    }

    inner class FavouriteSearchItemViewHolder(
        private val binding: ItemFavouriteSearchBinding
    ) : BaseViewHolder<FavouriteItemUiModel, View>(binding.root) {
        public override fun bind(item: FavouriteItemUiModel) {
            if (item.torokuzumi?.lowercase() == "true") binding.ivFavSelected.show()
            else binding.ivFavSelected.hide()

            if (isHorse) {
                binding.tvFavNameSearch.text = item.bna ?: ""
                buildString {
                    item.sexcod?.let {
                        when (it) {
                            HorseSex.MALE.value -> this.append(itemView.context.getString(R.string.text_male_horse))
                            HorseSex.FEMALE.value -> this.append(itemView.context.getString(R.string.text_female_horse))
                            HorseSex.PLUG.value -> this.append(itemView.context.getString(R.string.text_plug_horse))
                            else -> {}
                        }
                    }
                    item.age?.let { this.append(it) }
                    binding.tvFavTypeSearch.apply {
                        text = this@buildString
                        val params = layoutParams
                        (params as? ViewGroup.MarginLayoutParams)?.marginEnd =
                            itemView.resources.getDimension(R.dimen.margin_screen_horizontal).toInt()
                        layoutParams = params
                    }
                }
            } else {
                binding.tvFavNameSearch.text = item.jon ?: ""
                item.joewkb?.let {
                    if (it == JockeyAffiliation.MIURA.value) {
                        binding.tvFavTypeSearch.apply {
                            text = itemView.context.getString(R.string.text_miura)
                            setTextColor(itemView.context.getColor(R.color.bg_type_blue))
                            val params = layoutParams
                            (params as? ViewGroup.MarginLayoutParams)?.marginEnd = 0
                            layoutParams = params
                        }
                    } else if (it == JockeyAffiliation.RITTO.value) {
                        binding.tvFavTypeSearch.apply {
                            text = itemView.context.getString(R.string.text_ritto)
                            setTextColor(itemView.context.getColor(R.color.bg_type_red))
                            val params = layoutParams
                            (params as? ViewGroup.MarginLayoutParams)?.marginEnd = 0
                            layoutParams = params
                        }
                    } else {
                    }
                }
            }
        }
    }
}