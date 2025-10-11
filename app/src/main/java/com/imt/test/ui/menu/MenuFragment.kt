package com.imt.test.ui.menu

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.tabs.TabLayout
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.CheckSum
import com.imt.test.common.util.Utils
import com.imt.test.common.util.navigateSafely
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentMenuBinding
import com.imt.test.ui.home.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MenuFragment : BaseFragment<MenuViewModel, FragmentMenuBinding>() {
    override val mViewModel by hiltNavGraphViewModels<MenuViewModel>(R.id.menuFragment)
    private val homeViewModel by activityViewModels<HomeViewModel>()
    private var scrollable = true
    private var idx = -1
    override fun createViewBinding(inflater: LayoutInflater): FragmentMenuBinding {
        return FragmentMenuBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        fetchData()
        setUpButtons()

        mViewBinding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(p0: TabLayout.Tab) {
                if (scrollable) {
                    mViewModel.setScrollEnabled(false)
                    idx = p0.position
                    when (p0.position) {
                        0 -> mViewBinding.svMenu.smoothScrollTo(0, mViewBinding.tvRefundAmount.top)
                        1 -> mViewBinding.svMenu.smoothScrollTo(0, mViewBinding.tvRace.top)
                        2 -> mViewBinding.svMenu.smoothScrollTo(0, mViewBinding.tvHorse.top)
                        3 -> mViewBinding.svMenu.smoothScrollTo(0, mViewBinding.tvJockeyTrainer.top)
                        4 -> mViewBinding.svMenu.smoothScrollTo(0, mViewBinding.tvReading.top)
                        5 -> mViewBinding.svMenu.smoothScrollTo(0, mViewBinding.tvRules.top)
                        6 -> mViewBinding.svMenu.smoothScrollTo(0, mViewBinding.tvFacility.top)
                    }
                    viewLifecycleOwner.lifecycleScope.launch {
                        delay(250L)
                        mViewModel.setScrollEnabled(true)
                    }
                }
            }

            override fun onTabUnselected(p0: TabLayout.Tab) {}

            override fun onTabReselected(p0: TabLayout.Tab) {
                if (scrollable) {
                    mViewModel.setScrollEnabled(false)
                    idx = p0.position
                    when (p0.position) {
                        0 -> mViewBinding.svMenu.smoothScrollTo(0, mViewBinding.tvRefundAmount.top)
                        1 -> mViewBinding.svMenu.smoothScrollTo(0, mViewBinding.tvRace.top)
                        2 -> mViewBinding.svMenu.smoothScrollTo(0, mViewBinding.tvHorse.top)
                        3 -> mViewBinding.svMenu.smoothScrollTo(0, mViewBinding.tvJockeyTrainer.top)
                        4 -> mViewBinding.svMenu.smoothScrollTo(0, mViewBinding.tvReading.top)
                        5 -> mViewBinding.svMenu.smoothScrollTo(0, mViewBinding.tvRules.top)
                        6 -> mViewBinding.svMenu.smoothScrollTo(0, mViewBinding.tvFacility.top)
                    }
                    mViewModel.setScrollEnabled(true)
                }
            }
        })

        mViewModel.scrollEnabled.observe(viewLifecycleOwner) {
            if (it) mViewBinding.svMenu.setOnScrollChangeListener { _, _, scrollY, _, _ ->
                when (scrollY) {
                    in 0 until mViewBinding.tvRace.top -> {
                        idx = 0
                        selectTab(0)
                    }

                    in mViewBinding.tvRace.top until mViewBinding.tvHorse.top -> {
                        idx = 1
                        selectTab(1)
                    }

                    in mViewBinding.tvHorse.top until mViewBinding.tvJockeyTrainer.top -> {
                        idx = 2
                        selectTab(2)
                    }

                    in mViewBinding.tvJockeyTrainer.top until mViewBinding.tvReading.top -> {
                        idx = 3
                        selectTab(3)
                    }

                    in mViewBinding.tvReading.top until mViewBinding.tvRules.top -> {
                        idx = 4
                        selectTab(4)
                    }

                    in mViewBinding.tvRules.top until mViewBinding.tvFacility.top -> {
                        idx = 5
                        selectTab(5)
                    }

                    in mViewBinding.tvFacility.top..Int.MAX_VALUE -> {
                        idx = 6
                        selectTab(6)
                    }
                }
            }
            else mViewBinding.svMenu.setOnScrollChangeListener(null)
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d("MenuFragment", idx.toString())
        if (idx != -1) {
            selectTab(idx)
        }
    }

    private fun selectTab(idx: Int) {
        scrollable = false
        mViewBinding.tabLayout.getTabAt(idx)?.select()
        scrollable = true
    }

    private fun fetchData() {
        mViewBinding.btThisWeekHorseSearch.isEnabled = homeViewModel.currentRaceListData.isNotEmpty()

        mViewModel.getLatestEventDate().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {}
                Status.ERROR -> {}
                Status.SUCCESS -> {
                    it.data?.let { response ->
                        when (response.success) {
                            false -> {}
                            true -> {
                                try {
                                    response.data?.latestEventDate?.let { str ->
                                        val temp = "sw17hde01${str}1/"
                                        val cname = "$temp${CheckSum.calculate(temp)}"
                                        mViewBinding.btWin5.setOnClickListener {
                                            Utils.logEventAF(mContext, Constants.AF_WIN5)
                                            findNavController().navigateSafely(
                                                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                                                    link = "${Constants.WIN5}$cname", shouldUsePost = true
                                                )
                                            )
                                        }
                                    }
                                } catch (_: Exception) {
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun setUpButtons() {
        mViewBinding.btRefundList.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_REFUND)
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                    link = Constants.REFUND, shouldUsePost = true
                )
            )
        }

        mViewBinding.btRaceResultSearch.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_RACE_SEARCH_BTN)
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                    link = Constants.RACE_RESULT_SEARCH, shouldUsePost = true
                )
            )
        }


        mViewBinding.btCalendar.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_CALENDAR)
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(Constants.CALENDAR)
            )
        }

        mViewBinding.btBaba.setOnClickListener {
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(Constants.BABA)
            )
        }

        mViewBinding.btFeaturedRace.setOnClickListener {
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(Constants.THIS_WEEK_INFO)
            )
        }


        mViewBinding.btOverseaRace.setOnClickListener {
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(Constants.OVERSEAS)
            )
        }

        mViewBinding.btThisWeekHorseSearch.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_THIS_WEEK_HORSE_BTN)
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                    link = Constants.HORSE, shouldUsePost = true
                )
            )
        }

        mViewBinding.btRaceHorseSearch.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_HORSE_SEARCH_BTN)
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                    link = Constants.HORSE_SEARCH, shouldUsePost = true
                )
            )
        }

        mViewBinding.btSpecialRaceRegisteredHorse.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_SPECIAL_RACE)
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                    link = Constants.SPECIAL_RACE, shouldUsePost = true
                )
            )
        }

        mViewBinding.btJockeyData.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_JOCKEY_DIRECTORY_BTN)
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                    link = Constants.JOCKEY_DIRECTORY, shouldUsePost = true
                )
            )
        }

        mViewBinding.btTrainerData.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_TRAINER_DIRECTORY_BTN)
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                    link = Constants.TRAINER, shouldUsePost = true
                )
            )
        }
        mViewBinding.btAlmostAchievedRecord.setOnClickListener {
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                    Constants.ALMOST_ACHIEVED_RECORD

                )
            )
        }

        mViewBinding.btNewJockeyData.setOnClickListener {
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                    Constants.JOCKEY_DATA
                )
            )
        }

        mViewBinding.btJockeyReading.setOnClickListener {
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                    Constants.JOCKEY_READING, shouldUsePost = true
                )
            )
        }
        mViewBinding.btTrainerReading.setOnClickListener {
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                    Constants.TRAINER_READING, shouldUsePost = true
                )
            )
        }
        mViewBinding.btStallionReading.setOnClickListener {
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                    Constants.STALLION_READING, shouldUsePost = true
                )
            )
        }

        mViewBinding.btHorseRacingFirstTimeGuide.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_BEGINNER_GUIDE_BTN)
            findNavController().navigateSafely(MenuFragmentDirections.actionMenuFragmentToBeginnerGuideFragment())
        }

        mViewBinding.btHorseRacingTicketRule.setOnClickListener {
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                    Constants.TICKET_RULES
                )
            )
        }
        mViewBinding.btWin5Explanation.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.WIN5_EXP)))
        }

        mViewBinding.btRaceCourseInfo.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_RACE_COURSE_BTN)
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(Constants.RACE_COURSE_INFO)
            )
        }
        mViewBinding.btWindInfo.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_WIND_INFO)
            findNavController().navigateSafely(
                MenuFragmentDirections.actionMenuFragmentToWebViewFragment(
                    Constants.FACILITIES_WIN
                )
            )
        }
    }
}