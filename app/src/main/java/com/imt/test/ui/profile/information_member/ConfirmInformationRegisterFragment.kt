package com.imt.test.ui.profile.information_member

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.biometric.BiometricManager
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.gson.Gson
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.*
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentConfirmRegistrationInformationBinding
import com.imt.test.ui.MainActivity
import com.imt.test.ui.models.LoginInfo
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

@AndroidEntryPoint
class ConfirmRegistrationInformationFragment :
    BaseFragment<RegisterViewModel, FragmentConfirmRegistrationInformationBinding>() {

    override val mViewModel: RegisterViewModel by activityViewModels<RegisterViewModel>()
    private val TAG = "ConfirmRegistrationInformationFragment"
    private var signUpSuccessful = false
    private var loginSuccessful: Boolean? = null

    override fun createViewBinding(inflater: LayoutInflater): FragmentConfirmRegistrationInformationBinding {
        return FragmentConfirmRegistrationInformationBinding.inflate(inflater)
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewBinding.tvEmail.text = mViewModel.getEmail()
        mViewBinding.tvDateOfBirth.text = mViewModel.getDoB()
        mViewBinding.tvGender.text = mViewModel.getGender()
        mViewBinding.tvPostalCode.text = mViewModel.getPostCode()
        mViewBinding.tvOccupation.text = mViewModel.getJob()
        mViewBinding.tvYearInterested.text = mViewModel.getRacingYear()


        mViewBinding.btnRegister.setOnClickListener { btn ->
            btn.isEnabled = false
            mViewBinding.btnModify.isEnabled = false
            requireActivity().blockUi(true)
            // Submit info
            mViewModel.signUp().observe(viewLifecycleOwner) {
                when (it.status) {
                    Status.LOADING -> {
                        mViewBinding.progressIndicatorConfirmInfo.isVisible = true
                        requireActivity().onBackPressedDispatcher.addCallback(
                            viewLifecycleOwner,
                            object : OnBackPressedCallback(true) {
                                override fun handleOnBackPressed() {
                                }
                            })
                    }

                    Status.SUCCESS -> {
                        it.data?.let { response ->
                            when (response.success) {
                                true -> {
                                    signUpSuccessful = true
                                    mViewModel.setUserId(response.data?.userId ?: "")
                                    mViewModel.login(
                                        userId = mViewModel.getEmail(),
                                        password = mViewModel.getPassword()
                                    ).observe(viewLifecycleOwner) { resource ->
                                        when (resource.status) {
                                            Status.LOADING -> {}
                                            Status.SUCCESS -> viewLifecycleOwner.lifecycleScope.launch {
                                                resource.data?.let { baseResponseUiModel ->
                                                    when (baseResponseUiModel.success) {
                                                        true -> {
                                                            val userId = Utils.getUserId(mContext)
                                                            if ((baseResponseUiModel.data?.userId
                                                                    ?: "") != userId
                                                            ) {
                                                                SharedPrefUtils.saveData(
                                                                    requireContext(),
                                                                    SharedPrefUtils.BIOMETRIC_ACTIVATED,
                                                                    false
                                                                )
                                                                SharedPrefUtils.saveData(
                                                                    requireContext(),
                                                                    SharedPrefUtils.SHOW_BIOMETRIC_FRAGMENT,
                                                                    true
                                                                )
                                                            }
                                                            val loginInfo = LoginInfo(
                                                                email = mViewModel.getEmail(),
                                                                password = mViewModel.getPassword()
                                                            )
                                                            EncryptedSharedPrefUtil.saveInfo(
                                                                requireContext(),
                                                                Gson().toJson(loginInfo)
                                                            )
                                                            SharedPrefUtils.saveData(
                                                                requireContext(),
                                                                SharedPrefUtils.IS_LOGGED_IN,
                                                                true
                                                            )
                                                            SharedPrefUtils.saveData(
                                                                requireContext(),
                                                                SharedPrefUtils.USER_INFO_LOGGED_IN,
                                                                Gson().toJson(baseResponseUiModel.data)
                                                            )
                                                            SharedPrefUtils.saveData(
                                                                requireContext(),
                                                                SharedPrefUtils.SKIP_TERMS_OF_USE,
                                                                true
                                                            )
                                                            SharedPrefUtils.saveData(
                                                                mContext,
                                                                SharedPrefUtils.LATEST_LOGIN + Utils.getUserId(mContext),
                                                                LocalDate.now(ZoneId.of(Constants.VN_TZ)).toString()
                                                            )
                                                            delay(Constants.DELAY_SYNC)
                                                            mViewBinding.progressIndicatorConfirmInfo.isVisible = false
                                                            loginSuccessful = true
                                                            firstLogin = false
                                                            if (BiometricManager.from(requireContext())
                                                                    .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
                                                            ) {
                                                                findNavController().navigateSafely(
                                                                    ConfirmRegistrationInformationFragmentDirections.actionConfirmRegistrationInformationFragmentToBiometricFragment(
                                                                        loginInfo = LoginInfo(
                                                                            email = mViewModel.getEmail(),
                                                                            password = mViewModel.getPassword()
                                                                        ),
                                                                        userId = baseResponseUiModel.data?.userId ?: ""
                                                                    )
                                                                )
                                                            } else {
                                                                startActivity(
                                                                    Intent(
                                                                        activity,
                                                                        MainActivity::class.java
                                                                    ).apply {
                                                                        this.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                                                    }
                                                                )
                                                                requireActivity().finish()
                                                                requireActivity().overridePendingTransition(0, 0)
                                                            }
                                                            btn.isEnabled = true
                                                            mViewBinding.btnModify.isEnabled = true
                                                            requireActivity().blockUi(false)
                                                        }

                                                        false -> {
                                                            baseResponseUiModel.message?.let {
                                                                Toast.makeText(
                                                                    requireContext(),
                                                                    baseResponseUiModel.message,
                                                                    Toast.LENGTH_SHORT
                                                                ).show()
                                                            }
                                                            requireActivity().onBackPressedDispatcher.addCallback(
                                                                viewLifecycleOwner,
                                                                object : OnBackPressedCallback(true) {
                                                                    override fun handleOnBackPressed() {
                                                                        findNavController().popBackStack()
                                                                    }
                                                                })
                                                            mViewBinding.progressIndicatorConfirmInfo.isVisible = false
                                                            btn.isEnabled = true
                                                            mViewBinding.btnModify.isEnabled = true
                                                            requireActivity().blockUi(false)
                                                            findNavController().popBackStack(R.id.loginFragment, false)
                                                        }
                                                    }
                                                }
                                            }

                                            Status.ERROR -> {
                                                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT)
                                                    .show()
                                                mViewBinding.progressIndicatorConfirmInfo.isVisible = false
                                                btn.isEnabled = true
                                                mViewBinding.btnModify.isEnabled = true
                                                requireActivity().blockUi(false)
                                                requireActivity().onBackPressedDispatcher.addCallback(
                                                    viewLifecycleOwner,
                                                    object : OnBackPressedCallback(true) {
                                                        override fun handleOnBackPressed() {
                                                            findNavController().popBackStack()
                                                        }
                                                    })
                                                findNavController().popBackStack(R.id.loginFragment, false)
                                            }
                                        }
                                    }
                                }

                                else -> {
                                    response.message?.let { msg ->
                                        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT)
                                            .show()
                                    }
                                    mViewBinding.progressIndicatorConfirmInfo.isVisible = false
                                    btn.isEnabled = true
                                    mViewBinding.btnModify.isEnabled = true
                                    requireActivity().blockUi(false)
                                }
                            }
                        } ?: {
                            btn.isEnabled = true
                            mViewBinding.btnModify.isEnabled = true
                            requireActivity().blockUi(false)
                        }
                    }

                    Status.ERROR -> {
                        Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                        mViewBinding.progressIndicatorConfirmInfo.isVisible = false
                        btn.isEnabled = true
                        mViewBinding.btnModify.isEnabled = true
                        requireActivity().blockUi(false)
                        requireActivity().onBackPressedDispatcher.addCallback(
                            viewLifecycleOwner,
                            object : OnBackPressedCallback(true) {
                                override fun handleOnBackPressed() {
                                    findNavController().popBackStack()
                                }
                            })
                    }
                }
            }

        }

        mViewBinding.btnModify.setOnClickListener {
            findNavController().popBackStack(R.id.informationMemberFragment, false)
        }
    }

    override fun onDestroyView() {
        requireActivity().blockUi(false)
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    findNavController().popBackStack()
                }
            })
        super.onDestroyView()
    }

    override fun onResume() {
        super.onResume()
        if (loginSuccessful == true) {
            if (BiometricManager.from(requireContext())
                    .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
            ) {
                findNavController().navigateSafely(
                    ConfirmRegistrationInformationFragmentDirections.actionConfirmRegistrationInformationFragmentToBiometricFragment(
                        loginInfo = LoginInfo(
                            email = mViewModel.getEmail(),
                            password = mViewModel.getPassword()
                        ),
                        userId = Utils.getUserId(mContext)
                    )
                )
            } else {
                startActivity(
                    Intent(
                        activity,
                        MainActivity::class.java
                    ).apply {
                        this.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    }
                )
                requireActivity().finish()
                requireActivity().overridePendingTransition(0, 0)
            }
        }
    }
}