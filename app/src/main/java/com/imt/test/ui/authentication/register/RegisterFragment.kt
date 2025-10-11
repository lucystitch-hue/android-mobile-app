package com.imt.test.ui.authentication.register

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import com.imt.test.BuildConfig
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.ActionType
import com.imt.test.common.util.Utils
import com.imt.test.common.util.navigateSafely
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentRegisterEmailBinding
import com.imt.test.ui.authentication.AuthActivity
import com.imt.test.ui.version_upgrade.ComparableVersion
import com.imt.test.ui.version_upgrade.VersionUpgradeDialogFragment
import dagger.hilt.android.AndroidEntryPoint

/*
* Oct 19, 2023: Added validation for half-width and full-width space (slide 6)
* Oct 19, 2023: Added validation for double-byte characters (slide 4)
* Oct 19, 2023: Auto convert uppercase to lowercase (slide 7)
* */

@AndroidEntryPoint
class RegisterFragment : BaseFragment<RegisterViewModel, FragmentRegisterEmailBinding>() {
    override val mViewModel: RegisterViewModel by hiltNavGraphViewModels(R.id.registerFragment)
    private val TAG = "RegisterFragment"

    override fun createViewBinding(inflater: LayoutInflater): FragmentRegisterEmailBinding {
        return FragmentRegisterEmailBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewBinding.tvRegisterEmailTitle.text = getString(R.string.register_email_title)
        mViewBinding.btSendCode.setOnClickListener {
//            findNavController().navigateSafely(
//                RegisterFragmentDirections.actionRegisterFragmentToConfirmationCodeFragment(
//                    ActionType.SIGNUP
//                )
//            )
            it.isEnabled = false
            requireActivity().currentFocus?.let {
                val inputManager =
                    requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                inputManager.hideSoftInputFromWindow(view.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
            }
            checkEmail()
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
        mViewBinding.textViewInquireRegister.setOnClickListener {
            Utils.goToInquiryExternal(mContext, 2)
        }
    }

    private fun checkEmail() {
        if (mViewBinding.etEmailAdd.text.toString().isEmpty()) {
            Toast.makeText(mContext, getString(R.string.empty_email), Toast.LENGTH_SHORT).show()
            mViewBinding.btSendCode.isEnabled = true
        } else {
            // Validate email address
            if (Utils.containsSpace(mViewBinding.etEmailAdd.text.toString())) {
                Toast.makeText(requireContext(), getString(R.string.space_error), Toast.LENGTH_SHORT).show()
                mViewBinding.btSendCode.isEnabled = true
            } else if (Utils.containsHalfWidthKatakana(mViewBinding.etEmailAdd.text.toString())){
                Toast.makeText(requireContext(), getString(R.string.valid_email), Toast.LENGTH_SHORT)
                    .show()
                mViewBinding.btSendCode.isEnabled = true
            }
            else if (!Utils.containsAscii(mViewBinding.etEmailAdd.text.toString())) {
                Toast.makeText(requireContext(), getString(R.string.double_byte_char_error), Toast.LENGTH_SHORT).show()
                mViewBinding.btSendCode.isEnabled = true
            }
            else if (Utils.isValidEmail(mViewBinding.etEmailAdd.text.toString())) checkVersion()
            else {
                Toast.makeText(requireContext(), getString(R.string.valid_email), Toast.LENGTH_SHORT).show()
                mViewBinding.btSendCode.isEnabled = true
            }
        }
    }

    override fun onDestroyView() {
        mViewBinding.progressIndicatorCheckEmail.isVisible = false
        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
        super.onDestroyView()
    }

    private fun checkEmailApi() {
        mViewModel.checkEmail(email = mViewBinding.etEmailAdd.text.toString()).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.progressIndicatorCheckEmail.isVisible = true
                    requireActivity().window.setFlags(
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                    )
                }

                Status.SUCCESS -> {
                    mViewBinding.btSendCode.isEnabled = true
                    mViewBinding.progressIndicatorCheckEmail.isVisible = false
                    requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                    it.data?.let { model ->
                        when (model.success) {
                            false -> if (model.message != null) {
                                Toast.makeText(requireContext(), model.message, Toast.LENGTH_SHORT).show()
                            }

                            true -> if (model.data != null) {
                                findNavController().navigateSafely(
                                    RegisterFragmentDirections.actionRegisterFragmentToConfirmationCodeFragment(
                                        ActionType.SIGNUP, model.data
                                    )
                                )
                            }
                        }
                    }
                }

                Status.ERROR -> {
                    mViewBinding.btSendCode.isEnabled = true
                    Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT)
                        .show()
                    mViewBinding.progressIndicatorCheckEmail.isVisible = false
                    requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                }
            }
        }

    }

    private fun checkVersion() {
        mViewModel.getUrgentNotice().observe(viewLifecycleOwner) { value ->
            when (value.status) {
                Status.LOADING -> {
                    mViewBinding.progressIndicatorCheckEmail.isVisible = true
                }

                Status.ERROR -> {
                    mViewBinding.btSendCode.isEnabled = true
                    Toast.makeText(mContext, value.message, Toast.LENGTH_SHORT).show()
                    mViewBinding.progressIndicatorCheckEmail.isVisible = false
                    Log.e(TAG, "Urgent Notice: " + value.message)
                }

                Status.SUCCESS -> {
                    mViewBinding.progressIndicatorCheckEmail.isVisible = false
                    value.data?.let { model ->
                        val forcedVer =
                            model.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0015" }?.sys01value
                        val latestVer =
                            model.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0017" }?.sys01value
                        val currentVer = BuildConfig.VERSION_NAME

                        Log.i(TAG, "forcedVer $forcedVer latestVer $latestVer currentVer $currentVer")

                        forcedVer?.let {
                            when (ComparableVersion(forcedVer).compareTo(ComparableVersion(currentVer))) {
                                in 1..Int.MAX_VALUE -> {
                                    Log.i(TAG, "forced upgrade available")
                                    AuthActivity.checkingVersion = true
                                    VersionUpgradeDialogFragment.newInstance(forcedUpgrade = true) { }
                                        .show(parentFragmentManager, null)
                                }

                                else -> {
                                    latestVer?.let {
                                        when (ComparableVersion(latestVer).compareTo(
                                            ComparableVersion(
                                                currentVer
                                            )
                                        )) {
                                            in 1..Int.MAX_VALUE -> {
                                                AuthActivity.checkingVersion = true
                                                Log.i(TAG, "normal upgrade available")
                                                VersionUpgradeDialogFragment.newInstance(
                                                    forcedUpgrade = false
                                                ) {
                                                    AuthActivity.checkingVersion = false
                                                    checkEmailApi()
                                                }.show(parentFragmentManager, null)
                                            }

                                            else -> {
                                                Log.i(TAG, "no need to upgrade")
                                                checkEmailApi()
                                            }
                                        }
                                    } ?: run { checkEmailApi() }
                                }
                            }
                        } ?: run {
                            latestVer?.let {
                                when (ComparableVersion(latestVer).compareTo(ComparableVersion(currentVer))) {
                                    in 1..Int.MAX_VALUE -> {
                                        AuthActivity.checkingVersion = true
                                        Log.i(TAG, "normal upgrade available")
                                        VersionUpgradeDialogFragment.newInstance(
                                            forcedUpgrade = false
                                        ) {
                                            AuthActivity.checkingVersion = false
                                            checkEmailApi()
                                        }.show(parentFragmentManager, null)
                                    }

                                    else -> {
                                        Log.i(TAG, "no need to upgrade")
                                        checkEmailApi()
                                    }
                                }
                            } ?: run { checkEmailApi() }
                        }
                    }
                }
            }
        }
    }
}