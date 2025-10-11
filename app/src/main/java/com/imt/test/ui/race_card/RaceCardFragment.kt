package com.imt.test.ui.race_card

import android.view.LayoutInflater
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.databinding.FragmentRaceCardBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RaceCardFragment : BaseFragment<RaceCardViewModel, FragmentRaceCardBinding>() {
    override val mViewModel: RaceCardViewModel by hiltNavGraphViewModels(R.id.trainingOrRaceFragment)
    override fun createViewBinding(inflater: LayoutInflater): FragmentRaceCardBinding {
        return FragmentRaceCardBinding.inflate(inflater)
    }
}