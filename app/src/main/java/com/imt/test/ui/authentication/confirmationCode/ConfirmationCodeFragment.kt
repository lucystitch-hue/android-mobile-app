package com.imt.test.ui.authentication.confirmationCode

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.ActionType
import com.imt.test.common.util.Utils
import com.imt.test.common.util.navigateSafely
import com.imt.test.common.util.removeStyling
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentConfirmationCodeBinding
import com.imt.test.ui.MainActivity
import com.imt.test.ui.authentication.AuthActivity
import com.imt.test.ui.models.SignUpDataUiModel
import com.imt.test.ui.profile.information_member.RegisterViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ConfirmationCodeFragment : BaseFragment<ConfirmationCodeViewModel, FragmentConfirmationCodeBinding>() {
    override val mViewModel: ConfirmationCodeViewModel by hiltNavGraphViewModels(R.id.confirmationCodeFragment)
    private val args: ConfirmationCodeFragmentArgs by navArgs()
    private lateinit var signUpDataUiModel: SignUpDataUiModel

    override fun createViewBinding(inflater: LayoutInflater): FragmentConfirmationCodeBinding {
        return FragmentConfirmationCodeBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (requireActivity() is MainActivity) mViewBinding.viewSpacer.visibility = View.GONE
        mViewBinding.btContactus.setOnClickListener {
            Utils.goToInquiryExternal(mContext, 2)
        }
        mViewBinding.etCodeSent.removeStyling()

        when (args.actionType) {
            ActionType.RESET_PASSWORD -> {
                mViewBinding.tvEmailEntered.text = args.changePasswordParams?.email ?: ""
                mViewBinding.tvConfirmationCodeTitle.visibility = View.GONE
                args.changePasswordParams?.let { it1 ->
                    signUpDataUiModel = SignUpDataUiModel(
                        userId = it1.userId,
                        factorId = it1.requestId,
                        requestState = it1.requestState,
                        email = it1.email
                    )
                }
                (requireActivity() as AuthActivity).mViewBinding.toolbarAuth.apply {
                    title = getString(R.string.forgot_password)
                    navigationIcon = ResourcesCompat.getDrawable(resources, R.drawable.ic_back, null)
                }
                mViewBinding.btVerifyCode.setOnClickListener {
                    requireActivity().currentFocus?.let {
                        val inputManager =
                            requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                        inputManager.hideSoftInputFromWindow(view.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
                    }
                    verifyOtp(args.actionType, args.changePasswordParams?.email)
                }
                mViewBinding.btResendCodeEmail.setOnClickListener {
                    mViewBinding.btResendCodeEmail.isEnabled = false
                    args.changePasswordParams?.let { it1 ->
//                        sendOtp(aesManager.encrypt(it1.email))
                        resendOtpBirthday(it1.email, args.birthday ?: "")
                    }
                }
            }

            ActionType.SIGNUP -> {
                mViewBinding.tvConfirmationCodeTitle.visibility = View.GONE
                mViewBinding.tvEmailEntered.text = args.signUpData?.email ?: ""
                var tempSignUpData = args.signUpData!!
                mViewBinding.btResendCodeEmail.setOnClickListener {
                    mViewModel.checkEmail(tempSignUpData.email).observe(viewLifecycleOwner) {
                        when (it.status) {
                            Status.LOADING -> {
                                mViewBinding.progressIndicatorConfirmCode.isVisible = true
                                mViewBinding.tvOtpResent.visibility = View.INVISIBLE
                                requireActivity().window.setFlags(
                                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                                )
                            }

                            Status.SUCCESS -> {
                                mViewBinding.progressIndicatorConfirmCode.isVisible = false
                                requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                it.data?.let { model ->
                                    when (model.success) {
                                        false -> model.message?.let {
                                            Toast.makeText(requireContext(), model.message, Toast.LENGTH_SHORT).show()
                                        }

                                        true -> {
//                                            Toast.makeText(requireContext(), model.message, Toast.LENGTH_SHORT).show()
                                            mViewBinding.tvOtpResent.visibility = View.VISIBLE
                                            model.data?.let {
                                                tempSignUpData = tempSignUpData.copy(
                                                    requestState = model.data.requestState,
                                                    requestId = model.data.requestId,
                                                    factorId = model.data.factorId,
                                                    userId = model.data.userId
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Status.ERROR -> {
                                mViewBinding.progressIndicatorConfirmCode.isVisible = false
                                requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }

                mViewBinding.btVerifyCode.setOnClickListener {
                    requireActivity().currentFocus?.let {
                        val inputManager =
                            requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                        inputManager.hideSoftInputFromWindow(view.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
                    }
//                    findNavController().navigate(R.id.action_confirmationCodeFragment_to_informationMemberFragment)
//                    mViewModel.verifyMfaCode(mViewBinding.etCodeSent.text.toString(), args.signUpData!!)
                    mViewModel.checkOtpNewUser(mViewBinding.etCodeSent.text.toString(), tempSignUpData)
                        .observe(viewLifecycleOwner) {
                            when (it.status) {
                                Status.LOADING -> {
                                    mViewBinding.progressIndicatorConfirmCode.isVisible = true
                                    requireActivity().window.setFlags(
                                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                                    )
                                }

                                Status.SUCCESS -> {
                                    mViewBinding.progressIndicatorConfirmCode.isVisible = false
                                    mViewBinding.tvOtpResent.visibility = View.INVISIBLE
                                    requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                    it.data?.let { model ->
                                        when (model.success) {
                                            false -> model.message?.let {
                                                Toast.makeText(requireContext(), model.message, Toast.LENGTH_SHORT)
                                                    .show()
                                            }

                                            true -> {
                                                val bundle = Bundle()
                                                bundle.putString(getString(R.string.email_key), tempSignUpData.email)
                                                bundle.putString(getString(R.string.userId_key), model.data?.userId)
                                                val registerViewModel by activityViewModels<RegisterViewModel>()
                                                registerViewModel.resetData()
                                                findNavController().navigateSafely(
                                                    ConfirmationCodeFragmentDirections.actionConfirmationCodeFragmentToInformationMemberFragment(),
                                                    bundle = bundle
                                                )
                                            }
                                        }
                                    }
                                }

                                Status.ERROR -> {
                                    Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT)
                                        .show()
                                    mViewBinding.progressIndicatorConfirmCode.isVisible = false
                                    requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                }
                            }
                        }
                }
            }

            ActionType.CHANGE_FORGOTTEN_PASSWORD -> {
                mViewBinding.tvConfirmationCodeTitle.text = getString(R.string.forgot_password_normal)
                mViewBinding.tvCheckEmail.text = getString(R.string.guide_get_verify_code_when_have_email)
                signUpDataUiModel = args.signUpData!!
//                val signinEmail = SharedPrefUtils.getStringData(mContext, SharedPrefUtils.LOGGED_EMAIL).toString()
//                mViewModel.sendOtp(signinEmail).observe(viewLifecycleOwner) {
//                    when (it.status) {
//                        Status.LOADING -> {}
//                        Status.SUCCESS -> {
//                            it.data?.let { baseResponseUiModel ->
//                                when (baseResponseUiModel.success) {
//                                    true -> {
//                                        baseResponseUiModel.data?.let { data ->
//                                            signUpDataUiModel = SignUpDataUiModel(
//                                                userId = data.userId.toString(),
//                                                factorId = data.requestId.toString(),
//                                                requestState = data.requestState.toString(),
//                                                email = ""
//                                            )
//                                        }
//                                    }
//
//                                    false -> baseResponseUiModel.message?.let {
//                                        Toast.makeText(
//                                            requireContext(),
//                                            baseResponseUiModel.message,
//                                            Toast.LENGTH_SHORT
//                                        ).show()
//                                    }
//                                }
//                                mViewBinding.btResendCodeEmail.isEnabled = true
//                            }
//                        }
//
//                        Status.ERROR -> {
//                            mViewBinding.btResendCodeEmail.isEnabled = true
//                            Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
//                        }
//                    }
//                }
                mViewBinding.btVerifyCode.setOnClickListener {
                    verifyOtp(args.actionType, null)
                }
//                mViewBinding.btResendCodeEmail.setOnClickListener {
//                    sendOtp(signinEmail)
//                }
                mViewBinding.btResendCodeEmail.setOnClickListener {
                    mViewModel.sendOtp(signUpDataUiModel.email).observe(viewLifecycleOwner) {
                        when (it.status) {
                            Status.LOADING -> {
                                mViewBinding.progressIndicatorConfirmCode.isVisible = true
                                mViewBinding.tvOtpResent.visibility = View.INVISIBLE
                                requireActivity().window.setFlags(
                                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                                )
                            }

                            Status.SUCCESS -> {
                                mViewBinding.progressIndicatorConfirmCode.isVisible = false
                                requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                it.data?.let { model ->
                                    when (model.success) {
                                        false -> model.message?.let {
                                            Toast.makeText(requireContext(), model.message, Toast.LENGTH_SHORT).show()
                                        }

                                        true -> {
//                                            Toast.makeText(requireContext(), model.message, Toast.LENGTH_SHORT).show()
                                            mViewBinding.tvOtpResent.visibility = View.VISIBLE
                                            model.data?.let { data ->
                                                signUpDataUiModel = SignUpDataUiModel(
                                                    userId = data.userId,
                                                    factorId = data.requestId.toString(),
                                                    requestState = data.requestState,
                                                    email = data.email
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Status.ERROR -> {
                                mViewBinding.progressIndicatorConfirmCode.isVisible = false
                                requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }

            ActionType.CHANGE_CURRENT_PASSWORD -> {
//                mViewBinding.btContactus.setOnClickListener {
//                    Utils.goToInquiryExternal(
//                        mContext, 2, URLEncoder.encode(
//                            Utils.getUserInfoLoggedIn(mContext)?.email ?: "",
//                            "UTF-8"
//                        )
//                    )
//                }
                mViewBinding.tvEmailEntered.text = args.changePasswordParams?.email ?: ""
                args.changePasswordParams?.let { it1 ->
                    signUpDataUiModel = SignUpDataUiModel(
                        userId = it1.userId,
                        factorId = it1.requestId,
                        requestState = it1.requestState,
                        email = it1.email
                    )
                }
                mViewBinding.btVerifyCode.text = getString(R.string.send_code)
                mViewBinding.btVerifyCode.setOnClickListener {
                    mViewModel.verifyMfaCode(mViewBinding.etCodeSent.text.toString(), signUpDataUiModel)
                        .observe(viewLifecycleOwner) {
                            when (it.status) {
                                Status.LOADING -> {
//                                    mViewBinding.tvOtpResent.visibility = View.GONE
                                    mViewBinding.progressIndicatorConfirmCode.visibility = View.VISIBLE
                                }

                                Status.SUCCESS -> {
                                    mViewBinding.progressIndicatorConfirmCode.visibility = View.GONE
                                    mViewBinding.tvOtpResent.visibility = View.INVISIBLE
                                    it.data?.let { baseResponseUiModel ->
                                        when (baseResponseUiModel.success) {
                                            true -> {
                                                findNavController().navigate(R.id.action_confirmationCodeFragment_to_changePasswordFragment)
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
                                    mViewBinding.progressIndicatorConfirmCode.visibility = View.GONE
                                    Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                }
                mViewBinding.btResendCodeEmail.setOnClickListener {
                    resendOtp()
                }
            }
        }
    }

    private fun sendOtp(email: String) {
        mViewModel.sendOtp(email).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.tvOtpResent.visibility = View.INVISIBLE
                }

                Status.SUCCESS -> {
                    it.data?.let { baseResponseUiModel ->
                        when (baseResponseUiModel.success) {
                            true -> {
//                                Toast.makeText(requireContext(), it.data.message, Toast.LENGTH_SHORT).show()
                                mViewBinding.tvOtpResent.visibility = View.VISIBLE
                                baseResponseUiModel.data?.let { data ->
                                    signUpDataUiModel = SignUpDataUiModel(
                                        userId = data.userId.toString(),
                                        factorId = data.requestId.toString(),
                                        requestState = data.requestState.toString(),
                                        email = ""
                                    )
                                }
                            }

                            false -> baseResponseUiModel.message?.let {
                                Toast.makeText(requireContext(), baseResponseUiModel.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                        mViewBinding.btResendCodeEmail.isEnabled = true
                    }
                }

                Status.ERROR -> {
                    mViewBinding.btResendCodeEmail.isEnabled = true
                    Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun verifyOtp(actionType: ActionType, email: String?) {
        val otpCode = mViewBinding.etCodeSent.text.toString()
        mViewModel.verifyMfaCode(otpCode, signUpDataUiModel).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> mViewBinding.progressIndicatorConfirmCode.isVisible = true
                Status.SUCCESS -> {
                    mViewBinding.progressIndicatorConfirmCode.isVisible = false
                    mViewBinding.tvOtpResent.visibility = View.INVISIBLE
                    it.data?.let { baseResponseUiModel ->
                        when (baseResponseUiModel.success) {
                            true -> {
//                                Toast.makeText(requireContext(), it.data.message,
//                                    Toast.LENGTH_SHORT).show()
                                val userId = baseResponseUiModel.data?.userId.toString()
                                findNavController()
                                    .navigateSafely(
                                        ConfirmationCodeFragmentDirections
                                            .actionConfirmationCodeFragmentToNewPasswordFragment(
                                                userId = userId,
                                                actionType = actionType, email = email
                                            )
                                    )
                            }

                            false -> baseResponseUiModel.message?.let {
                                Toast.makeText(requireContext(), baseResponseUiModel.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }

                Status.ERROR -> {
                    mViewBinding.progressIndicatorConfirmCode.isVisible = false
                    it.message?.let { msg ->
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun resendOtp() {
        val email = Utils.getUserEmail(mContext)
        mViewModel.sendOtp(email).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.progressIndicatorConfirmCode.visibility = View.VISIBLE
                    mViewBinding.tvOtpResent.visibility = View.INVISIBLE
                }

                Status.SUCCESS -> {
                    mViewBinding.progressIndicatorConfirmCode.visibility = View.INVISIBLE
                    it.data?.let { baseResponseUiModel ->
                        when (baseResponseUiModel.success) {
                            true -> {
                                mViewBinding.tvOtpResent.visibility = View.VISIBLE
                                baseResponseUiModel.data?.let { data ->
                                    signUpDataUiModel = SignUpDataUiModel(
                                        userId = data.userId,
                                        factorId = data.requestId,
                                        requestState = data.requestState,
                                        requestId = data.requestId,
                                        email = email
                                    )
                                }
                            }

                            false -> baseResponseUiModel.message?.let {
                                Toast.makeText(requireContext(), baseResponseUiModel.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                        mViewBinding.btResendCodeEmail.isEnabled = true
                    }
                }

                Status.ERROR -> {
                    mViewBinding.progressIndicatorConfirmCode.visibility = View.INVISIBLE
                    mViewBinding.btResendCodeEmail.isEnabled = true
                    Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun resendOtpBirthday(email: String, birthday: String) {
        mViewModel.sendOtpBirthday(email, birthday).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.progressIndicatorConfirmCode.visibility = View.VISIBLE
                    mViewBinding.tvOtpResent.visibility = View.INVISIBLE
                }

                Status.SUCCESS -> {
                    mViewBinding.progressIndicatorConfirmCode.visibility = View.INVISIBLE
                    it.data?.let { baseResponseUiModel ->
                        when (baseResponseUiModel.success) {
                            true -> {
                                mViewBinding.tvOtpResent.visibility = View.VISIBLE
                                baseResponseUiModel.data?.let { data ->
                                    signUpDataUiModel = SignUpDataUiModel(
                                        userId = data.userId,
                                        factorId = data.requestId,
                                        requestState = data.requestState,
                                        requestId = data.requestId,
                                        email = email
                                    )
                                }
                            }

                            false -> baseResponseUiModel.message?.let {
                                Toast.makeText(requireContext(), baseResponseUiModel.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                        mViewBinding.btResendCodeEmail.isEnabled = true
                    }
                }

                Status.ERROR -> {
                    mViewBinding.progressIndicatorConfirmCode.visibility = View.INVISIBLE
                    mViewBinding.btResendCodeEmail.isEnabled = true
                    Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        mViewBinding.progressIndicatorConfirmCode.isVisible = false
        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
        super.onDestroyView()
    }
}