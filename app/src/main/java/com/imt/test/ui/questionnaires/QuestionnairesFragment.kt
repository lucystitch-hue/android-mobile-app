package com.imt.test.ui.questionnaires

import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.core.content.res.ResourcesCompat
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentQuestionnairesBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class QuestionnairesFragment : BaseFragment<QuestionnairesViewModel, FragmentQuestionnairesBinding>() {
    override val mViewModel: QuestionnairesViewModel by hiltNavGraphViewModels(R.id.questionnairesFragment)
    override fun createViewBinding(inflater: LayoutInflater): FragmentQuestionnairesBinding {
        return FragmentQuestionnairesBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mViewModel.getAysy01().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.progressIndicatorQuestionnaires.visibility = View.VISIBLE
                }

                Status.ERROR -> {
                    mViewBinding.progressIndicatorQuestionnaires.visibility = View.GONE
                    Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                }

                Status.SUCCESS -> {
                    mViewBinding.progressIndicatorQuestionnaires.visibility = View.GONE
                    it.data?.let { response ->
                        val sys01 = try {
                            response.aysy01?.first { elem -> elem?.sys01keycode == "0008" }
                        } catch (_: Exception) {
                            null
                        }
                        sys01?.let { model ->
                            if (model.sys01value == "1") {
                                mViewBinding.btSurvey.apply {
                                    setOnClickListener {
                                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.SURVEY)))
                                    }
                                    isEnabled = true
                                    backgroundTintList =
                                        ColorStateList.valueOf(
                                            ResourcesCompat.getColor(
                                                resources,
                                                R.color.button_enable,
                                                null
                                            )
                                        )
                                }
                            } else {
                                mViewBinding.tvDisableQuestionnaires.visibility = View.VISIBLE
                            }
                        }
                    }
                }
            }
        }


    }
}