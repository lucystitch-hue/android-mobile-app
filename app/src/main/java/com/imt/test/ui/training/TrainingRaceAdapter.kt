package com.imt.test.ui.training

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import com.imt.test.common.ui.BaseListAdapter
import com.imt.test.common.ui.BaseViewHolder
import com.imt.test.databinding.ItemTrainingRaceBinding
import com.imt.test.ui.models.TrainingRaceModel


class TrainingRaceAdapter(
    private val callback: ((TrainingRaceModel) -> Unit)?
) : BaseListAdapter<TrainingRaceModel, TrainingRaceListViewHolder>(
    diffCallback = object : DiffUtil.ItemCallback<TrainingRaceModel>() {
        override fun areItemsTheSame(oldItem: TrainingRaceModel, newItem: TrainingRaceModel): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(oldItem: TrainingRaceModel, newItem: TrainingRaceModel): Boolean {
            return oldItem.url == newItem.url
        }

    }
) {

    override fun createBinding(parent: ViewGroup): TrainingRaceListViewHolder {
        val binding = ItemTrainingRaceBinding.inflate(LayoutInflater.from(parent.context),parent,  false)
        return TrainingRaceListViewHolder(binding)
    }

    override fun bind(binding: TrainingRaceListViewHolder, item: TrainingRaceModel) {
        binding.bind(item)
        binding.itemView.setOnClickListener {
            callback?.invoke(item)
        }
    }
}

class TrainingRaceListViewHolder(private val binding: ItemTrainingRaceBinding): BaseViewHolder<TrainingRaceModel, View>(binding.root) {
    public override fun bind(item: TrainingRaceModel) {
        binding.root.setImageResource(item.imageResource)
    }
}