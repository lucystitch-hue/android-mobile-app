package com.imt.test.ui.profile.send_otp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.ActionType
import com.imt.test.common.util.Utils
import com.imt.test.common.util.navigateSafely
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentSendOtpBinding
import com.imt.test.ui.models.ChangePasswordParams
import com.imt.test.ui.models.SignUpDataUiModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SendOtpFragment : BaseFragment<SendOtpViewModel, FragmentSendOtpBinding>() {
    override val mViewModel: SendOtpViewModel by hiltNavGraphViewModels(R.id.sendOtpFragment)
    private val args: SendOtpFragmentArgs by navArgs()
    override fun createViewBinding(inflater: LayoutInflater): FragmentSendOtpBinding {
        return FragmentSendOtpBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mViewBinding.btProceedOtp.setOnClickListener {
            sendOtpAndNavigate()
        }

        mViewBinding.btCancelOtp.setOnClickListener {
            findNavController().popBackStack()
        }
    }


    private fun sendOtpAndNavigate() {
        val email = Utils.getUserEmail(mContext)
        mViewModel.sendOtp(email).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.progressIndicatorSendOtp.isVisible = true
                    mViewBinding.btProceedOtp.isEnabled = false
                    mViewBinding.btCancelOtp.isEnabled = false
                }

                Status.ERROR -> {
                    mViewBinding.progressIndicatorSendOtp.isVisible = false
                    mViewBinding.btProceedOtp.isEnabled = true
                    mViewBinding.btCancelOtp.isEnabled = true
                    Toast.makeText(requireContext(), it.message.toString(), Toast.LENGTH_SHORT).show()
                }

                Status.SUCCESS -> {
                    mViewBinding.progressIndicatorSendOtp.isVisible = false
                    mViewBinding.btProceedOtp.isEnabled = true
                    mViewBinding.btCancelOtp.isEnabled = true
                    it.data?.let { baseResponseUiModel ->
                        when (baseResponseUiModel.success) {
                            true -> {
                                baseResponseUiModel.data?.let { data ->
                                    if (args.actionType == ActionType.CHANGE_CURRENT_PASSWORD) {
                                        val changePasswordParams = ChangePasswordParams(
                                            userId = data.userId.toString(),
                                            requestId = data.requestId.toString(),
                                            requestState = data.requestState.toString(),
                                            email = email
                                        )
                                        findNavController().navigateSafely(
                                            SendOtpFragmentDirections.actionSendOtpFragmentToConfirmationCodeFragment(
                                                actionType = args.actionType,
                                                changePasswordParams = changePasswordParams
                                            )
                                        )
                                    } else if (args.actionType == ActionType.CHANGE_FORGOTTEN_PASSWORD) {
                                        val signUpDataUiModel = SignUpDataUiModel(
                                            userId = baseResponseUiModel.data.userId.toString(),
                                            factorId = baseResponseUiModel.data.requestId.toString(),
                                            requestState = baseResponseUiModel.data.requestState.toString(),
                                            requestId = baseResponseUiModel.data.requestId.toString(),
                                            email = email
                                        )
                                        findNavController().navigateSafely(
                                            SendOtpFragmentDirections.actionSendOtpFragmentToConfirmationCodeFragment(
                                                ActionType.CHANGE_FORGOTTEN_PASSWORD,
                                                signUpData = signUpDataUiModel
                                            )
                                        )
                                    }
                                }
                            }

                            false -> baseResponseUiModel.message?.let {
                                Toast.makeText(requireContext(), baseResponseUiModel.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }
    }
}