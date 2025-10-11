package com.imt.test.ui.profile.change_email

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
import com.imt.test.common.util.Utils
import com.imt.test.common.util.blockUi
import com.imt.test.common.util.navigateSafely
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentRegisterEmailProfileBinding
import dagger.hilt.android.AndroidEntryPoint

/*
* Oct 19, 2023: Added validation for half-width and full-width space (slide 6)
* Oct 19, 2023: Added validation for double-byte characters (slide 4)
* * Oct 19, 2023: Auto convert uppercase to lowercase (slide 7)
* */

@AndroidEntryPoint
class RegisterEmailFragment : BaseFragment<RegisterEmailViewModel, FragmentRegisterEmailProfileBinding>() {
    override val mViewModel: RegisterEmailViewModel by hiltNavGraphViewModels(R.id.registerEmailFragment)
    private val args: RegisterEmailFragmentArgs by navArgs()

    override fun createViewBinding(inflater: LayoutInflater): FragmentRegisterEmailProfileBinding {
        return FragmentRegisterEmailProfileBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        mViewBinding.btSendCode.setOnClickListener {
            val newEmail: String = mViewBinding.etEmailAdd.text.toString()
            if (mViewBinding.etEmailAdd.text.toString().isEmpty()) Toast.makeText(
                requireContext(),
                getString(R.string.empty_email),
                Toast.LENGTH_SHORT
            ).show()
            else {
                if (Utils.containsSpace(newEmail)) Toast.makeText(
                    requireContext(),
                    getString(R.string.space_error),
                    Toast.LENGTH_SHORT
                ).show()
                else if (Utils.containsHalfWidthKatakana(mViewBinding.etEmailAdd.text.toString()))
                    Toast.makeText(requireContext(), getString(R.string.valid_email), Toast.LENGTH_SHORT)
                        .show()
                else if (!Utils.containsAscii(mViewBinding.etEmailAdd.text.toString()))
                    Toast.makeText(requireContext(), getString(R.string.double_byte_char_error), Toast.LENGTH_SHORT)
                        .show()
                else if (Utils.isValidEmail(newEmail)) {
                    requireActivity().blockUi(true)
                    it.isEnabled = false
                    requestEmail(newEmail, args.password)
                } else {
                    Toast.makeText(mContext, getString(R.string.valid_email), Toast.LENGTH_SHORT).show()
                }
            }
        }

//        mViewBinding.etEmailAdd.filters += object : InputFilter.AllCaps() {
//            override fun filter(
//                source: CharSequence?,
//                start: Int,
//                end: Int,
//                dest: Spanned?,
//                dstart: Int,
//                dend: Int
//            ): CharSequence {
//                return source.toString().lowercase()
//            }
//        }
    }

    private fun requestEmail(newEmail: String, currentPassword: String) {
        mViewModel.requestEmail(Utils.getUserId(mContext), newEmail, currentPassword).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.progressBarChangeEmail.isVisible = true
                }

                Status.SUCCESS -> {
                    requireActivity().blockUi(false)
                    mViewBinding.btSendCode.isEnabled = true
                    mViewBinding.progressBarChangeEmail.isVisible = false
                    it.data?.let { baseResponseUiModel ->
                        when (baseResponseUiModel.success) {
                            true -> {
                                findNavController().navigateSafely(
                                    RegisterEmailFragmentDirections
                                        .actionRegisterEmailFragmentToRequestChangeEmailSuccessFragment(
                                            newEmail = newEmail,
                                            currentPassword = args.password
                                        )
                                )
                            }

                            false -> findNavController().navigateSafely(
                                RegisterEmailFragmentDirections
                                    .actionRegisterEmailFragmentToRequestChangeEmailFailedFragment()
                            )
                        }
                    }
                }

                Status.ERROR -> {
                    mViewBinding.btSendCode.isEnabled = true
                    requireActivity().blockUi(false)
                    mViewBinding.progressBarChangeEmail.isVisible = false
                    findNavController().navigateSafely(
                        RegisterEmailFragmentDirections
                            .actionRegisterEmailFragmentToRequestChangeEmailFailedFragment()
                    )
                }
            }
        }
    }

    override fun onDestroyView() {
        requireActivity().blockUi(false)
        super.onDestroyView()
    }
}
