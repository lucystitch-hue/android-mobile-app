/*
* Date: March 7, 2024
* Description: Remove Encryption
* */
package com.imt.test.ui.profile.change_email

import android.content.Context
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.text.method.SingleLineTransformationMethod
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.doOnTextChanged
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import com.google.gson.Gson
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.*
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentChangeEmailBinding
import com.imt.test.ui.models.LoginInfo
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChangeEmailFragment : BaseFragment<ChangeEmailViewModel, FragmentChangeEmailBinding>() {
    override val mViewModel: ChangeEmailViewModel by hiltNavGraphViewModels(R.id.changeEmailFragment)

    override fun createViewBinding(inflater: LayoutInflater): FragmentChangeEmailBinding {
        return FragmentChangeEmailBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val email = Utils.getUserEmail(mContext)
        mViewBinding.tvOldEmail.text = email
        mViewBinding.btnChange.setOnClickListener {
            requireActivity().currentFocus?.let {
                val inputManager =
                    requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                inputManager.hideSoftInputFromWindow(view.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
            }
            mViewBinding.progressIndicatorCheckEmail.show()
            requireActivity().blockUi(true)
            mViewBinding.root.setAllEnabled(false)
            verifyPassword(email, mViewBinding.edtCurrentPassword.text.toString())
//            val currentPassword = try {
//                Gson().fromJson(EncryptedSharedPrefUtil.getInfo(requireContext()), LoginInfo::class.java).password
//            } catch (ex: Exception) {
//                null
//            }
//            if (mViewBinding.edtCurrentPassword.text.toString() == currentPassword) {
//                findNavController().navigateSafely(
//                    ChangeEmailFragmentDirections.changeEmailFragmentToRegisterEmailFragment(
//                        mViewBinding.edtCurrentPassword.text.toString()
//                    )
//                )
//                mViewBinding.edtCurrentPassword.setText("")
//            } else {
//                Toast.makeText(requireContext(), getString(R.string.incorrect_password), Toast.LENGTH_SHORT).show()
//            }
        }

        mViewBinding.edtCurrentPassword.doOnTextChanged { _, _, _, _ -> setBtnState() }
//        mViewBinding.edtCurrentPassword.removeStyling()
        mViewBinding.ivPasswordVisibility.setOnClickListener {
            if (mViewBinding.edtCurrentPassword.transformationMethod is PasswordTransformationMethod) {
                mViewBinding.ivPasswordVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_invisible, null)
                )
                mViewBinding.edtCurrentPassword.transformationMethod = SingleLineTransformationMethod()
            } else {
                mViewBinding.edtCurrentPassword.transformationMethod = PasswordTransformationMethod()
                mViewBinding.ivPasswordVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_visible, null)
                )
            }
            mViewBinding.edtCurrentPassword.setSelection(mViewBinding.edtCurrentPassword.text?.length ?: 0)
        }
    }

    private fun setBtnState() {
        if (Utils.isValidPasswordOld(mViewBinding.edtCurrentPassword.text.toString())) {
            mViewBinding.btnChange.isEnabled = true
            mViewBinding.btnChange.backgroundTintList =
                ColorStateList.valueOf(ResourcesCompat.getColor(resources, R.color.button_enable, null))
        } else {
            mViewBinding.btnChange.isEnabled = false
            mViewBinding.btnChange.backgroundTintList =
                ColorStateList.valueOf(ResourcesCompat.getColor(resources, R.color.button_disable, null))
        }
    }

    private fun verifyPassword(email: String, enteredPass: String) {
        mViewModel.verifyPass(email, enteredPass).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {}
                Status.ERROR -> {
                    mViewBinding.progressIndicatorCheckEmail.hide()
                    requireActivity().blockUi(false)
                    mViewBinding.root.setAllEnabled(true)
                    it.message?.let { msg -> Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show() }
                }

                Status.SUCCESS -> {
                    mViewBinding.progressIndicatorCheckEmail.hide()
                    requireActivity().blockUi(false)
                    mViewBinding.root.setAllEnabled(true)
                    it.data?.let { response ->
                        if (response.success) {
                            val savedPassword = try {
                                Gson().fromJson(
                                    EncryptedSharedPrefUtil.getInfo(mContext),
                                    LoginInfo::class.java
                                ).password
                            } catch (ex: Exception) {
                                null
                            } ?: ""
                            // update password if saved pass is different from the entered one
                            if (enteredPass != savedPassword) Utils.changeSavedInfo(
                                mContext,
                                isEmail = false,
                                newInfo = enteredPass
                            )
                            findNavController().navigateSafely(
                                ChangeEmailFragmentDirections.changeEmailFragmentToRegisterEmailFragment(
                                    mViewBinding.edtCurrentPassword.text.toString()
                                )
                            )
                        } else {
                            response.message?.let { errMsg ->
                                Toast.makeText(mContext, errMsg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        requireActivity().blockUi(false)
    }
}