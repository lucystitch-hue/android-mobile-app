package com.imt.test.ui.profile.security_settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.lifecycleScope
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.Utils
import com.imt.test.common.util.blockUi
import com.imt.test.common.util.setAllEnabled
import com.imt.test.databinding.FragmentSecuritySettingsBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SecuritySettingsFragment : BaseFragment<SecuritySettingsViewModel, FragmentSecuritySettingsBinding>() {
    override val mViewModel: SecuritySettingsViewModel by hiltNavGraphViewModels(R.id.securitySettingsFragment)
    override fun createViewBinding(inflater: LayoutInflater): FragmentSecuritySettingsBinding {
        return FragmentSecuritySettingsBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val initialState = SharedPrefUtils.getBooleanData(
            requireContext(), SharedPrefUtils.ENHANCED_SECURITY + Utils.getUserId(requireContext())
        )

        mViewBinding.switchSecurity.isChecked = initialState

        mViewBinding.switchSecurity.setOnCheckedChangeListener { _, isChecked ->
            SharedPrefUtils.saveData(
                requireContext(),
                SharedPrefUtils.ENHANCED_SECURITY + Utils.getUserId(requireContext()),
                isChecked
            )
            mViewBinding.progressIndicatorSecurity.show()
            isLoading = true
            mViewBinding.root.setAllEnabled(false)
            requireActivity().blockUi(true)
            viewLifecycleOwner.lifecycleScope.launch {
                delay(8000L)
                mViewBinding.progressIndicatorSecurity.hide()
                isLoading = false
                requireActivity().blockUi(false)
                mViewBinding.root.setAllEnabled(true)
            }
        }
    }

    override fun onDestroyView() {
        requireActivity().blockUi(false)
        super.onDestroyView()
    }
}