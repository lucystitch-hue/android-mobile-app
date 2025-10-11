package com.imt.test.ui.profile.information_member

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.imt.test.databinding.ServicesInUseItemBinding
import com.imt.test.ui.models.TriggerForRegistrationModel

class TriggerForRegistrationAdapter(
    private val triggerForRegistrationModel: List<TriggerForRegistrationModel>,
    private val callback: (Int, Boolean) -> Unit
) : RecyclerView.Adapter<TriggerForRegistrationAdapter.TriggerForRegistrationViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TriggerForRegistrationViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ServicesInUseItemBinding.inflate(inflater)
        return TriggerForRegistrationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TriggerForRegistrationViewHolder, position: Int) {
        bind(holder, triggerForRegistrationModel[position])
    }

    override fun getItemCount() = triggerForRegistrationModel.size

    private fun bind(binding: TriggerForRegistrationViewHolder, item: TriggerForRegistrationModel) {
        binding.bind(item, callback)
    }

    inner class TriggerForRegistrationViewHolder(private val binding: ServicesInUseItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(triggerForRegistrationModel: TriggerForRegistrationModel, callback: (Int, Boolean) -> Unit) {
            binding.textView.text = triggerForRegistrationModel.name
            binding.checkBox.isChecked = triggerForRegistrationModel.checkBox
            binding.checkBox.setOnCheckedChangeListener { _, boolean ->
                callback(bindingAdapterPosition, boolean)
            }
            binding.textView.setOnClickListener {
                binding.checkBox.toggle()
            }
        }
    }

}