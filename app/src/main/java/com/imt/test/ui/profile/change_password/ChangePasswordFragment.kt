package com.imt.test.ui.profile.change_password

import android.app.AlertDialog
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
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import com.google.gson.Gson
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.ActionType
import com.imt.test.common.util.EncryptedSharedPrefUtil
import com.imt.test.common.util.Utils
import com.imt.test.common.util.navigateSafely
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentChangePasswordBinding
import com.imt.test.ui.models.LoginInfo

class ChangePasswordFragment :
    BaseFragment<ChangePasswordViewModel, FragmentChangePasswordBinding>() {
    override val mViewModel: ChangePasswordViewModel by hiltNavGraphViewModels(R.id.changePasswordFragment)
    private var currentPassword: String? = null
//    private var isShow = false

    override fun createViewBinding(inflater: LayoutInflater): FragmentChangePasswordBinding {
        return FragmentChangePasswordBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        mViewBinding.edtCurrentPassword.transformationMethod = AsteriskPasswordTransformationMethod()
//        mViewBinding.edtNewPassword.transformationMethod = AsteriskPasswordTransformationMethod()
//        mViewBinding.edtNewPassword.addTextChangedListener(object : TextWatcher {
//            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
//                mViewBinding.edtNewPassword.textSize = 12f
//            }
//
//            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
//                mViewBinding.edtNewPassword.textSize = 14f
//            }
//
//            override fun afterTextChanged(s: Editable?) {
//                mViewBinding.edtNewPassword.textSize = 14f
//            }
//        })
//        mViewBinding.edtConfirmNewPassword.transformationMethod = AsteriskPasswordTransformationMethod()

//        mViewBinding.edtNewPassword.removeStyling()
//        mViewBinding.edtConfirmNewPassword.removeStyling()
        mViewBinding.ivPasswordVisibility.setOnClickListener {
            if (mViewBinding.edtNewPassword.transformationMethod is PasswordTransformationMethod) {
                mViewBinding.ivPasswordVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_invisible, null)
                )
                mViewBinding.edtNewPassword.transformationMethod = SingleLineTransformationMethod()
            } else {
                mViewBinding.edtNewPassword.transformationMethod = PasswordTransformationMethod()
                mViewBinding.ivPasswordVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_visible, null)
                )
            }
            mViewBinding.edtNewPassword.setSelection(mViewBinding.edtNewPassword.text?.length ?: 0)
        }

        mViewBinding.ivPasswordConfirmVisibility.setOnClickListener {
            if (mViewBinding.edtConfirmNewPassword.transformationMethod is PasswordTransformationMethod) {
                mViewBinding.ivPasswordConfirmVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_invisible, null)
                )
                mViewBinding.edtConfirmNewPassword.transformationMethod = SingleLineTransformationMethod()
            } else {
                mViewBinding.edtConfirmNewPassword.transformationMethod = PasswordTransformationMethod()
                mViewBinding.ivPasswordConfirmVisibility.setImageDrawable(
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_password_visible, null)
                )
            }
            mViewBinding.edtConfirmNewPassword.setSelection(mViewBinding.edtConfirmNewPassword.text?.length ?: 0)
        }

        mViewBinding.root.setOnClickListener {
            val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }

        mViewBinding.btnChange.setOnClickListener {
            if (!Utils.isValidPassword(mViewBinding.edtNewPassword.text.toString())) Toast.makeText(
                mContext,
                getString(R.string.incorrect_password_format),
                Toast.LENGTH_SHORT
            ).show()
            else if (mViewBinding.edtConfirmNewPassword.text.toString() != mViewBinding.edtNewPassword.text.toString()) {
                Toast.makeText(
                    mContext,
                    getString(R.string.passwords_not_match),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val userId = Utils.getUserId(mContext)
                implementChangePassword(userId)
            }
        }
        mViewBinding.tvForgotPassword.setOnClickListener {
            findNavController().navigateSafely(
                ChangePasswordFragmentDirections.actionChangePasswordFragmentToSendOtpFragment(
                    actionType = ActionType.CHANGE_FORGOTTEN_PASSWORD
                )
            )
        }
        currentPassword = try {
            Gson().fromJson(EncryptedSharedPrefUtil.getInfo(requireContext()), LoginInfo::class.java).password
        } catch (ex: Exception) {
            null
        }
        currentPassword?.let {
            mViewBinding.edtCurrentPassword.setText(currentPassword)
        }

        mViewBinding.edtCurrentPassword.doOnTextChanged { _, _, _, _ -> setButtonState() }
        mViewBinding.edtNewPassword.doOnTextChanged { _, _, _, _ -> setButtonState() }
        mViewBinding.edtConfirmNewPassword.doOnTextChanged { _, _, _, _ ->
//            if (!isShow) {
//                isShow = true
//                viewLifecycleOwner.lifecycleScope.launch {
//                    delay(3000L)
//                    isShow = false
//                }
//                if (!Utils.isValidPassword(mViewBinding.edtNewPassword.text.toString())) {
//                    Toast.makeText(mContext, getString(R.string.incorrect_password_format), Toast.LENGTH_SHORT).show()
//                }
//            }
            setButtonState()
        }
    }

    private fun setButtonState() {
        currentPassword = try {
            Gson().fromJson(EncryptedSharedPrefUtil.getInfo(requireContext()), LoginInfo::class.java).password
        } catch (ex: Exception) {
            null
        }
        if (
//            mViewBinding.edtConfirmNewPassword.text.toString() == mViewBinding.edtNewPassword.text.toString()
//            && Utils.isValidPassword(mViewBinding.edtCurrentPassword.text.toString())
//            && Utils.isValidPassword(mViewBinding.edtNewPassword.text.toString())
//            && Utils.isValidPassword(mViewBinding.edtConfirmNewPassword.text.toString())
////            && mViewBinding.edtCurrentPassword.text.toString() != mViewBinding.edtNewPassword.text.toString()
//            && mViewBinding.edtCurrentPassword.text.toString() == currentPassword
            mViewBinding.edtConfirmNewPassword.text.toString().isNotEmpty()
            && mViewBinding.edtNewPassword.text.toString().isNotEmpty()
        ) {
            mViewBinding.btnChange.isEnabled = true
            mViewBinding.btnChange.backgroundTintList =
                ColorStateList.valueOf(
                    ResourcesCompat.getColor(
                        resources,
                        R.color.button_enable,
                        null
                    )
                )
        } else {
            mViewBinding.btnChange.isEnabled = false
            mViewBinding.btnChange.backgroundTintList =
                ColorStateList.valueOf(
                    ResourcesCompat.getColor(
                        resources,
                        R.color.button_disable,
                        null
                    )
                )
        }
    }

    private fun implementChangePassword(userId: String) {
        val currentPwd = mViewBinding.edtCurrentPassword.text.toString()
        val newPwd = mViewBinding.edtNewPassword.text.toString()
//        val confirmPwd = mViewBinding.edtConfirmNewPassword.text.toString()
//        if (newPwd != confirmPwd) {
//            showInvalidDialog(getString(R.string.new_password_incorrect))
//        } else if (currentPwd == newPwd) {
//            showInvalidDialog(getString(R.string.new_password_correct_current_pwd))
//        } else {
        mViewModel.changePwd(userId, currentPwd, newPwd).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> mViewBinding.progressIndicatorChangePassword.isVisible = true
                Status.SUCCESS -> {
                    mViewBinding.progressIndicatorChangePassword.isVisible = false
                    it.data?.let { baseResponseUiModel ->
                        when (baseResponseUiModel.success) {
                            true -> {
                                Toast.makeText(
                                    requireContext(),
                                    it.data.message,
                                    Toast.LENGTH_SHORT
                                ).show()
                                Utils.changeSavedInfo(
                                    context = requireContext(),
                                    isEmail = false,
                                    newPwd
                                )
                                findNavController().popBackStack(R.id.profileFragment, false)
                            }

                            false -> baseResponseUiModel.message?.let {
                                Toast.makeText(
                                    requireContext(),
                                    baseResponseUiModel.message,
                                    Toast.LENGTH_SHORT
                                )
                                    .show()
                            }
                        }
                    }
                }

                Status.ERROR -> {
                    mViewBinding.progressIndicatorChangePassword.isVisible = false
                    Toast.makeText(mContext, "ERROR: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
//        }
    }

    private fun showInvalidDialog(str: String) {
        val builder = AlertDialog.Builder(mContext)
        builder.setMessage(str)
            .setPositiveButton(
                R.string.done
            ) { dialog, _ ->
                dialog.cancel()
            }
        // Create the AlertDialog object and return it
        builder.create()
        builder.show()
    }
}