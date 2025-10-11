/*
* Date: March 7, 2024
* Description: Remove Encryption
* */
package com.imt.test.ui.authentication.newPassword

import android.content.Context
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.text.method.SingleLineTransformationMethod
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.gson.Gson
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.ActionType
import com.imt.test.common.util.EncryptedSharedPrefUtil
import com.imt.test.common.util.Utils
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentNewPasswordBinding
import com.imt.test.ui.MainActivity
import com.imt.test.ui.authentication.AuthActivity
import com.imt.test.ui.models.LoginInfo
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NewPasswordFragment : BaseFragment<NewPasswordViewModel, FragmentNewPasswordBinding>() {
    private val TAG = "NewPasswordFragment"
    override val mViewModel: NewPasswordViewModel by hiltNavGraphViewModels(R.id.newPasswordFragment)
    private val args: NewPasswordFragmentArgs by navArgs()

    //    private var isShow = false
    override fun createViewBinding(inflater: LayoutInflater): FragmentNewPasswordBinding {
        return FragmentNewPasswordBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (requireActivity() is MainActivity) mViewBinding.viewSpacer.visibility = View.GONE

        if (args.actionType == ActionType.RESET_PASSWORD) mViewBinding.llNewPassword.visibility =
            View.GONE

        mViewBinding.etNewPassword.doOnTextChanged { _, _, _, _ -> setBtnState() }
        mViewBinding.etNewPasswordConfirm.doOnTextChanged { _, _, _, _ ->
//            if (!isShow) {
//                isShow = true
//                viewLifecycleOwner.lifecycleScope.launch {
//                    delay(3000L)
//                    isShow = false
//                }
//                if (!Utils.isValidPassword(mViewBinding.etNewPassword.text.toString())) {
//                    Toast.makeText(mContext, getString(R.string.incorrect_password_format), Toast.LENGTH_SHORT).show()
//                }
//            }
            setBtnState()
        }
//        mViewBinding.etNewPassword.removeStyling()
//        mViewBinding.etNewPasswordConfirm.removeStyling()
        mViewBinding.ivPasswordVisibility.setOnClickListener {
            if (mViewBinding.etNewPassword.transformationMethod is PasswordTransformationMethod) {
                mViewBinding.ivPasswordVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_invisible, null)
                )
                mViewBinding.etNewPassword.transformationMethod = SingleLineTransformationMethod()
            } else {
                mViewBinding.etNewPassword.transformationMethod = PasswordTransformationMethod()
                mViewBinding.ivPasswordVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_visible, null)
                )
            }
            mViewBinding.etNewPassword.setSelection(mViewBinding.etNewPassword.text?.length ?: 0)
        }

        mViewBinding.ivPasswordConfirmVisibility.setOnClickListener {
            if (mViewBinding.etNewPasswordConfirm.transformationMethod is PasswordTransformationMethod) {
                mViewBinding.ivPasswordConfirmVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_invisible, null)
                )
                mViewBinding.etNewPasswordConfirm.transformationMethod = SingleLineTransformationMethod()
            } else {
                mViewBinding.etNewPasswordConfirm.transformationMethod = PasswordTransformationMethod()
                mViewBinding.ivPasswordConfirmVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_visible, null)
                )
            }
            mViewBinding.etNewPasswordConfirm.setSelection(mViewBinding.etNewPasswordConfirm.text?.length ?: 0)
        }

        mViewBinding.btReset.setOnClickListener {
            requireActivity().currentFocus?.let {
                val inputManager =
                    requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                inputManager.hideSoftInputFromWindow(
                    view.windowToken,
                    InputMethodManager.HIDE_NOT_ALWAYS
                )
            }
            val newPwd = mViewBinding.etNewPassword.text.toString()
            val confirmNewPwd = mViewBinding.etNewPasswordConfirm.text.toString()
            if (!Utils.isValidPassword(newPwd)) Toast.makeText(
                mContext,
                getString(R.string.incorrect_password_format),
                Toast.LENGTH_SHORT
            ).show()
            else if (confirmNewPwd != newPwd) {
                Toast.makeText(
                    mContext,
                    getString(R.string.passwords_not_match),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                mViewModel.resetPwd(args.userId, confirmNewPwd).observe(viewLifecycleOwner) {
                    when (it.status) {
                        Status.LOADING -> mViewBinding.progressIndicator.isVisible = true
                        Status.SUCCESS -> {
                            mViewBinding.progressIndicator.isVisible = false
                            it.data?.let { baseResponseUiModel ->
                                when (baseResponseUiModel.success) {
                                    true -> {
                                        if (args.actionType == ActionType.CHANGE_FORGOTTEN_PASSWORD) Utils.changeSavedInfo(
                                            requireContext(), false, confirmNewPwd
                                        )
                                        else if (args.actionType == ActionType.RESET_PASSWORD) {
                                            baseResponseUiModel.message?.let { msg ->
                                                Toast.makeText(
                                                    requireContext(),
                                                    msg,
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                            val loginInfo = try {
                                                Gson().fromJson(
                                                    EncryptedSharedPrefUtil.getInfo(requireContext()),
                                                    LoginInfo::class.java
                                                )
                                            } catch (ex: Exception) {
                                                Log.e(TAG, ex.toString())
                                                null
                                            }
                                            loginInfo?.let {
                                                if (args.email == loginInfo.email) {
                                                    Utils.changeSavedInfo(
                                                        requireContext(),
                                                        false,
                                                        newPwd
                                                    )
                                                }
                                            }
                                        }
                                        navigate()

                                    }

                                    false -> {
                                        baseResponseUiModel.message?.let { msg ->
                                            Toast.makeText(
                                                requireContext(),
                                                msg,
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            }
                        }

                        Status.ERROR -> {
                            mViewBinding.progressIndicator.isVisible = false
                            it.message?.let { msg ->
                                Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun navigate() {
        if (requireActivity() is AuthActivity) findNavController().popBackStack(
            R.id.loginFragment,
            false
        )
        else if (requireActivity() is MainActivity) findNavController().popBackStack(
            R.id.profileFragment,
            false
        )
    }

    private fun setBtnState() {
        if (mViewBinding.etNewPassword.text.toString().isNotEmpty() &&
            mViewBinding.etNewPasswordConfirm.text.toString().isNotEmpty()
        ) {
            mViewBinding.btReset.apply {
                isEnabled = true
                backgroundTintList =
                    ColorStateList.valueOf(
                        ResourcesCompat.getColor(
                            resources,
                            R.color.button_enable,
                            null
                        )
                    )
            }

        } else {
            mViewBinding.btReset.apply {
                isEnabled = false
                backgroundTintList =
                    ColorStateList.valueOf(
                        ResourcesCompat.getColor(
                            resources,
                            R.color.button_disable,
                            null
                        )
                    )
            }
        }
    }
}