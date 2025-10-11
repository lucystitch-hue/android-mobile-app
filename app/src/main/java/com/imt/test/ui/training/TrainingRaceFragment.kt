package com.imt.test.ui.training

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.navigateSafely
import com.imt.test.databinding.FragmentTrainingRaceBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TrainingRaceFragment : BaseFragment<TrainingRaceViewModel, FragmentTrainingRaceBinding>() {
    override val mViewModel: TrainingRaceViewModel by hiltNavGraphViewModels(R.id.trainingOrRaceFragment)
    override fun createViewBinding(inflater: LayoutInflater): FragmentTrainingRaceBinding {
        return FragmentTrainingRaceBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpBanners()
        setActionLinks()
    }

    private fun setActionLinks() {
        mViewBinding.ivTrainingRace1.setOnClickListener {
            loadWebView(Constants.TRAINING_RACE_1)
        }
        mViewBinding.ivTrainingRace2.setOnClickListener {
            loadWebView(Constants.TRAINING_RACE_2)
        }
        mViewBinding.ivTrainingRace3.setOnClickListener {
            loadWebView(Constants.TRAINING_RACE_3)
        }
        mViewBinding.ivTrainingRace4.setOnClickListener {
            loadWebView(Constants.TRAINING_RACE_4)
        }
        mViewBinding.ivTrainingRace5.setOnClickListener {
            loadWebView(Constants.TRAINING_RACE_5)
        }
    }

    private fun loadWebView(url: String) {
        findNavController().navigateSafely(
            TrainingRaceFragmentDirections.actionTrainingOrRaceFragmentToWebViewFragment(
                url
            )
        )
    }

    private fun setUpBanners() {
        Glide.with(this).load(R.drawable.img_training_race).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivTrainingRace)
        Glide.with(this).load(R.drawable.img_race_1).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivTrainingRace1)
        Glide.with(this).load(R.drawable.img_race_2).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivTrainingRace2)
        Glide.with(this).load(R.drawable.img_race_3).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivTrainingRace3)
        Glide.with(this).load(R.drawable.img_race_4).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivTrainingRace4)
        Glide.with(this).load(R.drawable.img_race_5).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivTrainingRace5)
    }
}