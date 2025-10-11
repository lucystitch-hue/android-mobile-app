package com.imt.test.ui.profile.app_withdrawal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.core.view.isVisible
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.databinding.FragmentAppWithdrawalBinding
import com.imt.test.ui.models.InterestedModel
import com.imt.test.ui.profile.information_member.InteretedAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AppWithdrawalFragment :
    BaseFragment<AppWithdrawalViewModel, FragmentAppWithdrawalBinding>() {
    override val mViewModel: AppWithdrawalViewModel by hiltNavGraphViewModels(R.id.appWithdrawalFragment)

    private lateinit var adapterQ1: InteretedAdapter
    private lateinit var adapterQ2: InteretedAdapter

    // hard code
    private val q1 = listOf(
        InterestedModel("Stopped/reduced central horse racing", false),
        InterestedModel("Few functions or interesting content to use", false),
        InterestedModel("Insufficient quality of functions/content", false),
        InterestedModel("Difficult to understand how to use", false),
        InterestedModel("Poor operability", false),
        InterestedModel("Insufficient support system", false),
        InterestedModel("No/few user benefits", false),
        InterestedModel("Moved to other horse racing apps/services", false),
    )

    private val q2 = listOf(
        InterestedModel("Easy-to-use voting function", false),
        InterestedModel("Personal favorite horse registration/notification function", false),
        InterestedModel("Racehorse ability comparison", false),
        InterestedModel("Stable staff information", false),
        InterestedModel("Expert betting predictions", false),
        InterestedModel("Betting balance management", false),
        InterestedModel("Paddock videos", false),
        InterestedModel("Event/campaign information", false),
        InterestedModel("Betting prediction contest", false),
        InterestedModel("2-year-old horse information/POG contest", false),

        )

    override fun createViewBinding(inflater: LayoutInflater): FragmentAppWithdrawalBinding {
        return FragmentAppWithdrawalBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapterQ1 = InteretedAdapter(q1)
        adapterQ2 = InteretedAdapter(q2)
        mViewBinding.rcvQuestion1.adapter = adapterQ1
        mViewBinding.btnStop.setOnClickListener {
            findNavController().popBackStack()
        }
        mViewBinding.btnWithdrawal.setOnClickListener {
            AppWithdrawalDialog().show(childFragmentManager, null)
        }
    }

    // Maybe not needed
    override fun onDestroyView() {
        mViewBinding.progressIndicatorWithdrawal.isVisible = false
        super.onDestroyView()
    }
}