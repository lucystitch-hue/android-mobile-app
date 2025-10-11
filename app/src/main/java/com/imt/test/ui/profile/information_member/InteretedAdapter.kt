package com.imt.test.ui.profile.information_member

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.imt.test.databinding.ServicesInUseItemBinding
import com.imt.test.ui.models.InterestedModel

class InteretedAdapter(
    private val interestedModel: List<InterestedModel>,
) : RecyclerView.Adapter<InteretedAdapter.InterestedViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): InterestedViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ServicesInUseItemBinding.inflate(inflater)
        return InterestedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: InterestedViewHolder, position: Int) {
        bind(holder, interestedModel[position])
    }

    override fun getItemCount() = interestedModel.size

    private fun bind(binding: InterestedViewHolder, item: InterestedModel) {
        binding.bind(item)
    }

    inner class InterestedViewHolder(private val binding: ServicesInUseItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(interestedModel:  InterestedModel) {
            binding.textView.text = interestedModel.name
            binding.checkBox.isChecked = interestedModel.checkBox
        }
    }
}