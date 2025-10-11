package com.imt.test.ui.profile.sign_out

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.messaging.FirebaseMessaging
import com.imt.test.common.Constants
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.Utils
import com.imt.test.databinding.FragmentDialogSignOutBinding
import com.imt.test.ui.authentication.AuthActivity

class SignOutDialogFragment : DialogFragment() {
    private val TAG = "SignOutDialogFragment"
    private lateinit var binding: FragmentDialogSignOutBinding
//    private val mViewModel by viewModels<SignOutViewModel>()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogSignOutBinding.inflate(layoutInflater)
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        binding.btSignOut.setOnClickListener {
//            val userKbn = try {
//                Gson().fromJson(
//                    SharedPrefUtils.getStringData(requireContext(), SharedPrefUtils.USER_INFO_LOGGED_IN),
//                    UserInfoDataUiModel::class.java
//                ).userKbn
//            } catch (_: Exception) {
//                ""
//            }

            FirebaseMessaging.getInstance().deleteToken().addOnCompleteListener {
                if (!it.isSuccessful) {
                    Log.d(TAG, "Token deleted")
                    return@addOnCompleteListener
                }
                Log.d(TAG, "Token deleted")
            }

//            if (userKbn == UserType.TEST.type) FirebaseMessaging.getInstance()
//                .unsubscribeFromTopic(Constants.TEST_USER_TOPIC).addOnCompleteListener {
//                    if (!it.isSuccessful) {
//                        Log.d(
//                            TAG, "${Constants.TEST_USER_TOPIC}: Unsubscribe failed"
//                        )
//                        return@addOnCompleteListener
//                    }
//                    Log.e(TAG, "${Constants.TEST_USER_TOPIC}: Unsubscribe success")
//                }
//
//            topicMap.forEach { (_, v) ->
//                FirebaseMessaging.getInstance().unsubscribeFromTopic(
//                    if (userKbn == UserType.TEST.type) {
//                        v + "TEST"
//                    } else v
//                ).addOnCompleteListener {
//                    if (!it.isSuccessful) {
//                        Log.d(
//                            TAG, "${
//                                if (userKbn == UserType.TEST.type) {
//                                    v + "TEST"
//                                } else {
//                                    v
//                                }
//                            }: Unsubscribe failed"
//                        )
//                        return@addOnCompleteListener
//                    }
//                    Log.d(
//                        TAG, "${
//                            if (userKbn == UserType.TEST.type) {
//                                v + "TEST"
//                            } else {
//                                v
//                            }
//                        }: Unsubscribe Success"
//                    )
//                }
//
//            }

            goBackToAuth()
//            val userId = try {
//                Gson().fromJson(
//                    SharedPrefUtils.getStringData(requireContext(), SharedPrefUtils.USER_INFO_LOGGED_IN),
//                    UserInfoDataUiModel::class.java
//                ).userId
//            } catch (ex: Exception) {
//                Log.e(TAG, ex.toString())
//                ""
//            }
//            val key = SharedPrefUtils.FCM_TOKEN + userId
//            val savedToken = SharedPrefUtils.getStringData(requireContext(), key)
//            savedToken?.let {
//                mViewModel.dropToken(savedToken).observe(this) {
//                    when (it.status) {
//                        Status.LOADING -> {}
//                        Status.ERROR -> {
//                            Log.e(TAG, "FCM token not deleted")
//                            FirebaseMessaging.getInstance().deleteToken().addOnCompleteListener { task ->
//                                if (!task.isSuccessful) {
//                                    Toast.makeText(
//                                        requireContext(),
//                                        it.message,
//                                        Toast.LENGTH_SHORT
//                                    ).show()
//                                } else {
//                                    SharedPrefUtils.clearData(requireContext(), key)
//                                    goBackToAuth()
//                                }
//                            }
//                        }
//
//                        Status.SUCCESS -> {
//                            it.data?.let { response ->
//                                when (response.success) {
//                                    false -> {
//                                        Log.i(TAG, "FCM token not deleted")
//                                        FirebaseMessaging.getInstance().deleteToken().addOnCompleteListener { task ->
//                                            if (!task.isSuccessful) {
//                                                response.message?.let {
//                                                    Toast.makeText(
//                                                        requireContext(),
//                                                        response.message,
//                                                        Toast.LENGTH_SHORT
//                                                    ).show()
//                                                }
//                                            } else {
//                                                SharedPrefUtils.clearData(requireContext(), key)
//                                                goBackToAuth()
//                                            }
//                                        }
//                                    }
//
//                                    true -> {
//                                        Log.i(TAG, "FCM token deleted")
//                                        SharedPrefUtils.clearData(requireContext(), key)
//                                        goBackToAuth()
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//            }
        }

        binding.btnStop.setOnClickListener {
            dialog.dismiss()
        }
        return dialog
    }

    private fun goBackToAuth() {
        dialog?.dismiss()
        Utils.logEventAF(requireContext(), Constants.AF_LOGOUT)
        val intent = Intent(requireContext(), AuthActivity::class.java)
        intent.putExtra(Constants.BACK_FROM_MAIN, true)
        SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.IS_LOGGED_IN, false)
        startActivity(intent)
        requireActivity().finishAffinity()
    }
}