package com.imt.test.ui.profile.notification

import android.app.NotificationManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.Utils
import com.imt.test.common.util.navigateSafely
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentNotificationsBinding
import com.imt.test.ui.MainActivityViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class NotificationsFragment : BaseFragment<NotificationsViewModel, FragmentNotificationsBinding>() {
    override val mViewModel: NotificationsViewModel by hiltNavGraphViewModels(R.id.notificationsFragment)
    private var adapter: ListNotificationAdapter = ListNotificationAdapter {
        findNavController().navigateSafely(
            NotificationsFragmentDirections.notificationsFragmentToNotificationDetailFragment(
                messageCode = it.messageCode
            )
        )
        notificationManager.cancelAll()
    }
    private lateinit var notificationManager: NotificationManager

    override fun createViewBinding(inflater: LayoutInflater): FragmentNotificationsBinding {
        return FragmentNotificationsBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewBinding.rvNotification.adapter = adapter
        notificationManager = requireActivity().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        initialNotification()
    }

    private fun initialNotification() {
        mViewBinding.rvNotification.addItemDecoration(
            DividerItemDecoration(
                mViewBinding.rvNotification.context,
                DividerItemDecoration.VERTICAL
            ).apply {
                ResourcesCompat.getDrawable(resources, R.drawable.divider_dash, null)?.let {
                    setDrawable(it)
                }
            }
        )
        fetchData()

        mViewBinding.tvAllRead.setOnClickListener {
            mViewModel.markAllAsRead(Utils.getUserId(mContext)).observe(viewLifecycleOwner) {
                when (it.status) {
                    Status.LOADING -> {
                        mViewBinding.progressIndicatorNotificationList.isVisible = true
                        mViewBinding.root.setAllEnabled(false)
                    }

                    Status.ERROR -> {
                        mViewBinding.progressIndicatorNotificationList.isVisible = false
                        mViewBinding.root.setAllEnabled(true)
                        Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                    }

                    Status.SUCCESS -> {
                        mViewBinding.progressIndicatorNotificationList.isVisible = false
                        mViewBinding.root.setAllEnabled(true)
                        it.data?.let { response ->
                            when (response.success) {
                                false ->
                                    response.message?.let {
                                        Toast.makeText(requireContext(), response.message, Toast.LENGTH_SHORT).show()
                                    }

                                true -> response.data?.run {
                                    adapter.submitList(this)
                                    val mainActivityViewModel by activityViewModels<MainActivityViewModel>()
                                    mainActivityViewModel.setShowBadge(false)
                                    notificationManager.cancelAll()
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun View.setAllEnabled(enabled: Boolean) {
        isEnabled = enabled
        if (this is ViewGroup) children.forEach { child -> child.setAllEnabled(enabled) }
    }

    private fun fetchData() {
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // this block is automatically executed when moving into
                // the started state, and cancelled when stopping.
                while (true) {
                    mViewModel.fetchNotification(Utils.getUserId(mContext)).observe(viewLifecycleOwner) { it ->
                        when (it.status) {
                            Status.LOADING -> {
                                mViewBinding.progressIndicatorNotificationList.isVisible = true
                                mViewBinding.root.setAllEnabled(false)
                            }

                            Status.ERROR -> {
                                mViewBinding.progressIndicatorNotificationList.isVisible = false
                                mViewBinding.root.setAllEnabled(true)
                                Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                            }

                            Status.SUCCESS -> {
                                mViewBinding.progressIndicatorNotificationList.isVisible = false
                                mViewBinding.root.setAllEnabled(true)
                                it.data?.let { response ->
                                    when (response.success) {
                                        false -> response.message?.let {
                                            Toast.makeText(requireContext(), response.message, Toast.LENGTH_SHORT)
                                                .show()
                                        }

                                        true -> {
                                            response.data?.let {
                                                adapter.submitList(it)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    delay(30000L)
                }
            }
        }
    }
}