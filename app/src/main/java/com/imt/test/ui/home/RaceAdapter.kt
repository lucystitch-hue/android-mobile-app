package com.imt.test.ui.home

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.text.SpannableString
import android.text.Spanned.SPAN_EXCLUSIVE_INCLUSIVE
import android.text.Spanned.SPAN_INCLUSIVE_EXCLUSIVE
import android.text.Spanned.SPAN_INCLUSIVE_INCLUSIVE
import android.text.style.AbsoluteSizeSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.navigation.findNavController
import androidx.recyclerview.widget.DiffUtil
import com.imt.test.R
import com.imt.test.common.ui.BaseListAdapter
import com.imt.test.common.ui.BaseViewHolder
import com.imt.test.common.util.navigateSafely
import com.imt.test.databinding.ItemOngoingRaceBinding
import com.imt.test.ui.models.Race

class RaceAdapter :
    BaseListAdapter<Race, MatchListViewHolder>(
        diffCallback = object : DiffUtil.ItemCallback<Race>() {
            override fun areItemsTheSame(oldItem: Race, newItem: Race): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(oldItem: Race, newItem: Race): Boolean {
                return oldItem == newItem
            }

        }
    ) {
    override fun createBinding(parent: ViewGroup): MatchListViewHolder {
        val binding = ItemOngoingRaceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MatchListViewHolder(binding)
    }

    override fun bind(binding: MatchListViewHolder, item: Race) {
        binding.bind(item)
    }
}

class MatchListViewHolder(
    private val binding: ItemOngoingRaceBinding
) :
    BaseViewHolder<Race, View>(binding.root) {

    private val typeList = listOf(
        "J-GIII", "J-GIII", "GIII", "GIII", "JpnIII",
        "J-GII", "J-GII", "GII", "GII", "JpnII",
        "J-GI", "J-GI", "GI", "GI", "JpnI", "L"
    )

    @SuppressLint("UseCompatLoadingForDrawables")
    public override fun bind(item: Race) {
        val color = when (item.coller) {
            "A" -> itemView.context.getColor(R.color.bt_A_current_race)
            "B" -> itemView.context.getColor(R.color.bt_B_current_race)
            else -> itemView.context.getColor(R.color.bt_C_current_race)
        }

        // round + time
        val tempTime = item.starttime?.let { StringBuilder(it).insert(2, ":").toString() }
        val ss1 =
            SpannableString(item.no?.removePrefix("0") + "R\n" + tempTime)
        ss1
            .setSpan(AbsoluteSizeSpan(23, true), 0, ss1.indexOf("R"), SPAN_INCLUSIVE_EXCLUSIVE)
        ss1.setSpan(AbsoluteSizeSpan(12, true), ss1.indexOf("R"), ss1.indexOf("R") + 1, SPAN_EXCLUSIVE_INCLUSIVE)
        ss1.setSpan(AbsoluteSizeSpan(11, true), 2, ss1.length, SPAN_INCLUSIVE_INCLUSIVE)
        binding.tvRound.text = ss1
        binding.tvRound.backgroundTintList = ColorStateList.valueOf(color)

        var count = 0
        for (type in typeList) {
            if (item.name?.endsWith(type) == true) {
                binding.tvType.isVisible = true
                when (type) {
                    "J-GI", "J-GI", "GI", "GI", "JpnI" -> binding.tvType.background =
                        itemView.context.getDrawable(R.color.bg_type_blue)

                    "J-GII", "J-GII", "GII", "GII", "JpnII" -> binding.tvType.background =
                        itemView.context.getDrawable(R.color.bg_type_red)

                    "J-GIII", "J-GIII", "GIII", "GIII", "JpnIII" -> binding.tvType.background =
                        itemView.context.getDrawable(R.color.bg_type_green)

                    "L" -> binding.tvType.background = itemView.context.getDrawable(R.color.bg_type_grey)
                }
                binding.tvType.text = type
                binding.tvName.text = item.name.substring(0, item.name.indexOf(type)).trim()
                count++
                break
            }
        }
        if (count == 0) {
            binding.tvType.isVisible = false
            binding.tvName.text = item.name
        }
        binding.clCurrentRace.setOnClickListener {
            item.linkUrl?.let {
                itemView.findNavController().navigateSafely(
                        HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                            link = item.linkUrl,
                            shouldUsePost = true
                        )
                    )
            }
        }

        val length = "${item.cource ?: ""} ${item.distance ?: ""}m ${item.count?.removePrefix("0") ?: ""} horses"
        binding.tvLength.text = length

        when (item.video) {
            true ->{
                binding.btVideo.isEnabled = true
                binding.btVideo.setBackgroundColor(itemView.context.getColor(R.color.black))
                binding.btVideo.setOnClickListener {
                    item.videoUrl?.let {
                        itemView.findNavController()
                            .navigateSafely(HomeFragmentDirections.actionHomeFragmentToGeckoViewFragment(item.videoUrl))
                    }
                }
            }

            else -> {
                binding.btVideo.isEnabled = false
                binding.btVideo.setBackgroundColor(itemView.context.getColor(R.color.text_disable_color))
            }
        }
        when (item.result) {
            true -> {
                binding.btResultOdds.text = itemView.context.getString(R.string.result)
                binding.btResultOdds.isEnabled = true
                binding.btResultOdds.setBackgroundColor(itemView.context.getColor(R.color.black))
                binding.btResultOdds.setOnClickListener {
                    item.resultUrl?.let {
                        itemView.findNavController().navigateSafely(
                                HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                                    link = item.resultUrl,
                                    shouldUsePost = true
                                )
                            )
                    }
                }
            }

            else -> {
                binding.btResultOdds.text = itemView.context.getString(R.string.odds)
                when (item.odds) {
                    true -> {
                        binding.btResultOdds.isEnabled = true
                        binding.btResultOdds.setBackgroundColor(itemView.context.getColor(R.color.black))
                        binding.btResultOdds.setOnClickListener {
                            item.oddsUrl?.let {
                                itemView.findNavController().navigateSafely(
                                        HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                                            link = item.oddsUrl,
                                            shouldUsePost = true
                                        )
                                    )
                            }
                        }
                    }

                    else -> {
                        binding.btResultOdds.isEnabled = false
                        binding.btResultOdds.setBackgroundColor(itemView.context.getColor(R.color.text_disable_color))
                    }
                }
            }
        }
    }
}
