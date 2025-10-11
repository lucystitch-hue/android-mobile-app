package com.imt.test.ui.home

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.imt.test.BuildConfig
import com.imt.test.MainNavDirections
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.ui.BiometricPromptUtils
import com.imt.test.common.util.CheckSum
import com.imt.test.common.util.DayOfWeekType
import com.imt.test.common.util.NoticeType
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.SkipLoginDestination
import com.imt.test.common.util.TabType
import com.imt.test.common.util.UmacaAction
import com.imt.test.common.util.Utils
import com.imt.test.common.util.blockUi
import com.imt.test.common.util.navigateSafely
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentHomeBinding
import com.imt.test.ui.MainActivityViewModel
import com.imt.test.ui.models.UmacaUiModel
import com.imt.test.ui.models.UrgentNoticeModelUiModel
import com.imt.test.ui.models.UrgentNoticeUiModel
import com.imt.test.ui.userGuide.LinkNumberDialog
import com.imt.test.ui.userGuide.UnderAgeDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL
import java.nio.charset.Charset
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter


/*
* Oct 18, 2023: Check whether user is under 20 before using umaca
* Oct 19, 2023: Update banners in TOP screen (slide 6, 7, 8)
* */
@AndroidEntryPoint
class HomeFragment : BaseFragment<HomeViewModel, FragmentHomeBinding>(), OnItemClickListener {
    override val mViewModel: HomeViewModel by activityViewModels()
    private val mainActivityViewModel by activityViewModels<MainActivityViewModel>()

    private lateinit var topicAdapter: TopicListAdapter
    private lateinit var raceAdapter: RaceAdapter
    private lateinit var newsAdapter: NewsAdapter
    private lateinit var overseasRaceAdapter: TopicListAdapter
    private lateinit var faqAdapter: CustomAdapter

    //    private var mViewModel.selectedDateTab: TextView? = null
//    private var mViewModel.selectedPlaceTab: TextView? = null
//    private var mViewModel.tvDateList = mutableListOf<TextView>()
//    private var mViewModel.tvPlaceList = mutableListOf<TextView>()
//    private lateinit var mViewModel.currentDateTime: LocalDateTime
    private val TAG = "HomeFragment"
    private var count: Int = 0

    override fun createViewBinding(inflater: LayoutInflater): FragmentHomeBinding {
        return FragmentHomeBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewModel.restoreSelection()
//        setUpBanners()
        mViewModel.currentDateTime = LocalDateTime.now(ZoneId.of(Constants.VN_TZ))
//        Log.i(TAG, mViewModel.currentDateTime.toString())

        setupFaqRv()
        checkShouldUpdate()
        setUpAdapters()

        // Set Up observer
        setUpObserver()
        setUpDateTab()
        setUpPlaceTab()
        setUpNews()
        setBannerOnClick()
        setButtonOnClick()
        setUpData()
//        getCountNotification()

        mViewBinding.swipeRefresh.setOnRefreshListener {
            requireActivity().blockUi(true)
            mViewModel.currentDateTime = LocalDateTime.now(ZoneId.of(Constants.VN_TZ))
            mViewBinding.swipeRefresh.isRefreshing = true
//            mViewModel.clearData()
            checkShouldUpdate()
            setUpData()
        }
        mViewBinding.btHorse.isEnabled = mViewModel.currentRaceListData.isNotEmpty()
    }

    private fun setUpAdapters() {
        // topics
        topicAdapter = TopicListAdapter({}, true)
        mViewBinding.listRace.apply {
            PagerSnapHelper().attachToRecyclerView(this)
            (layoutManager as GridLayoutManager).orientation = LinearLayoutManager.HORIZONTAL
            adapter = topicAdapter
        }
        // oversea races
        overseasRaceAdapter = TopicListAdapter({}, false)
        mViewBinding.rvOverseasRaces.apply {
            PagerSnapHelper().attachToRecyclerView(this)
            (layoutManager as GridLayoutManager).orientation = LinearLayoutManager.HORIZONTAL
            adapter = overseasRaceAdapter
        }
        // current race
        raceAdapter = RaceAdapter()
        mViewBinding.recyclerViewOnGoingRace.adapter = raceAdapter
        mViewBinding.recyclerViewOnGoingRace.itemAnimator = null
        // news
        newsAdapter = NewsAdapter {
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToGeckoViewFragment(it.link))
        }
        mViewBinding.rvNews.adapter = newsAdapter
    }

    private fun getOverseaRaces() {
//        mViewModel.getOverseaRaces().observe(viewLifecycleOwner) {
//            when (it.status) {
//                Status.LOADING -> {}
//                Status.ERROR -> Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
//                Status.SUCCESS -> it.data?.let { response ->
//                    when (response.success) {
//                        false -> Toast.makeText(requireContext(), response.message, Toast.LENGTH_SHORT).show()
//                        true -> response.data?.run {
//                            mViewBinding.rvOverseasRaces.layoutManager = GridLayoutManager(
//                                mContext,
//                                if (this.size < 4) this.size else 4,
//                                LinearLayoutManager.HORIZONTAL,
//                                false
//                            )
//                            overseasRaceAdapter.submitList(this)
//                        }
//                    }
//                }
//            }
//        }
//        if (BuildConfig.FLAVOR == Constants.DEV) {
        mViewModel.getOverseaRace().observe(viewLifecycleOwner) { data ->
            when (data.status) {
                Status.LOADING -> {
//                        mViewModel.setOverseaRace(emptyList())
                }

                Status.SUCCESS -> {
                    if (data.data == null) mViewModel.setOverseaRace(emptyList())
                    else mViewModel.setOverseaRace(data.data)
                }

                Status.ERROR -> {
//                        mViewModel.setOverseaRace(emptyList())
//                        Toast.makeText(mContext, "${data.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
//        }
    }

    override fun onDestroyView() {
        mViewModel.saveSelection()
        super.onDestroyView()
        requireActivity().blockUi(false)
    }

//    private fun checkTokenStatus() {
//        if (SharedPrefUtils.getBooleanData(requireContext(), SharedPrefUtils.IS_LOGGED_IN)) {
//            SharedPrefUtils.getStringData(requireContext(), SharedPrefUtils.EXPIRE_AT)?.let {
//                val time = Gson().fromJson(it, LocalDateTime::class.java)
//                if (LocalDateTime.now().isAfter(time)) {
//                    SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.IS_LOGGED_IN, false)
//                    MaterialAlertDialogBuilder(requireContext()).setMessage("Token expired, please log-in again")
//                        .setOnDismissListener {
//                            val intent = Intent(requireContext(), AuthActivity::class.java)
//                            startActivity(intent)
//                            requireActivity().finish()
//                        }.show()
//                }
//            }
//        }
//    }

//    private fun getCountNotification() {
//        val userId = try {
//            Gson().fromJson(
//                SharedPrefUtils.getStringData(requireContext(), SharedPrefUtils.USER_INFO_LOGGED_IN),
//                UserInfoDataUiModel::class.java
//            ).userId
//        } catch (ex: Exception) {
//            Log.e("HomeFragment", ex.toString())
//            ""
//        }
//        mViewModel.getCountNotification(userId ?: "").observe(viewLifecycleOwner) {
//            when (it.status) {
//                Status.LOADING -> {}
//                Status.SUCCESS -> {
//                    val mainActivityViewModel by activityViewModels<MainActivityViewModel>()
//                    it.data?.let { baseResponseUiModel ->
//                        when (baseResponseUiModel.success) {
//                            true -> {
//                                baseResponseUiModel.data?.let { it1 ->
//                                    SharedPrefUtils.saveData(
//                                        mContext, SharedPrefUtils.NUM_NOTI, it1.count
//                                    )
//                                    if (it1.count != 0) mainActivityViewModel.setShowBadge(true)
//                                    else mainActivityViewModel.setShowBadge(false)
//                                }
//                            }
//
//                            false -> {
//                                SharedPrefUtils.saveData(mContext, SharedPrefUtils.NUM_NOTI, 0)
//                            }
//                        }
//                    }
//                }
//
//                Status.ERROR -> {
//                    SharedPrefUtils.saveData(mContext, SharedPrefUtils.NUM_NOTI, 0)
//                }
//            }
//        }
//    }

    private fun setUpBanners() {
        Glide.with(this).load(R.drawable.img_test_club).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivTestClub)
        Glide.with(this).load(R.drawable.img_vote_history).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivVotingHistory)
        Glide.with(this).load(R.drawable.img_test_login).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivLogin)
        Glide.with(this).load(R.drawable.img_qr_code).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivQrCode)
        Glide.with(this).load(R.drawable.img_welcome).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivWelcomePrize)
        Glide.with(this).load(R.drawable.img_race_track).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivRaceTrackEvent)
        Glide.with(this).load(R.drawable.banner_betting_ticket_memorial_generic).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivSokupat)
        Glide.with(this).load(R.drawable.img_70th_event).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivEvent)
        Glide.with(this).load(R.drawable.img_test_fun).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivTestFun)
        Glide.with(this).load(R.drawable.img_test_van).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivTestVanUpdate)
        Glide.with(this).load(R.drawable.img_web_generic).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivWebChannel)
        Glide.with(this).load(R.drawable.img_facilities_win).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivFacilitiesWin)
        Glide.with(this).load(R.drawable.img_test_facilities).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivFacilities)
        Glide.with(this).load(R.drawable.img_web_generic).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivPrcRv)
        Glide.with(this).load(R.drawable.img_beginner_guide).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivBeginnerGuide)
        Glide.with(this).load(R.drawable.img_mascot_generic).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivUmaca)
        Glide.with(this).load(R.drawable.img_mascot_generic).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivTurfyClub)
        Glide.with(this).load(R.drawable.img_test_fun_list).diskCacheStrategy(DiskCacheStrategy.NONE)
            .into(mViewBinding.ivTestFunList)
    }

    private fun setButtonOnClick() {
        mViewBinding.btRaceResultSearch.setOnClickListener {
            Utils.logEventAF(requireContext(), Constants.AF_RACE_SEARCH_BTN)
            findNavController().navigateSafely(
                HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                    link = Constants.RACE_RESULT_SEARCH, shouldUsePost = true
                )
            )
        }
