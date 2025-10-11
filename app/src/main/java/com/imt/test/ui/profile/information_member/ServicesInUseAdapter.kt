package com.imt.test.ui.profile.information_member

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.imt.test.databinding.ServicesInUseItemBinding
import com.imt.test.ui.models.ServiceInUseModel

class ServicesInUseAdapter(
    private val services: List<ServiceInUseModel>,
    private val callback: (Int, Boolean) -> Unit
) : RecyclerView.Adapter<ServicesInUseAdapter.ServiceInUSeViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceInUSeViewHolder {
        val inflater = LayoutInflater.from(parent.context)
       val binding = ServicesInUseItemBinding.inflate(inflater)
        return ServiceInUSeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ServiceInUSeViewHolder, position: Int) {
        bind(holder, services[position])
    }

    override fun getItemCount() = services.size

    private fun bind(binding: ServiceInUSeViewHolder, item: ServiceInUseModel) {
        binding.bind(item, callback)
    }

    inner class ServiceInUSeViewHolder(
        private val binding: ServicesInUseItemBinding,
    ) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(service: ServiceInUseModel, callback: (Int, Boolean) -> Unit) {
            binding.textView.text = service.name
            binding.checkBox.isChecked = service.checkBox
            binding.checkBox.setOnCheckedChangeListener { _, boolean ->
                callback(bindingAdapterPosition, boolean)
            }
            binding.textView.setOnClickListener {
                binding.checkBox.toggle()
            }
        }
    }
}


