package com.imt.test.ui.profile.umaca

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.content.res.AppCompatResources
import androidx.navigation.findNavController
import androidx.recyclerview.widget.DiffUtil
import com.imt.test.R
import com.imt.test.common.ui.BaseListAdapter
import com.imt.test.common.ui.BaseViewHolder
import com.imt.test.common.util.UmacaAction
import com.imt.test.common.util.navigateSafely
import com.imt.test.databinding.ItemUmacaBinding
import com.imt.test.ui.models.UmacaUiModel

class UmacaAdapter(
    private val activateCallback: (UmacaUiModel) -> Unit,
    private val deactivateCallback: (UmacaUiModel) -> Unit,
) :
    BaseListAdapter<UmacaUiModel, UmacaListViewHolder>(diffCallback = object : DiffUtil.ItemCallback<UmacaUiModel>() {
        override fun areItemsTheSame(oldItem: UmacaUiModel, newItem: UmacaUiModel): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(oldItem: UmacaUiModel, newItem: UmacaUiModel): Boolean {
            return oldItem == newItem
        }

    }) {
    override fun createBinding(parent: ViewGroup): UmacaListViewHolder {
        val binding = ItemUmacaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UmacaListViewHolder(binding, activateCallback, deactivateCallback)
    }

    override fun bind(binding: UmacaListViewHolder, item: UmacaUiModel) {
        binding.bind(item)
    }
}

class UmacaListViewHolder(
    private val binding: ItemUmacaBinding,
    private val activateCallback: (UmacaUiModel) -> Unit,
    private val deactivateCallback: (UmacaUiModel) -> Unit,
) :
    BaseViewHolder<UmacaUiModel, View>(binding.root) {
    public override fun bind(item: UmacaUiModel) {
        val list = (bindingAdapter as UmacaAdapter).currentList
        val selectedItem = try {
            list.first { it.isSelected }
        } catch (ex: Exception) {
            null
        }
        when (item.isSelected) {
            true -> {
                binding.tvAccountNo.setTextColor(Color.WHITE)
                binding.clUmaca.background =
                    AppCompatResources.getDrawable(itemView.context, R.drawable.background_green_card)
                binding.btDeactivate.visibility = View.VISIBLE
                binding.btActivate.text = itemView.context.getString(R.string.link_number_button_select)
                binding.btActivate.strokeWidth = itemView.resources.getDimension(R.dimen.width_stroke).toInt()
            }

            false -> {
                binding.tvAccountNo.setTextColor(itemView.resources.getColor(R.color.text_disable_color, null))
                binding.clUmaca.background =
                    AppCompatResources.getDrawable(itemView.context, R.drawable.background_card)
                binding.btDeactivate.visibility = View.GONE
                binding.btActivate.text = itemView.context.getString(R.string.link_number_button_secondary)
                binding.btActivate.strokeWidth = 0
                if (selectedItem != null) binding.btActivate.visibility = View.INVISIBLE
            }
        }

        "UMACA Card Number: ${item.accountNo}".apply {
            binding.tvAccountNo.text = this
        }
        binding.ivNexUmaca.setOnClickListener {
            itemView.findNavController().navigateSafely(
                UmacaInfoFragmentDirections.actionUmacaInfoFragmentToUmacaRegisterFragment(
                    umacaAction = UmacaAction.UPDATE, umacaModel = item
                )
            )
        }

        binding.btActivate.setOnClickListener {
            activateCallback.invoke(item)
        }

        binding.btDeactivate.setOnClickListener {
            deactivateCallback.invoke(item)
        }

        binding.btActivate.isEnabled = item.isSelected != true
    }
}