package com.imt.test.ui.favourite.list

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.graphics.BlendModeColorFilterCompat
import androidx.core.graphics.BlendModeCompat
import androidx.navigation.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.checkbox.MaterialCheckBox
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.util.HorseSex
import com.imt.test.common.util.navigateSafely
import com.imt.test.databinding.ItemFavouriteBinding
import com.imt.test.ui.models.FavouriteItemUiModel

class FavouriteItemAdapter(
    private val isHorse: () -> Boolean,
    private val selectionCountChange: () -> Unit
) : RecyclerView.Adapter<FavouriteItemAdapter.FavouriteItemViewHolder>() {

    var currentList: MutableList<FavouriteItemUiModel> = mutableListOf()
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavouriteItemViewHolder {
        val binding = ItemFavouriteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FavouriteItemViewHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return currentList.size
    }

    override fun onBindViewHolder(holder: FavouriteItemViewHolder, position: Int) {
        val item = currentList[position]
        holder.cbFav.visibility = if (item.isSelected != null) View.VISIBLE else View.GONE
        holder.cbFav.setOnCheckedChangeListener(null)
        item.isSelected?.let {
            holder.cbFav.isChecked = it
            selectionCountChange.invoke()
        }
        holder.cbFav.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                currentList[position].isSelected?.let {
                    currentList[position] = currentList[position].copy(isSelected = true)
                }
            } else {
                currentList[position].isSelected?.let {
                    currentList[position] = currentList[position].copy(isSelected = false)
                }
            }
            selectionCountChange.invoke()
        }
        holder.root.setOnClickListener {
            if (item.isSelected == null) {
                if (isHorse.invoke()) holder.itemView.findNavController().navigateSafely(
                    FavouriteListFragmentDirections.actionFavouriteListFragmentToWebViewFragment(
                        link = item.url ?: "",
                        shouldUsePost = true
                    )
                ) else holder.itemView.findNavController().navigateSafely(
                    FavouriteListFragmentDirections.actionFavouriteListFragmentToWebViewFragment(
                        link = (item.url ?: Constants.ACCESS_K) + "?CNAME=" + (item.param ?: ""),
                        shouldUsePost = true
                    )
                )
            } else holder.cbFav.toggle()
        }
        isHorse.invoke().apply {
            // horse
            if (this) {
                holder.tvFavName.text = item.bna ?: ""
                holder.tvFavName.apply {
                    text = item.bna?.trimEnd() ?: ""
                    val params = layoutParams
                    (params as? ViewGroup.MarginLayoutParams)?.marginStart =
                        holder.itemView.resources.getDimension(R.dimen.margin_screen_horizontal).toInt().div(2)
                    layoutParams = params
                }
                holder.tvPrimary.text = holder.itemView.context.getString(R.string.text_retired)
                buildString {
                    item.sexcod?.let {
                        when (it) {
                            HorseSex.MALE.value -> this.append(holder.itemView.context.getString(R.string.text_male_horse))
                            HorseSex.FEMALE.value -> this.append(holder.itemView.context.getString(R.string.text_female_horse))
                            HorseSex.PLUG.value -> this.append(holder.itemView.context.getString(R.string.text_plug_horse))
                            else -> {}
                        }
                    }
                    item.age?.let { this.append(it) }
                    holder.tvFavType.text = this.padEnd(3, '　')
                }

                item.rahmaskbn?.let {
                    if (it == "1") {
                        holder.tvPrimary.apply {
                            text = holder.itemView.context.getString(R.string.text_retired)
                            visibility = View.VISIBLE
                            background.colorFilter =
                                BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                                    holder.itemView.context.getColor(R.color.text_primary_color),
                                    BlendModeCompat.SRC_ATOP
                                )
                        }
                        item.shusso?.let { shusso ->
                            if (shusso.lowercase() == "true") {
                                holder.tvSecondary.apply {
                                    text = holder.itemView.context.getString(R.string.text_running)
                                    visibility = View.VISIBLE
                                    background.colorFilter =
                                        BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                                            holder.itemView.context.getColor(R.color.bg_type_blue),
                                            BlendModeCompat.SRC_ATOP
                                        )
                                }
                            } else {
                                holder.tvSecondary.visibility = View.INVISIBLE
                            }
                        } ?: run {
                            holder.tvSecondary.visibility = View.INVISIBLE
                        }
                    } else if (it == "0") {
                        item.hoboku?.let { hoboku ->
                            if (hoboku.lowercase() == "true") {
                                holder.tvPrimary.apply {
                                    text = holder.itemView.context.getString(R.string.text_grazing)
                                    visibility = View.VISIBLE
                                    background.colorFilter =
                                        BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                                            holder.itemView.context.getColor(R.color.text_disable_color),
                                            BlendModeCompat.SRC_ATOP
                                        )
                                }
                                item.shusso?.let { shusso ->
                                    if (shusso.lowercase() == "true") {
                                        holder.tvSecondary.apply {
                                            text = holder.itemView.context.getString(R.string.text_running)
                                            visibility = View.VISIBLE
                                            background.colorFilter =
                                                BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                                                    holder.itemView.context.getColor(R.color.bg_type_blue),
                                                    BlendModeCompat.SRC_ATOP
                                                )
                                        }
                                    } else {
                                        holder.tvSecondary.visibility = View.INVISIBLE
                                    }
                                } ?: run {
                                    holder.tvSecondary.visibility = View.INVISIBLE
                                }
                            } else {
                                holder.tvSecondary.visibility = View.INVISIBLE
                                item.shusso?.let { shusso ->
                                    if (shusso.lowercase() == "true") {
                                        holder.tvPrimary.apply {
                                            text = holder.itemView.context.getString(R.string.text_running)
                                            visibility = View.VISIBLE
                                            background.colorFilter =
                                                BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                                                    holder.itemView.context.getColor(R.color.bg_type_blue),
                                                    BlendModeCompat.SRC_ATOP
                                                )
                                        }
                                    } else {
                                        holder.tvPrimary.visibility = View.INVISIBLE
                                    }
                                } ?: run {
                                    holder.tvPrimary.visibility = View.INVISIBLE
                                }
                            }
                        }
                    } else {
                        // something other than 0 and 1
                    }
                } ?: run {
                    item.hoboku?.let { hoboku ->
                        if (hoboku.lowercase() == "true") {
                            holder.tvPrimary.apply {
                                text = holder.itemView.context.getString(R.string.text_grazing)
                                visibility = View.VISIBLE
                                background.colorFilter =
                                    BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                                        holder.itemView.context.getColor(R.color.text_disable_color),
                                        BlendModeCompat.SRC_ATOP
                                    )
                            }
                        } else {
                            holder.tvPrimary.visibility = View.INVISIBLE
                        }
                    }
                    item.shusso?.let { shusso ->
                        if (shusso.lowercase() == "true") {
                            holder.tvSecondary.apply {
                                text = holder.itemView.context.getString(R.string.text_running)
                                visibility = View.VISIBLE
                                background.colorFilter =
                                    BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                                        holder.itemView.context.getColor(R.color.bg_type_blue),
                                        BlendModeCompat.SRC_ATOP
                                    )
                            }
                        } else {
                            holder.tvSecondary.visibility = View.INVISIBLE
                        }
                    }
                }
            }
            //jockey
            else {
                holder.tvFavName.apply {
                    text = item.jon?.trimEnd() ?: ""
                    val params = layoutParams
                    (params as? ViewGroup.MarginLayoutParams)?.marginStart =
                        holder.itemView.resources.getDimension(R.dimen.margin_screen_horizontal).toInt().times(3)
                    layoutParams = params
                }
                holder.tvFavType.text = ""
                holder.tvSecondary.visibility = View.GONE
                item.masflg?.let { masflg ->
                    if (masflg == "1") {
                        holder.tvPrimary.apply {
                            visibility = View.VISIBLE
                            text = holder.itemView.context.getString(R.string.text_retired_jockey)
                            background.colorFilter =
                                BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                                    holder.itemView.context.getColor(R.color.text_primary_color),
                                    BlendModeCompat.SRC_ATOP
                                )
                        }
                    } else holder.tvPrimary.visibility = View.INVISIBLE
                } ?: run {
                    holder.tvPrimary.visibility = View.INVISIBLE
                }
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setList(newList: MutableList<FavouriteItemUiModel>) {
        currentList = newList
        notifyDataSetChanged()
    }

    inner class FavouriteItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val root = itemView
        val cbFav: MaterialCheckBox = itemView.findViewById(R.id.cb_fav)
        val tvFavName: TextView = itemView.findViewById(R.id.tv_favName)
        val tvFavType: TextView = itemView.findViewById(R.id.tv_favType)
        val tvPrimary: TextView = itemView.findViewById(R.id.tv_primary)
        val tvSecondary: TextView = itemView.findViewById(R.id.tv_secondary)
    }
}