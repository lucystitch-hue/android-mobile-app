package com.imt.test.ui.profile.notification

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseListAdapter
import com.imt.test.common.ui.BaseViewHolder
import com.imt.test.common.util.Utils
import com.imt.test.databinding.NotificationItemBinding
import com.imt.test.ui.models.NotificationUiModel
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

class ListNotificationAdapter(
    private val callback: ((NotificationUiModel) -> Unit)?
) : BaseListAdapter<NotificationUiModel, ListNotificationViewHolder>(
    diffCallback = object : DiffUtil.ItemCallback<NotificationUiModel>() {
        override fun areItemsTheSame(oldItem: NotificationUiModel, newItem: NotificationUiModel): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(oldItem: NotificationUiModel, newItem: NotificationUiModel): Boolean {
            return oldItem.messageCode == newItem.messageCode
        }
    }
) {
    override fun createBinding(parent: ViewGroup): ListNotificationViewHolder {
        val binding = NotificationItemBinding.inflate(LayoutInflater.from(parent.context))

        return ListNotificationViewHolder(binding)
    }

    override fun bind(binding: ListNotificationViewHolder, item: NotificationUiModel) {
        binding.bind(item)
        binding.itemView.setOnClickListener {
            callback?.invoke(item)
        }
    }

}

class ListNotificationViewHolder(private val binding: NotificationItemBinding) :
    BaseViewHolder<NotificationUiModel, View>(binding.root) {

    public override fun bind(item: NotificationUiModel) {
        binding.tvDescription.text = item.title
        binding.tvUnread.visibility = if (item.status == "0") View.VISIBLE else View.GONE
        binding.tvTime.text =
            when (item.sendDate) {
                null -> ""
                else -> {
                    val currentDatetime = LocalDateTime.now(ZoneId.of(Constants.VN_TZ))
                    val notifDateTime = Utils.converToNotificationDateTime(item.sendDate)
                    notifDateTime?.let {
                        val hoursDiff = ChronoUnit.HOURS.between(notifDateTime, currentDatetime)
                        if (hoursDiff < 1) {
                            val minuteDiff = ChronoUnit.MINUTES.between(notifDateTime, currentDatetime)
                            return@let "${minuteDiff.toInt()} minutes ago"
                        } else if (hoursDiff in 1..23) {
                            return@let "${hoursDiff % 24} hours ago"
                        } else if (hoursDiff in 24..(28 * 24)) {
                            return@let "${(hoursDiff / 24).toInt()} days ago"
                        } else Utils.convertToNotificationDate(item.sendDate)
                    }
                }
            }
    }

}