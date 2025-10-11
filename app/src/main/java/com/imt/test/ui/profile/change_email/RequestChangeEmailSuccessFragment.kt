package com.imt.test.ui.profile.change_email

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.navArgs
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.Utils
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentRequestChangeEmailSuccessBinding
import dagger.hilt.android.AndroidEntryPoint

/*
* Oct 18, 2023: Display a success message and remove orange text when resend button is clicked, matching iOS behaviour
* Slide 3
* */


@AndroidEntryPoint
class RequestChangeEmailSuccessFragment :
    BaseFragment<RequestChangeEmailSuccessViewModel, FragmentRequestChangeEmailSuccessBinding>() {
    override val mViewModel: RequestChangeEmailSuccessViewModel by hiltNavGraphViewModels(R.id.requestChangeEmailSuccessFragment)
    private val args: RequestChangeEmailSuccessFragmentArgs by navArgs()
    override fun createViewBinding(inflater: LayoutInflater): FragmentRequestChangeEmailSuccessBinding {
        return FragmentRequestChangeEmailSuccessBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mViewBinding.btResendRequestSuccess.setOnClickListener {
            val userId = Utils.getUserId(mContext)
            mViewModel.requestEmail(userId, args.newEmail, args.currentPassword).observe(viewLifecycleOwner) {
                when (it.status) {
                    Status.LOADING -> {
                        mViewBinding.progressIndicatorRequestChangeEmailSuccess.isVisible = true
//                        mViewBinding.tvResendOkRequestSuccess.visibility = View.INVISIBLE
                    }

                    Status.SUCCESS -> {
                        mViewBinding.progressIndicatorRequestChangeEmailSuccess.isVisible = false
                        it.data?.let { baseResponseUiModel ->
                            when (baseResponseUiModel.success) {
                                true -> {
//                                    mViewBinding.tvResendOkRequestSuccess.visibility = View.VISIBLE
                                    baseResponseUiModel.message?.let {
                                        Toast.makeText(
                                            requireContext(),
                                            baseResponseUiModel.message,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }

                                false -> {
//                                    mViewBinding.tvResendOkRequestSuccess.visibility = View.INVISIBLE
                                    baseResponseUiModel.message?.let {
                                        Toast.makeText(
                                            requireContext(),
                                            baseResponseUiModel.message,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }
                    }

                    Status.ERROR -> {
                        mViewBinding.tvResendOkRequestSuccess.visibility = View.INVISIBLE
                        mViewBinding.tvResendOkRequestSuccess.isVisible = false
                        Toast.makeText(mContext, "ERROR: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}