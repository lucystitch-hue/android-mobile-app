package com.imt.test.ui.profile.biometric_setting

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.CompoundButton
import androidx.biometric.BiometricManager
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.lifecycleScope
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.ui.BiometricPromptUtils
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.Utils
import com.imt.test.databinding.FragmentBiometricSettingBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class BiometricSettingFragment : BaseFragment<BiometricSettingsViewModel, FragmentBiometricSettingBinding>() {
    override val mViewModel: BiometricSettingsViewModel by hiltNavGraphViewModels(R.id.biometricSettingFragment)
    override fun createViewBinding(inflater: LayoutInflater): FragmentBiometricSettingBinding {
        return FragmentBiometricSettingBinding.inflate(inflater)
    }

    private var canChangeCheck = true

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setUpSwitch()

        SharedPrefUtils.getBooleanData(mContext, SharedPrefUtils.BIOMETRIC_ACTIVATED).apply {
            if (!this) {
                SharedPrefUtils.saveData(
                    mContext,
                    SharedPrefUtils.ENHANCED_SECURITY + Utils.getUserId(mContext),
                    false
                )
                mViewBinding.tvEnhancedSecTitle.setTextColor(resources.getColor(R.color.text_disable_color, null))
            }
        }
        mViewBinding.switchBiometric.setOnCheckedChangeListener { compoundButton, isChecked ->
            if (canChangeCheck) {
                if (BiometricManager.from(requireContext())
                        .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
                    != BiometricManager.BIOMETRIC_SUCCESS
                ) {
                    BiometricSettingDialogFragment().show(childFragmentManager, null)
                    lifecycleScope.launch {
                        canChangeCheck = false
                        val job = async {
                            delay(750L)
                            compoundButton.toggle()
                        }
                        job.await()
                        canChangeCheck = true
                    }
                } else {
                    if (isChecked) {
                        showBiometricPrompt()

                    } else {
                        BiometricDeactivateDialogFragment {
                            canChangeCheck = false
                            compoundButton.toggle()
                            canChangeCheck = true
                        }.show(childFragmentManager, null)
                    }
                }
            }
            //Enhanced security switchable state is base on biometric switch state
            mViewBinding.switchEnhancedSecurity.isEnabled =
                isEnhancedSecuritySwitchable(compoundButton)
        }

        mViewBinding.switchEnhancedSecurity.setOnCheckedChangeListener { _, isChecked ->
            SharedPrefUtils.saveData(
                requireContext(),
                SharedPrefUtils.ENHANCED_SECURITY + Utils.getUserId(requireContext()),
                isChecked
            )
        }
    }

    private fun showBiometricPrompt() {
        val biometricPrompt =
            BiometricPromptUtils.createBiometricPrompt(requireActivity(), ::proceed, ::cancel)
        val promptInfo = BiometricPromptUtils.createPromptInfo(requireActivity())
        biometricPrompt.authenticate(promptInfo)
    }

    private fun proceed() {
        SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.BIOMETRIC_ACTIVATED, true)
        mViewBinding.tvEnhancedSecTitle.setTextColor(resources.getColor(R.color.text_primary_color, null))
    }

    private fun cancel() {
        lifecycleScope.launch {
            canChangeCheck = false
            val job = async {
//                delay(750L)
                mViewBinding.switchBiometric.isChecked = false
            }
            job.await()
            canChangeCheck = true
        }
    }

    override fun onResume() {
        super.onResume()
        if (BiometricManager.from(requireContext())
                .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
            != BiometricManager.BIOMETRIC_SUCCESS
        ) {
            canChangeCheck = false
            mViewBinding.switchBiometric.isChecked = false
            mViewBinding.switchEnhancedSecurity.isChecked = false
            mViewBinding.tvEnhancedSecTitle.setTextColor(resources.getColor(R.color.text_disable_color, null))
            canChangeCheck = true
        }

    }

    private fun setUpSwitch() {
        canChangeCheck = false
        mViewBinding.switchBiometric.isChecked = BiometricPromptUtils.isBiometricAuthenticationEnabled(requireContext())

        mViewBinding.switchEnhancedSecurity.isEnabled =
            isEnhancedSecuritySwitchable(mViewBinding.switchBiometric)
        mViewBinding.switchEnhancedSecurity.isChecked = BiometricPromptUtils.isEnhancedSecurityEnabled(requireContext())
                && BiometricPromptUtils.isBiometricAuthenticationEnabled(requireContext())
        canChangeCheck = true
    }

    private fun isEnhancedSecuritySwitchable(compoundButton: CompoundButton): Boolean {
        return compoundButton.isChecked
    }
}