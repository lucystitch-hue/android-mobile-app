package com.imt.test.ui.profile.priority_settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.imt.test.R
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.Utils
import com.imt.test.databinding.FragmentPrioritySettingsBinding
import com.imt.test.ui.home.HomeViewModel

class PrioritySettingsFragment : Fragment() {
    private lateinit var mViewBinding: FragmentPrioritySettingsBinding
    private val homeViewModel by activityViewModels<HomeViewModel>()
    private var initialPriority = -1
    private var latestPriority = -1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mViewBinding = FragmentPrioritySettingsBinding.inflate(layoutInflater)
        return mViewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initialPriority = SharedPrefUtils.getIntData(
            requireContext(), SharedPrefUtils.PRIORITY_SETTINGS + Utils.getUserId(requireContext())
        )
        initialPriority.apply {
            latestPriority = initialPriority
            when (this) {
                0 -> mViewBinding.radioEastCourse.isChecked = true
                1 -> mViewBinding.radioWestCourse.isChecked = true
                2 -> mViewBinding.radioGame3.isChecked = true
            }
        }
        mViewBinding.radioGroupPriority.setOnCheckedChangeListener { group, checkedId ->
            group.indexOfChild(view.findViewById(checkedId)).apply {
                latestPriority = this
            }
        }

        mViewBinding.btnChange.setOnClickListener {
            if (latestPriority != -1) {
                SharedPrefUtils.saveData(
                    requireContext(),
                    SharedPrefUtils.PRIORITY_SETTINGS + Utils.getUserId(requireContext()),
                    latestPriority
                )
                homeViewModel.shouldCheckPriority = true
            }
            findNavController().popBackStack(R.id.profileFragment, false)
        }
    }
}