//        mViewBinding.btHorseSearch.setOnClickListener {
//            Utils.logEventAF(requireContext(), Constants.AF_HORSE_SEARCH_BTN)
//            findNavController().navigateSafely(
//                HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
//                    link = Constants.HORSE_SEARCH, shouldUsePost = true
//                )
//            )
//        }
        mViewBinding.btHorse.setOnClickListener {
            Utils.logEventAF(requireContext(), Constants.AF_THIS_WEEK_HORSE_BTN)
            findNavController().navigateSafely(
                HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                    link = Constants.HORSE, shouldUsePost = true
                )
            )
        }
        mViewBinding.btJockeyDirectory.setOnClickListener {
            Utils.logEventAF(requireContext(), Constants.AF_JOCKEY_DIRECTORY_BTN)
            findNavController().navigateSafely(
                HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                    link = Constants.JOCKEY_DIRECTORY, shouldUsePost = true
                )
            )
        }
//        mViewBinding.btTrainerDirectory.setOnClickListener {
//            Utils.logEventAF(requireContext(), Constants.AF_TRAINER_DIRECTORY_BTN)
//            findNavController().navigateSafely(
//                HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
//                    link = Constants.TRAINER, shouldUsePost = true
//                )
//            )
//        }
        mViewBinding.btReading.setOnClickListener {
            Utils.logEventAF(requireContext(), Constants.AF_READING_BTN)
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(Constants.READING))
        }
//        mViewBinding.btRaceCourseInfo.setOnClickListener {
//            Utils.logEventAF(requireContext(), Constants.AF_RACE_COURSE_BTN)
//            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(Constants.RACE_COURSE_INFO))
//        }
        mViewBinding.btRefresh.setOnClickListener {
            requireActivity().blockUi(true)
            refreshData()
        }

        mViewBinding.ivOwnTicket.setOnClickListener {
            Utils.logEventAF(requireContext(), Constants.AF_BETTING_TICKET_MEMO_BANNER)
            if (Utils.isUserUnderage(requireContext())) UnderAgeDialogFragment().show(childFragmentManager, "null")
            else findNavController().navigateSafely(HomeFragmentDirections.moveToBettingTicketMemorialFragment())
        }

        mViewBinding.btRefund.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_REFUND)
            findNavController().navigateSafely(
                HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                    link = Constants.REFUND,
                    shouldUsePost = true
                )
            )
        }
        mViewBinding.btSpecialRace.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_SPECIAL_RACE)
            findNavController().navigateSafely(
                HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                    link = Constants.SPECIAL_RACE,
                    shouldUsePost = true
                )
            )
        }

        mViewBinding.btCalendar.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_CALENDAR)
            findNavController().navigateSafely(
                HomeFragmentDirections.actionHomeFragmentToWebViewFragment(Constants.CALENDAR)
            )
        }

        mViewBinding.btExpand.setOnClickListener {
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToMenuFragment())
        }

        mViewBinding.ivFavourite.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_FAVOURITE_HORSE_JOCKEY)
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToFavouriteListFragment())
        }
    }

    private fun setBannerOnClick() {
        mViewBinding.ivTestClub.setOnClickListener {
            skipLoginExternal(SkipLoginDestination.ClubTest)
        }
        mViewBinding.ivVotingHistory.setOnClickListener {
            if (Utils.isUserUnderage(requireContext())) UnderAgeDialogFragment().show(childFragmentManager, "null")
            else {
                BiometricPromptUtils.checkBiometricAuthentication(
                    activity = requireActivity(),
                    processSuccess = { skipLoginExternal(SkipLoginDestination.VoteRef) }
                )
            }
        }
        mViewBinding.ivLogin.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.LANDING_PAGE)))
        }
        mViewBinding.ivQrCode.setOnClickListener {
            Utils.logEventAF(requireContext(), Constants.AF_VOTING_QR_BTN)
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.QR_CODE)))
        }

