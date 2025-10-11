package com.imt.test.ui.profile.notification

import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.UnderlineSpan
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.Utils
import com.imt.test.common.util.navigateSafely
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentNotificationDetailBinding
import com.imt.test.ui.MainActivityViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

@AndroidEntryPoint
class NotificationDetailFragment :
    BaseFragment<NotificationDetailViewModel, FragmentNotificationDetailBinding>() {
    override val mViewModel: NotificationDetailViewModel by hiltNavGraphViewModels(R.id.notificationDetailFragment)
    private val args by navArgs<NotificationDetailFragmentArgs>()

    override fun createViewBinding(inflater: LayoutInflater): FragmentNotificationDetailBinding {
        return FragmentNotificationDetailBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewBinding.ivNotifDetailClock.isVisible = false
        setupDetail()
    }

    private fun setupDetail() {
        val userId = Utils.getUserId(mContext)
        mViewModel.getNotificationDetail(userId, args.messageCode).observe(viewLifecycleOwner) {
            mViewBinding.progressIndicatorNotification.isVisible = true
            when (it.status) {
                Status.LOADING -> {}
                Status.SUCCESS -> {
                    mViewBinding.progressIndicatorNotification.isVisible = false
                    it.data?.let { res ->
                        when (res.success) {
                            true -> {
                                res.data?.let { data ->
                                    mViewBinding.tvTitleNotification.text = data.title
                                    mViewBinding.ivNotifDetailClock.isVisible = true
                                    mViewBinding.tvTime.text = when (data.sendDate) {
                                        null -> ""
                                        else -> {
                                            val currentDatetime = LocalDateTime.now(ZoneId.of(Constants.VN_TZ))
                                            val notifDateTime = Utils.converToNotificationDateTime(data.sendDate)
                                            notifDateTime?.let {
                                                val hoursDiff = ChronoUnit.HOURS.between(notifDateTime, currentDatetime)
                                                if (hoursDiff < 1) {
                                                    val minuteDiff =
                                                        ChronoUnit.MINUTES.between(notifDateTime, currentDatetime)
                                                    return@let "${minuteDiff.toInt()} minutes ago"
                                                } else if (hoursDiff in 1..23) {
                                                    return@let "${hoursDiff % 24} hours ago"
                                                } else if (hoursDiff in 24..(28 * 24)) {
                                                    return@let "${(hoursDiff / 24).toInt()} days ago"
                                                } else Utils.convertToNotificationDate(data.sendDate)
                                            }
                                        }
                                    }
                                    val message = data.message ?: ""
                                    val url = data.url ?: ""
                                    val spannableString = SpannableString("$message $url")
                                    if (url.isNotEmpty()) {
                                        spannableString.setSpan(
                                            UnderlineSpan(),
                                            message.length + 1,
                                            spannableString.length,
                                            Spannable.SPAN_INCLUSIVE_INCLUSIVE
                                        )
                                        spannableString.setSpan(
                                            object : ClickableSpan() {
                                                override fun onClick(widget: View) {
                                                    findNavController().navigateSafely(
                                                        NotificationDetailFragmentDirections.actionNotificationDetailFragmentToWebViewFragment(
                                                            url
                                                        )
                                                    )
//                                                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                                }
                                            }, message.length + 1,
                                            spannableString.length,
                                            Spannable.SPAN_INCLUSIVE_INCLUSIVE
                                        )
                                    }
                                    mViewBinding.tvContent.apply {
                                        text = spannableString.trim()
                                        isClickable = true
                                        movementMethod = LinkMovementMethod.getInstance()
                                    }
                                }
                                mViewModel.getCountNotification(userId).observe(viewLifecycleOwner) { resource ->
                                    when (resource.status) {
                                        Status.LOADING -> {}
                                        Status.SUCCESS -> {
                                            val mainActivityViewModel by activityViewModels<MainActivityViewModel>()
                                            resource.data?.let { baseResponseUiModel ->
                                                when (baseResponseUiModel.success) {
                                                    true -> {
                                                        val count = baseResponseUiModel.data?.count
                                                        count?.let { it1 ->
                                                            SharedPrefUtils.saveData(
                                                                mContext, SharedPrefUtils.NUM_NOTI,
                                                                it1
                                                            )
                                                        }
                                                        if (count != 0 && count != null) {
                                                            mainActivityViewModel.setShowBadge(true)
                                                        } else {
                                                            mainActivityViewModel.setShowBadge(false)
                                                        }
                                                    }

                                                    false -> {
                                                    }
                                                }
                                            }
                                        }

                                        Status.ERROR -> {
                                            Toast.makeText(mContext, resource.message, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }

                            else -> Toast.makeText(requireContext(), res.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                Status.ERROR -> {
                    Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                    mViewBinding.progressIndicatorNotification.isVisible = false
                }
            }
        }
    }
}