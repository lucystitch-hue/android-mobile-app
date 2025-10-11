package com.imt.test.ui.profile.app_withdrawal

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.messaging.FirebaseMessaging
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.Utils
import com.imt.test.common.util.topicMap
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentDialogWithdrawalBinding
import com.imt.test.ui.authentication.AuthActivity
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class AppWithdrawalDialog : DialogFragment() {
    private lateinit var mViewBinding: FragmentDialogWithdrawalBinding
    private val mViewModel by viewModels<AppWithdrawalViewModel>()
    private val TAG = "AppWithdrawalDialog"

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        mViewBinding = FragmentDialogWithdrawalBinding.inflate(layoutInflater)
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(mViewBinding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        mViewBinding.btCancelWithdraw.setOnClickListener {
            dialog.dismiss()
            findNavController().popBackStack(R.id.profileFragment, false)
        }

        mViewBinding.btWithdraw.setOnClickListener {
            val userId = Utils.getUserId(requireContext())
            mViewModel.deleteUser(userId).observe(this) {
                when (it.status) {
                    Status.LOADING -> {
                        mViewBinding.progressIndicatorWithdraw.isVisible = true
                        requireActivity().window.setFlags(
                            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        )
                    }

                    Status.SUCCESS -> {
                        mViewBinding.progressIndicatorWithdraw.isVisible = false
                        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                        it.data?.let { response ->
                            when (response.success) {
                                true -> {
                                    SharedPrefUtils.clearAllData(requireContext())
                                    val intent = Intent(requireContext(), AuthActivity::class.java)
                                    topicMap.forEach { topic ->
                                        FirebaseMessaging.getInstance().unsubscribeFromTopic(topic.value)
                                            .addOnCompleteListener { task ->
                                                if (!task.isSuccessful) {
                                                    Log.d(TAG, "${topic.value}: Unsubscribe failed")
                                                    return@addOnCompleteListener
                                                }
                                                Log.d(TAG, "${topic.value}: Unsubscribe Success")
                                            }
                                    }
                                    FirebaseMessaging.getInstance().unsubscribeFromTopic(Constants.EMERGENCY_TOPIC)
                                        .addOnCompleteListener { task ->
                                            if (!task.isSuccessful) {
                                                Log.d(TAG, "${Constants.EMERGENCY_TOPIC}: Unsubscribe failed")
                                                return@addOnCompleteListener
                                            }
                                            Log.d(TAG, "${Constants.EMERGENCY_TOPIC}: Unsubscribe Success")
                                        }
                                    startActivity(intent)
                                    requireActivity().finish()
                                }

                                false -> if (response.message != null){
                                    Toast.makeText(requireContext(), response.message, Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }

                    Status.ERROR -> {
                        if (it.message != null)
                            Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                        mViewBinding.progressIndicatorWithdraw.isVisible = false
                        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                    }
                }
            }
        }

        return dialog
    }
}