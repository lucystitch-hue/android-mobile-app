package com.imt.test.ui.profile.change_email

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.Utils
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentVerifyEmailBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VerifyEmailFragment : BaseFragment<VerifyEmailViewModel, FragmentVerifyEmailBinding>() {
    override val mViewModel: VerifyEmailViewModel by hiltNavGraphViewModels(R.id.verifyEmailFragment)

    private val params by navArgs<VerifyEmailFragmentArgs>()
    override fun createViewBinding(inflater: LayoutInflater): FragmentVerifyEmailBinding {
        return FragmentVerifyEmailBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        var changeEmailParams = params.changeEmailParams
        mViewBinding.btnChange.setOnClickListener {
            changeEmailParams?.let { it1 ->
                mViewModel.updateEmail(
                    userId = it1.userId,
                    newEmail = it1.newEmail,
                    otpCode = mViewBinding.edtVerifyCode.text.toString(),
                    requestId = it1.requestId,
                    requestState = it1.requestState
                ).observe(viewLifecycleOwner) {
                    when (it.status) {
                        Status.LOADING -> {}
                        Status.SUCCESS -> it.data?.let { model ->
                            when (model.success) {
                                false -> model.message?.let {
                                    Toast.makeText(requireContext(), model.message, Toast.LENGTH_SHORT).show()
                                }

                                true -> {
//                                    Toast.makeText(requireContext(), model.message, Toast.LENGTH_SHORT).show()
                                    if (SharedPrefUtils.getBooleanData(
                                            requireContext(),
                                            SharedPrefUtils.BIOMETRIC_ACTIVATED
                                        )
                                    ) {
                                        Utils.changeSavedInfo(context = requireContext(), isEmail = true, it1.newEmail)
                                    }
                                    findNavController().popBackStack(R.id.profileFragment, false)
                                }
                            }
                        }

                        Status.ERROR -> Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        mViewBinding.btnResent.setOnClickListener {
            val email = Utils.getUserEmail(mContext)
            changeEmailParams?.let {
                mViewModel.sendOtp(email).observe(viewLifecycleOwner) {
                    when (it.status) {
                        Status.LOADING -> {
                            mViewBinding.tvCodeResent.visibility = View.INVISIBLE
                        }

                        Status.SUCCESS -> {
                            it.data?.let { baseResponseUiModel ->
                                when (baseResponseUiModel.success) {
                                    true -> {
                                        mViewBinding.tvCodeResent.visibility = View.VISIBLE
                                        changeEmailParams = baseResponseUiModel.data?.let { it2 ->
                                            changeEmailParams!!.copy(
                                                requestId = it2.requestId.toString(),
                                                requestState = it2.requestState.toString(),
                                            )
                                        }
                                    }

                                    false -> baseResponseUiModel.message?.let {
                                        Toast.makeText(
                                            requireContext(),
                                            baseResponseUiModel.message,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }

                        Status.ERROR -> {
                            Toast.makeText(mContext, "ERROR: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }
}