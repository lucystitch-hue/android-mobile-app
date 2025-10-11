package com.imt.test.ui.home

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.View.INVISIBLE
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.core.graphics.BlendModeColorFilterCompat
import androidx.core.graphics.BlendModeCompat
import androidx.navigation.findNavController
import androidx.recyclerview.widget.DiffUtil
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseListAdapter
import com.imt.test.common.ui.BaseViewHolder
import com.imt.test.common.util.Utils
import com.imt.test.common.util.navigateSafely
import com.imt.test.databinding.RaceItemBinding
import com.imt.test.ui.models.RaceInformationModel
import com.imt.test.ui.models.TopicUiModel

/**
 * A RecyclerView adapter for [RaceInformationModel] class.
 */
class TopicListAdapter(
    private val callback: ((TopicUiModel) -> Unit)?,
    private val notOversea: Boolean
) : BaseListAdapter<TopicUiModel, RaceListViewHolder>(
    diffCallback = object : DiffUtil.ItemCallback<TopicUiModel>() {
        override fun areItemsTheSame(oldItem: TopicUiModel, newItem: TopicUiModel): Boolean {
            return oldItem.place == newItem.place
                    && oldItem.name == newItem.name
        }

        override fun areContentsTheSame(oldItem: TopicUiModel, newItem: TopicUiModel): Boolean {
            return oldItem.name == newItem.name
        }

    }
) {

    override fun createBinding(parent: ViewGroup): RaceListViewHolder {
        val binding = RaceItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
//        binding.root.layoutParams =
//            RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
        return RaceListViewHolder(binding)
    }

    override fun bind(binding: RaceListViewHolder, item: TopicUiModel) {
        binding.bind(item)
        binding.itemView.setOnClickListener {
            if (notOversea)
                binding.itemView.findNavController()
                    .navigateSafely(HomeFragmentDirections.actionHomeFragmentToGeckoViewFragment(Constants.THIS_WEEK_INFO))
            else
                binding.itemView.findNavController()
                    .navigateSafely(HomeFragmentDirections.actionHomeFragmentToGeckoViewFragment(Constants.OVERSEAS_INFO))

        }
    }
}

class RaceListViewHolder(private val binding: RaceItemBinding) : BaseViewHolder<TopicUiModel, View>(binding.root) {

    @SuppressLint("UseCompatLoadingForDrawables")
    public override fun bind(item: TopicUiModel) {
        //todo hard code
        val colorBlue: Int = itemView.resources.getColor(R.color.bg_type_blue, null)
        val colorRed: Int = itemView.resources.getColor(R.color.bg_type_red, null)
        val colorGreen: Int = itemView.resources.getColor(R.color.bg_type_green, null)
        val colorGrey: Int = itemView.resources.getColor(R.color.bg_type_grey, null)

//        when (item.place) {
//            "Hanshin" -> {
//                binding.tvLocation.background = itemView.resources.getDrawable(R.drawable.bg_textview_location_red)
//            }
//
//            "Nakayama" -> {
//                binding.tvLocation.background = itemView.resources.getDrawable(R.drawable.bg_textview_location_green)
//            }
//
//            "Fukushima" -> {
//                binding.tvLocation.background = itemView.resources.getDrawable(R.drawable.bg_textview_location_blue)
//            }
//
//            "Overseas" -> binding.tvLocation.background =
//                itemView.resources.getDrawable(R.drawable.bg_textview_location_kentucky, null)
//        }

        when (item.coller) {
            "A" -> binding.tvLocation.background.colorFilter =
                BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                    itemView.context.getColor(R.color.bt_A_current_race),
                    BlendModeCompat.SRC_ATOP
                )

            "B" -> binding.tvLocation.background.colorFilter =
                BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                    itemView.context.getColor(R.color.bt_B_current_race),
                    BlendModeCompat.SRC_ATOP
                )

            "C" -> binding.tvLocation.background.colorFilter =
                BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                    itemView.context.getColor(R.color.bt_C_current_race),
                    BlendModeCompat.SRC_ATOP
                )

            else -> binding.tvLocation.background.colorFilter =
                BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                    itemView.context.getColor(R.color.tab_date_Holiday),
                    BlendModeCompat.SRC_ATOP
                )
        }

        when (item.gradeName) {
            "T-GI", "T-GI", "GI", "GI", "JpnI", "G1" -> {
                binding.tvType.setBackgroundColor(colorBlue)
            }

            "T-GII", "T-GII", "GII", "GII", "JpnII", "G2" -> {
                binding.tvType.setBackgroundColor(colorRed)
            }

            "T-GIII", "T-GIII", "GIII", "GIII", "JpnIII", "G3" -> {
                binding.tvType.setBackgroundColor(colorGreen)
            }
            //"L"
            else -> binding.tvType.setBackgroundColor(colorGrey)
        }
        if (item.gradeName.isNullOrEmpty()) {
            binding.tvType.visibility = INVISIBLE
        } else {
            binding.tvType.visibility = VISIBLE
            binding.tvType.text = item.gradeName
        }


        binding.tvLocation.text = item.place
        when (item.date) {
            null -> binding.tvDate.text = ""
            else -> {
                val formattedDate = Utils.convertToJapDate(item.date)
//                val dateSpannableString = SpannableString(formattedDate)
//                dateSpannableString.setSpan(
//                    AbsoluteSizeSpan(14, true),
//                    0,
//                    formattedDate.indexOf("("),
//                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE
//                )
                binding.tvDate.text = formattedDate
            }
        }
        binding.tvNameRace.text = item.name.trim()
    }

}
