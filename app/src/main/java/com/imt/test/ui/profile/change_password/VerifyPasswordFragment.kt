package com.imt.test.ui.profile.change_password

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.databinding.FragmentVerifyEmailBinding

class VerifyPasswordFragment : BaseFragment<VerifyPasswordViewModel, FragmentVerifyEmailBinding>() {
    override val mViewModel: VerifyPasswordViewModel by hiltNavGraphViewModels(R.id.verifyPasswordFragment)

    override fun createViewBinding(inflater: LayoutInflater): FragmentVerifyEmailBinding {
        return FragmentVerifyEmailBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewBinding.btnChange.setOnClickListener {
            findNavController().navigate(R.id.backProfile)
            findNavController().popBackStack(R.id.profileFragment, false)
        }
    }
}