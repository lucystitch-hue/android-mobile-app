package com.imt.test.ui.favourite.top_ten

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.BlendModeColorFilterCompat
import androidx.core.graphics.BlendModeCompat
import androidx.recyclerview.widget.DiffUtil
import com.imt.test.R
import com.imt.test.common.ui.BaseListAdapter
import com.imt.test.common.ui.BaseViewHolder
import com.imt.test.databinding.ItemTopTenBinding
import com.imt.test.ui.models.HorseRankingModelUiModel
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.*

class TopTenItemAdapter :
    BaseListAdapter<HorseRankingModelUiModel, TopTenItemAdapter.TopTenItemViewHolder>(
        diffCallback = object : DiffUtil.ItemCallback<HorseRankingModelUiModel>() {
            override fun areItemsTheSame(
                oldItem: HorseRankingModelUiModel,
                newItem: HorseRankingModelUiModel
            ): Boolean {
                return false
            }

            override fun areContentsTheSame(
                oldItem: HorseRankingModelUiModel,
                newItem: HorseRankingModelUiModel
            ): Boolean {
                return false
            }
        }
    ) {

    override fun createBinding(parent: ViewGroup): TopTenItemViewHolder {
        val binding = ItemTopTenBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TopTenItemViewHolder(binding)
    }

    override fun bind(binding: TopTenItemViewHolder, item: HorseRankingModelUiModel) {
        binding.bind(item)
    }

    inner class TopTenItemViewHolder(
        private val binding: ItemTopTenBinding
    ) : BaseViewHolder<HorseRankingModelUiModel, View>(binding.root) {
        public override fun bind(item: HorseRankingModelUiModel) {
            when (item.rnknum) {
                "1" -> {
                    binding.ivTopTenRankBackground.visibility = View.VISIBLE
                    binding.ivTopTenRankBackground.colorFilter =
                        BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                            itemView.context.getColor(R.color.top_ten_first_rank),
                            BlendModeCompat.SRC_ATOP
                        )
                }

                "2" -> {
                    binding.ivTopTenRankBackground.visibility = View.VISIBLE
                    binding.ivTopTenRankBackground.colorFilter =
                        BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                            itemView.context.getColor(R.color.top_ten_second_rank),
                            BlendModeCompat.SRC_ATOP
                        )
                }

                "3" -> {
                    binding.ivTopTenRankBackground.visibility = View.VISIBLE
                    binding.ivTopTenRankBackground.colorFilter =
                        BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                            itemView.context.getColor(R.color.top_ten_third_rank),
                            BlendModeCompat.SRC_ATOP
                        )
                }

                else -> {
                    binding.ivTopTenRankBackground.visibility = View.INVISIBLE
                }
            }
            binding.ivTopTenSelected.visibility = if (item.isSelected) View.VISIBLE else View.INVISIBLE
            binding.tvNameTopTen.text = item.bna ?: ""
            binding.tvTopTenRank.text = item.rnknum
            binding.tvAmountTopTen.text =
                DecimalFormat("#,###", DecimalFormatSymbols(Locale.VN)).format(item.count?.toDoubleOrNull() ?: 0.0)
        }
    }
}