//        mViewBinding.btRaceCourseInfo.setOnClickListener {
//            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(Constants.COURSE_INFO))
//        }
        mViewBinding.tvBuyTicket20YearOld.setOnClickListener {
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(Constants.RULES))

        }
        mViewBinding.tvGamblingAddictionMeasures.setOnClickListener {
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(Constants.DISORDER))

        }
        mViewBinding.btNewsViewAll.setOnClickListener {
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToGeckoViewFragment(Constants.NEWS))

        }
        mViewBinding.ctHotRaceInWeek.setOnClickListener {
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToGeckoViewFragment(Constants.THIS_WEEK_INFO))

        }
        mViewBinding.clOverseasRaces.setOnClickListener {
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToGeckoViewFragment(Constants.OVERSEAS_INFO))
        }

        mViewBinding.btConditions.setOnClickListener {
            findNavController().navigateSafely(
                HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                    link = Constants.CONDITIONS, shouldUsePost = true
                )
            )

        }
        mViewBinding.ivWelcomePrize.setOnClickListener {
            moveToApp(Constants.WELCOME_TEST_PACKAGE)
        }
        mViewBinding.ivRaceTrackEvent.setOnClickListener {
            moveToApp(Constants.RACE_TRACK_EVENT_PACKAGE)

        }
        mViewBinding.ivSokupat.setOnClickListener {
            Utils.logEventAF(requireContext(), Constants.AF_ONLINE_VOTING_NEW_REGISTRATION)
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.SOKUPAT)))
        }

        mViewBinding.ivTestFacebook.setOnClickListener {
//            if (Utils.isAppInstalled(requireContext(), Constants.FACEBOOK_PACKAGE)) {
//                try {
//                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("fb://page/${Constants.TEST_FB_ID}"))
//                    startActivity(intent)
//                } catch (_: Exception) {
//                    startActivity(
//                        Intent(
//                            Intent.ACTION_VIEW,
//                            Uri.parse(Constants.TEST_FACEBOOK)
//                        )
//                    )
//                }
//            } else {
//                startActivity(
//                    Intent(
//                        Intent.ACTION_VIEW,
//                        Uri.parse(Constants.TEST_FACEBOOK)
//                    )
//                )
//            }
            startActivity(
                Intent(
                    Intent.ACTION_VIEW, Uri.parse(Constants.TEST_FACEBOOK)
                )
            )
        }

        mViewBinding.ivYoutube.setOnClickListener {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW, Uri.parse(Constants.TEST_YOUTUBE)
                )
            )
        }

        mViewBinding.ivEvent.setOnClickListener {
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(link = Constants.TEST_70TH_EVENT))
        }

        mViewBinding.ivTestInstagram.setOnClickListener {
//            if (Utils.isAppInstalled(requireContext(), Constants.INSTAGRAM_PACKAGE)) {
//                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/_u/test.official"))
//                startActivity(intent)
//            } else {
//                startActivity(
//                    Intent(
//                        Intent.ACTION_VIEW,
//                        Uri.parse(Constants.TEST_INSTAGRAM)
//                    )
//                )
//            }
            startActivity(
                Intent(
                    Intent.ACTION_VIEW, Uri.parse(Constants.TEST_INSTAGRAM)
                )
            )
        }

        mViewBinding.ivTestFun.setOnClickListener {
//            navigateWithAction(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(Constants.TEST_FUN))
            startActivity(
                Intent(
                    Intent.ACTION_VIEW, Uri.parse(Constants.TEST_FUN)
                )
            )
        }

        mViewBinding.ivTestVanUpdate.setOnClickListener {
            moveToApp(Constants.TEST_VAN_PACKAGE)
        }

        mViewBinding.ivWebChannel.setOnClickListener {
//            navigateWithAction(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(Constants.GREEN_CHANNEL))
            startActivity(
                Intent(
                    Intent.ACTION_VIEW, Uri.parse(Constants.GREEN_CHANNEL)
                )
            )
        }

        mViewBinding.ivTurfyClub.setOnClickListener {
//            navigateWithAction(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(Constants.TURFY))
            startActivity(
                Intent(
                    Intent.ACTION_VIEW, Uri.parse(Constants.TURFY)
                )
            )
        }

        mViewBinding.ivBeginnerGuide.setOnClickListener {
            Utils.logEventAF(requireContext(), Constants.AF_BEGINNER_GUIDE_BTN)
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToBeginnerGuideFragment())
        }

        mViewBinding.ivFacilities.setOnClickListener {
            Utils.logEventAF(requireContext(), Constants.AF_RACE_COURSE_BTN)
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(Constants.RACE_COURSE_INFO))
        }

        mViewBinding.ivFacilitiesWin.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_WIND_INFO)
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(Constants.FACILITIES_WIN))
        }

        mViewBinding.ivTestTwitter.setOnClickListener {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW, Uri.parse(Constants.TEST_TWITTER)
                )
            )
        }
        mViewBinding.ivUmaca.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_UMACA)
            if (Utils.isUserUnderage(mContext)) UnderAgeDialogFragment().show(childFragmentManager, "null")
            else {
                BiometricPromptUtils.checkBiometricAuthentication(
                    activity = requireActivity(),
                    processSuccess = { skipLoginExternal(SkipLoginDestination.Umaca) }
                )
            }
        }

        mViewBinding.ivPrcRv.setOnClickListener {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW, Uri.parse(Constants.PRC_RV)
                )
            )
        }

        mViewBinding.ivTestFunList.setOnClickListener {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW, Uri.parse(Constants.TEST_FUN_LIST)
                )
            )
        }
    }

    private fun moveToApp(packageName: String) {
        if (!Utils.isAppInstalled(requireContext(), packageName)) {
            try {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")
                    )
                )
            } catch (ex: ActivityNotFoundException) {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
                    )
                )
            }
        } else {
            try {
                requireContext().packageManager.getLaunchIntentForPackage(packageName)?.let {
                    startActivity(it)
                }
            } catch (ex: Exception) {
                Log.e("HomeFragment", ex.toString())
            }
        }
    }


    private fun skipLoginExternal(destination: SkipLoginDestination) {
//        val userInfo = Utils.getCurrentIpatSkipLoggin(mContext)
//        if (userInfo?.siteUserId.isNullOrEmpty() || userInfo?.siteUserId == "null") {
//            Toast.makeText(
//                mContext,
//                getString(R.string.cant_skip_loggin),
//                Toast.LENGTH_SHORT
//            ).show()
//        } else {
//            when (destination) {
//                SkipLoginDestination.ClubTest -> {
//                    val id = "IPP2NB01"
//                    val no = userInfo?.siteUserId
//                    val p = userInfo?.parsNo
//                    val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
//                    val prm = no + p + date + id
//                    val key = MessageDigest.getInstance("MD5").digest(
//                        prm.toByteArray(Charsets.UTF_8)
//                    ).joinToString("") { "%02x".format(it) }
//                    val url = "https://m.clubtestnet.localhost/clubtestnet_mo/servlet/MILogin?i=$no&u=3&bac=$key"
//                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
////                    navigateWithAction(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(Constants.CLUB_TEST_LOGIN))
//                }
//
//                SkipLoginDestination.VoteRef -> {
////                    val id = "TOHYOU01"
////                    val no = userInfo?.siteUserId
////                    val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
////                    val prm = no + date + id
////                    val key = MessageDigest.getInstance("MD5").digest(
////                        prm.toByteArray(Charsets.UTF_8)
////                    ).joinToString("") { "%02x".format(it) }
////                    val url = "https://www.nvinq.localhost/testsp/TESTSMP010/?aid=$no&akey=$key"
////                    navigateWithAction(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(url))
//                    navigateWithAction(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(Constants.VOTE_REF))
//                }
//            }
//        val userInfo = Utils.getCurrentIpatSkipLoggin(mContext)
        when (destination) {
            SkipLoginDestination.ClubTest -> {
//                if (userInfo?.siteUserId.isNullOrEmpty() || userInfo?.siteUserId == "null") {
//                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.CLUB_TEST_LOGIN)))
//                } else {


//                val id = "IPP2NB01"
//                val no = userInfo?.siteUserId ?: ""
//                val p = userInfo?.parsNo ?: ""
//                val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
//                val prm = no + p + date + id
//                val key = MessageDigest.getInstance("MD5").digest(
//                    prm.toByteArray(Charsets.UTF_8)
//                ).joinToString("") { "%02x".format(it) }
//                val url = "https://m.clubtestnet.localhost/clubtestnet_mo/servlet/MILogin?i=$no&u=3&bac=$key"
//                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.CLUB_TEST_LOGIN)))

//                    navigateWithAction(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(Constants.CLUB_TEST_LOGIN))
            }
//            }

            SkipLoginDestination.VoteRef -> {
//                    val id = "TOHYOU01"
//                    val no = userInfo?.siteUserId ?: ""
//                    val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
//                    val prm = no + date + id
//                    val key = MessageDigest.getInstance("MD5").digest(
//                        prm.toByteArray(Charsets.UTF_8)
//                    ).joinToString("") { "%02x".format(it) }
//                    val url = "https://www.nvinq.localhost/testsp/TESTSMP010/?aid=$no&akey=$key"
//                    navigateWithAction(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(url))

                val userInfo = Utils.getCurrentIpatSkipLoggin(mContext)
                if (userInfo?.siteUserId.isNullOrEmpty() || userInfo?.siteUserId == "null") {
                    LinkNumberDialog().show(childFragmentManager, null)
                } else findNavController().navigateSafely(
                    HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                        Constants.VOTE_REF
                    )
                )
            }

            SkipLoginDestination.Umaca -> {
                skipLoginUmaca()
            }
        }
    }

    private fun getFeaturedRace() {
        mViewModel.getListTopic().observe(viewLifecycleOwner) { data ->
            when (data.status) {
                Status.LOADING -> {
//                    mViewModel.setFeaturedRace(emptyList())
                }

                Status.SUCCESS -> {
                    if (data.data == null) mViewModel.setFeaturedRace(emptyList())
                    else mViewModel.setFeaturedRace(data.data)
                }

                Status.ERROR -> {
//                    mViewModel.setFeaturedRace(emptyList())
                    Toast.makeText(mContext, "${data.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Date tab
    private fun setUpDateTab() {
        val tabConstraintLayout = mViewBinding.clDate
        val constraintSet = ConstraintSet()
        constraintSet.clone(tabConstraintLayout)
        mViewModel.date.observe(viewLifecycleOwner) {
            if (it.isEmpty()) {
                mViewBinding.clDate.isVisible = false
                mViewBinding.spacerCurrentRace.isVisible = false
            } else {
                mViewBinding.clDate.isVisible = true
                mViewBinding.spacerCurrentRace.isVisible = true
                setTabConstraint(tabConstraintLayout, mViewModel.tvDateList, it, constraintSet, TabType.DateTab)

                for (i in 0 until mViewModel.tvDateList.size) {
                    mViewModel.tvDateList[i].setOnClickListener {
                        mViewModel.selectedDateTabId = mViewModel.tvDateList[i].id
                        mViewModel.changeSelectedDate(mViewModel.tvDateList[i].text.toString())
                        mViewModel.dateClickedIdx = i
                    }
                }
                try {
                    // Date change
                    mViewModel.currentDateTime = LocalDateTime.now(ZoneId.of(Constants.VN_TZ))
                    if (mViewModel.currentDateTime.dayOfYear != mainActivityViewModel.prevDateTime.dayOfYear) {
                        mainActivityViewModel.prevDateTime = mViewModel.currentDateTime
                        processDate()
                    }
                    // Same date
                    else {
                        Log.i(TAG, "Same date")
                        if (mainActivityViewModel.shouldChangeDate) {
                            processDate()
                            mainActivityViewModel.shouldChangeDate = false
                            mainActivityViewModel.prevDateTime = mViewModel.currentDateTime
                        }
                    }
                    Log.i(TAG, mViewModel.dateClickedIdx.toString())
                    mViewModel.tvDateList[mViewModel.dateClickedIdx].performClick()
                } catch (_: Exception) {
//                    mViewModel.dateClickedIdx = 0
//                                        mViewModel.tvDateList[0].performClick()
                    val currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                    if (currentDate.toString() !in mViewModel.dateList) {
                        mViewModel.dateClickedIdx = try {
                            if (mViewModel.currentDateTime.isBefore(
                                    LocalDate.parse(
                                        mViewModel.dateList.first(), DateTimeFormatter.ofPattern("yyyyMMdd")
                                    ).atStartOfDay()
                                )
                            ) 0
                            else (mViewModel.dateList.size - 1)
                        } catch (ex: Exception) {
                            Log.e(TAG, ex.toString())
                            0
                        }
                        try {
                            mViewModel.tvDateList[mViewModel.dateClickedIdx].performClick()
                        } catch (_: Exception) {
                            mViewModel.dateClickedIdx = 0
                            mViewModel.tvDateList[mViewModel.dateClickedIdx].performClick()
                        }
                        Log.e(TAG, "Error clicking date")
                    }
                }
            }
        }
    }

    private fun processDate() {
        val localDateList = mViewModel.dateList.map { elem ->
            LocalDate.parse(
                elem,
                DateTimeFormatter.ofPattern("yyyyMMdd")
            )
        }
        val currentDate = LocalDate.now(ZoneId.of(Constants.VN_TZ))
        if (currentDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) !in mViewModel.dateList) {
            mViewModel.dateClickedIdx =
                if (currentDate.isBefore(localDateList.first())) {
                    0
                } else if (currentDate.isAfter(localDateList.last())) {
                    mViewModel.dateList.size - 1
                } else {
                    val nearestAfter = localDateList.firstOrNull { elem -> elem.isAfter(currentDate) }
                    mViewModel.dateList.indexOf(nearestAfter?.format(DateTimeFormatter.ofPattern("yyyyMMdd")))
                }
        } else
        // Before 7PM
        {
            if (mViewModel.currentDateTime.hour < 19) {
                Log.i(TAG, "Date changed, < 19")
                mViewModel.dateClickedIdx = mViewModel.dateList.indexOf(
                    mViewModel.currentDateTime.format(
                        DateTimeFormatter.ofPattern(
                            "yyyyMMdd"
                        )
                    )
                )
            }
            // On or After 7PM
            else {
                Log.i(TAG, "Date changed, >= 19")
                val nearestAfter = localDateList.firstOrNull { elem -> elem.isAfter(currentDate) }
                mViewModel.dateClickedIdx =
                    if (nearestAfter == null) mViewModel.dateList.size - 1 else mViewModel.dateList.indexOf(
                        nearestAfter.format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                    )
                Log.i(TAG, mViewModel.dateClickedIdx.toString())
            }
        }
    }

    private fun setUpPlaceTab() {
        val tabConstraintLayout = mViewBinding.clPlace
        val constraintSet = ConstraintSet()
        constraintSet.clone(tabConstraintLayout)
        mViewModel.location.observe(viewLifecycleOwner) {
            if (it.isEmpty()) {
                mViewBinding.clPlace.isVisible = false
                mViewBinding.cvCurrentRace.isVisible = false
            } else {
                mViewBinding.clPlace.isVisible = true
                mViewBinding.clPlace.setPadding(0, resources.getDimension(R.dimen.padding_20dp).toInt(), 0, 0)
                mViewBinding.cvCurrentRace.isVisible = true
                setTabConstraint(tabConstraintLayout, mViewModel.tvPlaceList, it, constraintSet, TabType.PlaceTab)

                for (i in 0 until mViewModel.tvPlaceList.size) {
                    mViewModel.tvPlaceList[i].setOnClickListener {
                        mViewModel.selectedPlaceTabId = mViewModel.tvPlaceList[i].id
                        mViewModel.changeSelectedLocation(mViewModel.tvPlaceList[i].text.toString())
                        mViewModel.placeClickedIdx = i
                    }
                }
//                if (!mViewModel.isAfterNavigation) mViewModel.tvPlaceList[0].performClick()
//                else {
//                    mViewModel.tvPlaceList[mViewModel.placeClickedIdx].performClick()
//                    mViewModel.isAfterNavigation = false
//                }
                try {
                    mViewModel.tvPlaceList[mViewModel.placeClickedIdx].performClick()
                } catch (_: Exception) {
                    Log.e("HomeFragment", "Error clicking place")
                    mViewModel.placeClickedIdx = 0
                    mViewModel.tvPlaceList[mViewModel.placeClickedIdx].performClick()
                }
                if (mViewModel.shouldCheckPriority) checkPriority()
            }
        }
    }


    private fun createTab(text: String, type: TabType): TextView {
        val textView = if (type == TabType.DateTab) {
            layoutInflater.inflate(R.layout.tab_date, mViewBinding.clDate, false) as TextView
        } else {
            layoutInflater.inflate(R.layout.tab_place, mViewBinding.clPlace, false) as TextView
        }
        textView.id = View.generateViewId()
        textView.text = text
        textView.letterSpacing = 0.1F
        return textView
    }

    private fun setTabConstraint(
        tabConstraintLayout: ConstraintLayout,
        tabList: MutableList<TextView>,
        itemList: List<String>,
        constraintSet: ConstraintSet,
        type: TabType
    ) {
        tabList.clear()
        tabConstraintLayout.removeAllViews()
        for (element in itemList) {
            val tab = createTab(element, type)
            tabList.add(tab)
            tabConstraintLayout.addView(tab)
        }
        val widthPixels =
            if (Resources.getSystem().displayMetrics.widthPixels > Resources.getSystem().displayMetrics.heightPixels) Resources.getSystem().displayMetrics.heightPixels else Resources.getSystem().displayMetrics.widthPixels
        val width = when (type) {
            TabType.DateTab -> when (resources.getBoolean(R.bool.isTablet)) {
                false -> (widthPixels - 2 * resources.getDimension(R.dimen.margin_end_start_home_fragment) - 4 * resources.getDimension(
                    R.dimen.padding_date_tab
                )) / 3.0

                true -> resources.getDimension(R.dimen.width_tab_date)
            }

            TabType.PlaceTab -> when (resources.getBoolean(R.bool.isTablet)) {
                false -> (widthPixels - 2 * resources.getDimension(R.dimen.margin_end_start_home_fragment) - 4 * resources.getDimension(
                    R.dimen.padding_place_tab
                )) / 3.0

                true -> resources.getDimension(R.dimen.width_tab_place)
            }
        }

//        val width = when (resources.getBoolean(R.bool.isTablet)) {
//            false -> (widthPixel - 2 * resources.getDimension(R.dimen.margin_end_start_home_fragment) - 4 * resources.getDimension(
//                R.dimen.padding_date_tab
//            )) / 3.0
//
//            true -> resources.getDimension(R.dimen.width_tab_date)
//        }

        for (i in 0 until tabList.size) {
            // first item
            if (i == 0) {
                constraintSet.connect(
                    tabList[i].id,
                    ConstraintSet.START,
                    ConstraintSet.PARENT_ID,
                    ConstraintSet.START,
                    resources.getDimension(R.dimen.margin_end_start_home_fragment).toInt()
                )
            } else {
                constraintSet.connect(
                    tabList[i].id,
                    ConstraintSet.START,
                    tabList[i - 1].id,
                    ConstraintSet.END,
                    if (type == TabType.DateTab) resources.getDimension(R.dimen.padding_date_tab)
                        .toInt() else resources.getDimension(R.dimen.padding_place_tab).toInt()
                )
            }
            // last item or only 1 item
            if ((i == 0 && tabList.size == 1) || (i == tabList.size - 1)) {
                constraintSet.connect(
                    tabList[i].id,
                    ConstraintSet.END,
                    ConstraintSet.PARENT_ID,
                    ConstraintSet.END,
                    resources.getDimension(R.dimen.margin_end_start_home_fragment).toInt()
                )
            } else {
                constraintSet.connect(
                    tabList[i].id,
                    ConstraintSet.END,
                    tabList[i + 1].id,
                    ConstraintSet.START,
                    if (type == TabType.DateTab) resources.getDimension(R.dimen.padding_date_tab)
                        .toInt() else resources.getDimension(R.dimen.padding_place_tab).toInt()
                )
            }
            constraintSet.connect(
                tabList[i].id, ConstraintSet.TOP, ConstraintSet.PARENT_ID, ConstraintSet.TOP, 0
            )
            constraintSet.connect(
                tabList[i].id, ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM, 0
            )
            constraintSet.setVerticalBias(tabList[i].id, 1.0f)
            constraintSet.constrainHeight(
                tabList[i].id,
                if (type == TabType.DateTab) resources.getDimension(R.dimen.height_unselected_date_tab)
                    .toInt() else resources.getDimension(R.dimen.height_tab_place).toInt()
            )
            constraintSet.constrainWidth(
                tabList[i].id, width.toInt()
            )
        }
        constraintSet.applyTo(tabConstraintLayout)
    }

    private fun fetchCurrentRaceList() {
        requireActivity().blockUi(true)
        mViewModel.fetchCurrentRaceList().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
//                    mViewBinding.progressIndicatorRaceList.visibility = VISIBLE
                    mViewBinding.progressIndicatorHome.visibility = VISIBLE
                    mViewModel.selectedDateTabId = null
                    mViewModel.selectedPlaceTabId = null
//                    hideCurrentRace(true)
                }

                Status.SUCCESS -> {
                    requireActivity().blockUi(false)
                    hideCurrentRace(false)
                    mViewBinding.swipeRefresh.isRefreshing = false
                    if (it.data.isNullOrEmpty()) mViewBinding.btHorse.isEnabled = false
                    else {
                        mViewBinding.btHorse.isEnabled = true
                        mViewBinding.btHorse.setOnClickListener {
                            Utils.logEventAF(requireContext(), Constants.AF_THIS_WEEK_HORSE_BTN)
                            findNavController().navigateSafely(
                                HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                                    link = Constants.HORSE, shouldUsePost = true
                                )
                            )
                        }
                    }
                    it.data?.let { it2 ->
                        mViewModel.setCurrentRaceList(it2)
                    } ?: run {
                        mViewModel.setCurrentRaceList(emptyList())
                    }
                    mViewBinding.progressIndicatorHome.visibility = GONE
                }

                Status.ERROR -> {
                    requireActivity().blockUi(false)
//                    hideCurrentRace(true)
                    mViewBinding.swipeRefresh.isRefreshing = false
                    Toast.makeText(mContext, "${it.message}", Toast.LENGTH_SHORT).show()
                    mViewBinding.progressIndicatorHome.visibility = GONE
                }
            }
        }
    }

    private fun setUpNews() {
        mViewBinding.rvNews.addItemDecoration(DividerItemDecoration(
            mViewBinding.rvNews.context, DividerItemDecoration.VERTICAL
        ).apply {
            ResourcesCompat.getDrawable(resources, R.drawable.divider_dash, null)?.let {
                setDrawable(it)
            }
        })

//        mViewBinding.recyclerViewOnGoingRace.addItemDecoration(DividerItemDecoration(
//            mViewBinding.recyclerViewOnGoingRace.context, DividerItemDecoration.VERTICAL
//        ).apply {
//            ResourcesCompat.getDrawable(resources, R.drawable.divider_dash, null)?.let {
//                setDrawable(it)
//            }
//        })

        mViewBinding.recyclerViewOnGoingRace.addItemDecoration(object : RecyclerView.ItemDecoration() {
            private var mDivider = ResourcesCompat.getDrawable(resources, R.drawable.divider_race, null)
            override fun onDrawOver(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
                val dividerLeft = parent.paddingLeft
                val dividerRight = parent.width - parent.paddingRight
                val childCount = parent.childCount
                for (i in 0..childCount - 2) {
                    val child = parent.getChildAt(i)
                    val params = child.layoutParams as RecyclerView.LayoutParams
                    val dividerTop = child.bottom + params.bottomMargin
                    val dividerBottom = dividerTop + mDivider!!.intrinsicHeight
                    mDivider!!.setBounds(dividerLeft, dividerTop, dividerRight, dividerBottom)
                    mDivider!!.draw(c)
                }
            }
        })
    }

    private fun setUpObserver() {
        mViewModel.currentRaceListLiveData.observe(viewLifecycleOwner) {
            raceAdapter.submitList(it)
//            mViewBinding.recyclerViewOnGoingRace.post {
//                if (it.isEmpty()) {
//                    mViewBinding.recyclerViewOnGoingRace.setPadding(0, 0, 0, 0)
//                } else {
//                    mViewBinding.recyclerViewOnGoingRace.setPadding(
//                        0,
//                        resources.getDimension(R.dimen.padding10).toInt(),
//                        0,
//                        resources.getDimension(R.dimen.padding_20dp).toInt()
//                    )
//                }
//            }
        }

        mViewModel.selectedColler.observe(viewLifecycleOwner) {
            when (it) {
                "A" -> {
                    mViewBinding.cvCurrentRace.setBackgroundColor(
                        resources.getColor(
                            R.color.bg_A_current_race, null
                        )
                    )
                    changePlaceTabColor(R.color.bt_A_current_race)
                }

                "B" -> {
                    mViewBinding.cvCurrentRace.setBackgroundColor(
                        resources.getColor(
                            R.color.bg_B_current_race, null
                        )
                    )
                    changePlaceTabColor(R.color.bt_B_current_race)
                }

                "C" -> {
                    mViewBinding.cvCurrentRace.setBackgroundColor(
                        resources.getColor(
                            R.color.bg_C_current_race, null
                        )
                    )
                    changePlaceTabColor(R.color.bt_C_current_race)
                }
            }
        }
        mViewModel.selectedDayOfWeekType.observe(viewLifecycleOwner) {
            when (it) {
                DayOfWeekType.Sat -> changeDateTabColor(R.color.tab_date_Sat)
                DayOfWeekType.Sun -> changeDateTabColor(R.color.tab_date_Sun)
                DayOfWeekType.Holiday -> changeDateTabColor(R.color.tab_date_Holiday)
            }
        }
        mViewModel.featuredRace.observe(viewLifecycleOwner) {
            if (it.isEmpty()) {
                mViewBinding.llHotRaceInWeek.visibility = GONE
                mViewBinding.listRace.setPadding(0, 0, 0, 0)
            } else {
                mViewBinding.llHotRaceInWeek.visibility = VISIBLE
                mViewBinding.listRace.setPadding(
                    0,
                    resources.getDimension(R.dimen.padding5).toInt(),
                    0,
                    resources.getDimension(R.dimen.padding5).toInt()
                )
                if (it.size <= 4) {
                    val layoutManager = object : GridLayoutManager(mContext, it.size) {
                        override fun canScrollHorizontally(): Boolean {
                            return false
                        }

                        override fun setOrientation(orientation: Int) {
                            super.setOrientation(HORIZONTAL)
                        }
                    }
                    mViewBinding.listRace.layoutManager = layoutManager
                }

                (mViewBinding.listRace.layoutManager as GridLayoutManager).spanCount =
                    if (it.size < 4) it.size else 4
            }
            topicAdapter.submitList(it)
        }

        mViewModel.overseasRaces.observe(viewLifecycleOwner) {
            if (it.isEmpty()) {
                mViewBinding.llOverseaRace.visibility = GONE
                mViewBinding.rvOverseasRaces.setPadding(0, 0, 0, 0)
            } else {
                mViewBinding.llOverseaRace.visibility = VISIBLE
                mViewBinding.rvOverseasRaces.setPadding(
                    0,
                    resources.getDimension(R.dimen.padding5).toInt(),
                    0,
                    resources.getDimension(R.dimen.padding5).toInt()
                )
                if (it.size <= 4) {
                    val layoutManager = object : GridLayoutManager(mContext, it.size) {
                        override fun canScrollHorizontally(): Boolean {
                            return false
                        }

                        override fun setOrientation(orientation: Int) {
                            super.setOrientation(HORIZONTAL)
                        }
                    }
                    mViewBinding.rvOverseasRaces.layoutManager = layoutManager
                }
                (mViewBinding.rvOverseasRaces.layoutManager as GridLayoutManager).spanCount =
                    if (it.size < 4) it.size else 4
            }
            overseasRaceAdapter.submitList(it)
        }
    }


    private fun changePlaceTabColor(colorRes: Int) {
        mViewModel.selectedPlaceTabId?.let {
            mViewModel.tvPlaceList.filter { item -> item.id == it }.apply {
                if (this.isNotEmpty()) {
                    val tv = this.first()
                    (tv.background as LayerDrawable).apply {
                        this.mutate()
                        (findDrawableByLayerId(R.id.tab_background) as GradientDrawable).apply {
                            setColor(mContext.getColor(colorRes))
                        }
                        (findDrawableByLayerId(R.id.tab_foreground) as GradientDrawable).apply {
                            setColor(mContext.getColor(colorRes))
                        }
                    }
                    tv.setTextColor(Color.WHITE)
                    tv.layoutParams.height = resources.getDimension(R.dimen.height_tab_place).toInt()
                    tv.requestLayout()
                    for (remaining in mViewModel.tvPlaceList) {
                        if (remaining.id != mViewModel.selectedPlaceTabId) {
                            val layerDrawable = remaining.background as LayerDrawable
                            layerDrawable.mutate()
                            val backgroundView =
                                layerDrawable.findDrawableByLayerId(R.id.tab_background) as GradientDrawable
                            val foregroundView =
                                layerDrawable.findDrawableByLayerId(R.id.tab_foreground) as GradientDrawable
                            when (checkPlaceColor(remaining.text.toString())) {
                                "A" -> {
                                    backgroundView.setColor(mContext.getColor(R.color.bt_A_current_race))
                                    remaining.setTextColor(mContext.getColor(R.color.bt_A_current_race))
                                }

                                "B" -> {
                                    backgroundView.setColor(mContext.getColor(R.color.bt_B_current_race))
                                    remaining.setTextColor(mContext.getColor(R.color.bt_B_current_race))
                                }

                                else -> {
                                    backgroundView.setColor(mContext.getColor(R.color.bt_C_current_race))
                                    remaining.setTextColor(mContext.getColor(R.color.bt_C_current_race))
                                }
                            }
                            foregroundView.setColor(Color.WHITE)
                            remaining.layoutParams.height =
                                resources.getDimension(R.dimen.height_tab_place_unselected).toInt()
                            remaining.requestLayout()
                        }
                    }
                }
            }
        }
    }

    private fun changeDateTabColor(colorRes: Int) {
        mViewModel.selectedDateTabId?.let {
            mViewModel.tvDateList.filter { item -> item.id == it }.apply {
                if (this.isNotEmpty()) {
                    mViewBinding.spacerCurrentRace.setBackgroundColor(
                        resources.getColor(
                            colorRes, null
                        )
                    )
                    val tv = this.first()
                    (tv.background as LayerDrawable).apply {
                        this.mutate()
                        (findDrawableByLayerId(R.id.tab_background) as GradientDrawable).apply {
                            setColor(mContext.getColor(colorRes))
                        }
                        (findDrawableByLayerId(R.id.tab_foreground) as GradientDrawable).apply {
                            setColor(mContext.getColor(colorRes))
                        }
                    }
                    tv.setTextColor(Color.WHITE)
                    tv.layoutParams.height = resources.getDimension(R.dimen.height_selected_date_tab).toInt()

                    for (remaining in mViewModel.tvDateList) {
                        if (remaining.id != mViewModel.selectedDateTabId) {
                            val layerDrawable = remaining.background as LayerDrawable
                            layerDrawable.mutate()
                            val backgroundView =
                                layerDrawable.findDrawableByLayerId(R.id.tab_background) as GradientDrawable
                            val foregroundView =
                                layerDrawable.findDrawableByLayerId(R.id.tab_foreground) as GradientDrawable
                            when (checkDayOfWeekType(remaining.text.toString())) {
                                DayOfWeekType.Sat -> {
                                    backgroundView.setColor(mContext.getColor(R.color.tab_date_Sat))
                                    remaining.setTextColor(mContext.getColor(R.color.tab_date_Sat))
                                }

                                DayOfWeekType.Sun -> {
                                    backgroundView.setColor(mContext.getColor(R.color.tab_date_Sun))
                                    remaining.setTextColor(mContext.getColor(R.color.tab_date_Sun))
                                }

                                else -> {
                                    backgroundView.setColor(mContext.getColor(R.color.tab_date_Holiday))
                                    remaining.setTextColor(mContext.getColor(R.color.tab_date_Holiday))
                                }
                            }
                            remaining.layoutParams.height =
                                resources.getDimension(R.dimen.height_unselected_date_tab).toInt()
                            foregroundView.setColor(Color.WHITE)
                            remaining.requestLayout()
                        }
                    }
                }
            }
        }

        mViewModel.newsList.observe(viewLifecycleOwner) {
            if (it != null) newsAdapter.submitList(it)
        }
    }

    fun setUpData() {
        fetchCurrentRaceList()
        getFeaturedRace()
        getOverseaRaces()
        setupUrgentNotice()
        getLatestEventDate()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupFaqRv(){
        val layoutManager = object : LinearLayoutManager(mContext) {
            override fun smoothScrollToPosition(
                recyclerView: RecyclerView?,
                state: RecyclerView.State?,
                position: Int
            ) {
                super.smoothScrollToPosition(recyclerView, state, position)
                val smoothScroller = object : LinearSmoothScroller(mContext) {
                    private val SPEED : Float = 4000f// Change this value (default=25f)
                    override fun calculateSpeedPerPixel(displayMetrics: DisplayMetrics?): Float {
                        return SPEED / (displayMetrics?.densityDpi ?: 0)
                    }
                }
                smoothScroller.targetPosition = position
                startSmoothScroll(smoothScroller)
            }

            override fun canScrollHorizontally(): Boolean {
                return false
            }
        }
        layoutManager.orientation = LinearLayoutManager.HORIZONTAL
        mViewBinding.rvFaq.layoutManager = layoutManager
        val st1 ="Horse racing tickets from age 20"
        val st2 ="TEST gambling addiction countermeasures"
        val repeatCount = 100000
        // Create the list with alternating strings
        val repeatedList = mutableListOf<String>()
        for (i in 0 until repeatCount) {
            repeatedList.add(st1)
            repeatedList.add(st2)
        }
        faqAdapter = CustomAdapter(repeatedList,this)
        mViewBinding.rvFaq.adapter = faqAdapter
        val spacingInPixels = resources.getDimensionPixelSize(R.dimen.padding_20dp) // Get spacing from resources
        mViewBinding.rvFaq.addItemDecoration(SpacesItemDecoration(spacingInPixels))
        mViewBinding.rvFaq.isDragEnabled = false
        val speedScroll : Long = 100
        val handler = Handler()
        val runnable: Runnable = object : Runnable {
            override fun run() {
                if (count == faqAdapter.itemCount){
                    mViewBinding.rvFaq.scrollToPosition(0)
                    count = 0
                }
                if (count < faqAdapter.itemCount) {
                    mViewBinding.rvFaq.smoothScrollToPosition(++count)
                    handler.postDelayed(this, speedScroll)
                }
            }
        }
        handler.postDelayed(runnable, speedScroll)
    }

    private fun setupUrgentNotice() {
        mViewModel.getUrgentNotice().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {}
                Status.SUCCESS -> {
                    it.data?.let { baseResponseUiModel ->
                        val urgentNotice = try {
                            baseResponseUiModel.aysy02?.get(0)
                        } catch (_: Exception) {
                            null
                        }
                        val latestVersion =
                            baseResponseUiModel.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0017" }?.sys01value

                        val noticeType =
                            baseResponseUiModel.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0013" }?.sys01value


                        baseResponseUiModel.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0003" }?.sys01value?.toIntOrNull()
                            ?.let { maxVal ->
                                mViewModel.fetchNews(maxVal)
                            }

                        urgentNotice?.let { model ->
                            if (model.yukoFlg == "1") {
                                // Urgent notice => normal
                                if (noticeType == NoticeType.NORMAL.value) {
                                    displayNotice(model, baseResponseUiModel)
                                }
                                // Check version notice
                                else if (noticeType == NoticeType.UPGRADE.value) {
                                    mViewBinding.llUrgentNotice.visibility = GONE
//                                    latestVersion?.let { latestVer ->
//                                        Log.i(TAG, latestVer)
//                                        when (ComparableVersion(latestVer).compareTo(ComparableVersion(BuildConfig.VERSION_NAME))) {
//                                            in 1..Int.MAX_VALUE -> {
//                                                Log.i(TAG, "upgrade available")
//                                                mViewBinding.llUrgentNotice.visibility = VISIBLE
//                                                displayNotice(model, baseResponseUiModel)
//                                            }
//
//                                            else -> {
//                                                Log.i(TAG, "no need to upgrade")
//                                                mViewBinding.llUrgentNotice.visibility = GONE
//                                            }
//                                        }
//                                    }
                                }
                            } else {
                                mViewBinding.llUrgentNotice.visibility = GONE
                            }
                        } ?: run {
                            mViewBinding.llUrgentNotice.visibility = GONE
                        }
                    }
                }

                Status.ERROR -> {
//                    mViewBinding.llUrgentNotice.visibility = GONE
                    Log.d("HomeFragment", "Urgent Notice: " + it.message)
                }
            }
        }
    }

    private fun displayNotice(
        model: UrgentNoticeUiModel,
        baseResponseUiModel: UrgentNoticeModelUiModel,
    ) {
        mViewModel.currentDateTime = LocalDateTime.now(ZoneId.of(Constants.VN_TZ))
        val start = Utils.converToNotificationDateTime(model.hyojiStart ?: "")
        val end = Utils.converToNotificationDateTime(model.hyojiEnd ?: "")
        if (start != null && end != null) {
            if (mViewModel.currentDateTime.isAfter(start) && mViewModel.currentDateTime.isBefore(
                    end
                )
            ) {
                mViewBinding.llUrgentNotice.visibility = VISIBLE
                if (baseResponseUiModel.aysy01.isNullOrEmpty()) {
                    mViewBinding.ctBgTitleUrgentNotice.backgroundTintList =
                        ColorStateList.valueOf(
                            Color.parseColor("#C12B2B")
                        )
                    mViewBinding.tvTitleUrgentNotice.setTextColor(Color.parseColor("#C12B2B"))
                    mViewBinding.tvTitleUrgentNotice.text = model.title
                    mViewBinding.tvContentUrgentNotice.text = model.info
                    mViewBinding.tvTitleCaptionNotice.text = model.caption
                } else {
                    val colorBg =
                        baseResponseUiModel.aysy01.firstOrNull { elem -> elem?.sys01keycode == "0009" }?.sys01value
                    val colorTitleBg =
                        baseResponseUiModel.aysy01.firstOrNull { elem -> elem?.sys01keycode == "0010" }?.sys01value
                    val titleColor =
                        baseResponseUiModel.aysy01.firstOrNull { elem -> elem?.sys01keycode == "0011" }?.sys01value

                    try {
                        val color = changeRGB(colorTitleBg)
                        mViewBinding.tvTitleCaptionNotice.setTextColor(color)
                        // color is a valid color
                    } catch (ex: IllegalArgumentException) {
                        // This color string is not valid
                        Log.d("Urgent-Notice", "captionColor not valid")
                    }
                    try {
                        val color = changeRGB(colorBg)
                        mViewBinding.ctBgTitleUrgentNotice.backgroundTintList =
                            ColorStateList.valueOf(color)
                        // color is a valid color
                    } catch (ex: IllegalArgumentException) {
                        // This color string is not valid
                        Log.d("Urgent-Notice", "captionBgColor not valid")
                        mViewBinding.ctBgTitleUrgentNotice.backgroundTintList =
                            ColorStateList.valueOf(
                                Color.parseColor("#C12B2B")
                            )
                    }
                    try {
                        val color = changeRGB(titleColor)
                        mViewBinding.tvTitleUrgentNotice.setTextColor(color)
                        // color is a valid color
                    } catch (ex: IllegalArgumentException) {
                        // This color string is not valid
                        Log.d("Urgent-Notice", "titleColor not valid")
                    }
                    mViewBinding.tvTitleUrgentNotice.text = model.title
                    mViewBinding.tvContentUrgentNotice.text = model.info
                    mViewBinding.tvTitleCaptionNotice.text = model.caption
                }
            } else {
                mViewBinding.llUrgentNotice.visibility = GONE
            }
        } else {
            mViewBinding.llUrgentNotice.visibility = GONE
        }
    }

    private fun checkDayOfWeekType(key: String): DayOfWeekType {
        val unFormattedDate = LocalDate.parse(mViewModel.dateMap[key], DateTimeFormatter.ofPattern("yyyyMMdd"))
        return when (unFormattedDate.dayOfWeek) {
            DayOfWeek.SATURDAY -> DayOfWeekType.Sat
            DayOfWeek.SUNDAY -> DayOfWeekType.Sun
            else -> DayOfWeekType.Holiday
        }
    }

    private fun checkPlaceColor(key: String): String? {
        return mViewModel.placeMap[key]
    }

    private fun hideCurrentRace(shouldHide: Boolean) {
        mViewBinding.clPlace.visibility = if (shouldHide) GONE else VISIBLE
        mViewBinding.clDate.visibility = if (shouldHide) GONE else VISIBLE
        mViewBinding.spacerCurrentRace.visibility = if (shouldHide) GONE else VISIBLE
        mViewBinding.recyclerViewOnGoingRace.visibility = if (shouldHide) GONE else VISIBLE
    }

    private fun checkShouldUpdate() {
        if (mViewModel.currentDateTime.hour >= 19 && mainActivityViewModel.prevDateTime.hour < 19 && mViewModel.currentDateTime.dayOfYear == mainActivityViewModel.prevDateTime.dayOfYear) mainActivityViewModel.shouldChangeDate =
            true
    }

    private fun changeRGB(color: String?): Int {
        val r = Integer.parseInt(color?.subSequence(0, 3).toString())
        val g = Integer.parseInt(color?.subSequence(3, 6).toString())
        val b = Integer.parseInt(color?.subSequence(6, 9).toString())
        return Color.rgb(r, g, b)
    }

    private fun refreshData() {
        mViewModel.currentDateTime = LocalDateTime.now(ZoneId.of(Constants.VN_TZ))
//            mViewModel.clearData()
//        checkShouldUpdate()
        setUpData()
    }

    private fun getLatestEventDate() {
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
                                        Log.i(TAG, "${Constants.WIN5}$cname")
                                        mViewBinding.btWin5.setOnClickListener {
                                            Utils.logEventAF(mContext, Constants.AF_WIN5)
                                            findNavController().navigateSafely(
                                                HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                                                    link = "${Constants.WIN5}$cname",
                                                    shouldUsePost = true
                                                )
                                            )
                                        }
                                    }
                                } catch (ex: Exception) {
                                    Log.e(TAG, ex.stackTraceToString())
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun skipLoginUmaca() {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            mViewModel.getUmaca(Utils.getUserId(mContext))?.let {
                when (it.isSelected) {
                    // if selected -> skip login
                    true -> try {
                        val htmlJob = async(SupervisorJob() + Dispatchers.IO) {
                            URL(Constants.UMACA_LOGIN).readText(
                                Charset.forName(
                                    "euc-jp"
                                )
                            )
                        }
                        htmlJob.await().apply {
                            val idx = this.indexOf("NAME=uh VALUE=\"")
                            if (idx != -1) processUh(it, this, idx)
                            else startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.UMACA_LOGIN)))
                        }
                    } catch (ex: Exception) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                mContext,
                                getString(R.string.connection_error),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        Log.e(TAG, ex.stackTraceToString())
                    }

                    // not selected -> go to umaca list page
                    false -> withContext(Dispatchers.Main) {
                        findNavController().navigateSafely(MainNavDirections.actionGlobalUmacaInfoFragment())
                    }
                }
            } ?: run {
                // no umaca info saved on device -> navigate to register page
                withContext(Dispatchers.Main) {
                    findNavController().navigateSafely(MainNavDirections.actionGlobalUmacaRegisterFragment(UmacaAction.REGISTER))
                }
            }
        }
    }

    private fun processUh(umacaUiModel: UmacaUiModel, htmlText: String, uhIdx: Int) {
        var idx = uhIdx + "NAME=uh VALUE=\"".length
        val uh = StringBuilder()
        while (htmlText[idx] != '\"') {
            uh.append(htmlText[idx])
            idx++
        }
        val g = "780"
        val uu = "${umacaUiModel.accountNo}${umacaUiModel.birthday}${umacaUiModel.pin}"
        val ulf = "1"
        "${BuildConfig.UMACA_SKIP_LOGIN}?$uh&$g&$uu&$ulf".apply {
            Log.d(TAG, this)
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(this)))
        }
    }

    private fun checkPriority() {
        val userId = Utils.getUserId(mContext)
        val priority =
            SharedPrefUtils.getIntData(mContext, SharedPrefUtils.PRIORITY_SETTINGS + userId)
        if (mViewModel.placeMap.keys.isEmpty() || mViewModel.placeMap.keys.size == 1) Unit
        else {
            try {
                val color = if (priority == 2) "C" else if (priority == 1) "B" else "A"
                val currentDateData =
                    mViewModel.currentRaceListData.filter { elem -> elem.date == mViewModel.dateList[mViewModel.dateClickedIdx] }
                val placeToClick = currentDateData.firstOrNull { elem -> elem.coller == color }
                val idxToClick = currentDateData.indexOf(placeToClick)
                mViewModel.shouldCheckPriority = false
                mViewModel.tvPlaceList[idxToClick].performClick()
                mViewModel.placeClickedIdx = idxToClick
            } catch (ex: Exception) {
                mViewModel.placeClickedIdx = 0
                mViewModel.tvPlaceList[mViewModel.placeClickedIdx].performClick()
                Log.e(TAG, ex.stackTraceToString())
            }
        }
    }

    override fun onItemClick(position: Int) {
        if(position % 2 == 0){
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                Constants.RULES))
        }else{
            findNavController().navigateSafely(HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                Constants.DISORDER))
        }
    }
}