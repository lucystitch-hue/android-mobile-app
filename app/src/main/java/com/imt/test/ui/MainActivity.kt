/*
* Date: March 7, 2024
* Description: Remove Encryption
* */
package com.imt.test.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.Intent.ACTION_VIEW
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.app.ActivityCompat
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import com.appsflyer.AppsFlyerLib
import com.appsflyer.attribution.AppsFlyerRequestListener
import com.google.android.material.badge.ExperimentalBadgeUtils
import com.google.android.material.navigation.NavigationBarItemView
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.imt.test.BuildConfig
import com.imt.test.MainNavDirections
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.ui.BiometricPromptUtils
import com.imt.test.common.util.EncryptedSharedPrefUtil
import com.imt.test.common.util.Settings
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.UserType
import com.imt.test.common.util.Utils
import com.imt.test.common.util.blockUi
import com.imt.test.common.util.navigateSafely
import com.imt.test.common.util.topicMap
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.ActivityMainBinding
import com.imt.test.ui.authentication.AuthActivity
import com.imt.test.ui.favourite.list.FavouriteListFragment
import com.imt.test.ui.favourite.search.horse.FavouriteSearchResultFragment
import com.imt.test.ui.home.HomeFragment
import com.imt.test.ui.home.HomeFragmentDirections
import com.imt.test.ui.live.LiveFragment
import com.imt.test.ui.models.LoginInfo
import com.imt.test.ui.models.UmacaUiModel
import com.imt.test.ui.models.UserInfoDataUiModel
import com.imt.test.ui.models.UserInfoModel
import com.imt.test.ui.profile.ProfileFragment
import com.imt.test.ui.profile.ProfileFragmentDirections
import com.imt.test.ui.profile.biometric_setting.BiometricSettingFragment
import com.imt.test.ui.profile.change_infomation_user.InputChangeInformationUserFragment
import com.imt.test.ui.profile.ipat.NumberLinkFragment
import com.imt.test.ui.profile.notification.NotificationDetailFragmentDirections
import com.imt.test.ui.profile.notification.NotificationsFragmentDirections
import com.imt.test.ui.profile.register_member.RegisterMemberFragment
import com.imt.test.ui.profile.security_settings.SecuritySettingsFragment
import com.imt.test.ui.profile.settings.SettingsFragment
import com.imt.test.ui.profile.umaca.UmacaInfoFragment
import com.imt.test.ui.profile.umaca.UmacaRegisterFragment
import com.imt.test.ui.skip_login.SkipLoginDialogFragment
import com.imt.test.ui.skip_login.SkipLoginInterface
import com.imt.test.ui.ticketMemorial.detailBettingTicket.DetailBettingTicketFragment
import com.imt.test.ui.ticketMemorial.listBettingTicketMemorial.ListBettingTicketMemorialFragment
import com.imt.test.ui.userGuide.LinkNumberDialog
import com.imt.test.ui.userGuide.TicketNotOnSaleDialog
import com.imt.test.ui.userGuide.UnderAgeDialogFragment
import com.imt.test.ui.userGuide.UserGuidePopupWindow
import com.imt.test.ui.version_upgrade.ComparableVersion
import com.imt.test.ui.version_upgrade.VersionUpgradeDialogFragment
import com.imt.test.ui.voting_online.AlertReloginDialog
import com.imt.test.ui.voting_online.VotingOnlineFragment
import com.imt.test.ui.webView.GeckoViewFragment
import com.imt.test.ui.webView.WebViewFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL
import java.nio.charset.Charset
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.time.LocalDate
import java.time.ZoneId
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.set

@AndroidEntryPoint
class MainActivity : AppCompatActivity(), SkipLoginInterface {
    private val TAG = "MainActivity"
    lateinit var mViewBinding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var anim: Animation
    private val mViewModel by lazy {
        ViewModelProvider(this)[MainActivityViewModel::class.java]
    }
    private var checkingVersion = false
    private var navWithNoti = false
    private var isInPipMode = false
    private var isVotingOnlineScreen = false

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mViewBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(mViewBinding.root)

        AppsFlyerLib.getInstance().setCustomerUserId(Utils.getUserId(this))
        AppsFlyerLib.getInstance().start(this, BuildConfig.APPSFLYER_KEY, object : AppsFlyerRequestListener {
            override fun onSuccess() {
                Log.d(TAG, "Launch sent successfully")
            }

            override fun onError(errorCode: Int, errorDesc: String) {
                Log.d(
                    TAG,
                    "Launch failed to be sent:\n" + "Error code: " + errorCode + "\n" + "Error description: " + errorDesc
                )
            }
        })

        if (Build.VERSION.SDK_INT > 32) {
            if (ActivityCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0
                )
            }
        }
        setUpNavigation()

        anim = AnimationUtils.loadAnimation(this, R.anim.left_right)

        val badge = mViewBinding.bottomNavigationView.getOrCreateBadge(
            mViewBinding.bottomNavigationView.menu.getItem(
                4
            ).itemId
        )
        badge.apply {
            number = 0
            badgeTextColor = resources.getColor(R.color.badge_red_notif, null)
            backgroundColor = resources.getColor(R.color.badge_red_notif, null)
        }
        mViewModel.showBadge.observe(this) {
            badge.isVisible = it
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                var navHostFragmentIdx = 0
                val fragmentList = supportFragmentManager.fragments
                fragmentList.forEach { elem ->
                    if (elem is NavHostFragment) {
                        navHostFragmentIdx = fragmentList.indexOf(elem)
                    }
                }
                val fragment = supportFragmentManager.fragments[navHostFragmentIdx].childFragmentManager.fragments[0]
                if (fragment is HomeFragment) {
//                    SharedPrefUtils.saveData(this@MainActivity, SharedPrefUtils.IS_LOGGED_IN, false)
//                    val intent = Intent(this@MainActivity, AuthActivity::class.java)
//                    startActivity(intent)
                    finishAffinity()
//                    finish()
                } else if (fragment is WebViewFragment) {
                    if (fragment.getUrl() == Constants.KEIBA_CATALOGUE || fragment.getUrl() == Constants.VOTE_REF) navController.popBackStack()
                    else {
                        if (fragment.isLoading) Unit
                        else {
                            if (fragment.getWebView().canGoBack()) {
                                fragment.getWebView().goBack()
                            } else {
                                Utils.showSystemUI(this@MainActivity)
                                navController.popBackStack()
                            }
                        }
                    }
                } else if (fragment is GeckoViewFragment) {
                    if (fragment.canGoBack()) fragment.getGeckoSession()?.goBack()
                    else {
                        Utils.showSystemUI(this@MainActivity)
                        navController.popBackStack()
                    }
                } else if (fragment is LiveFragment) {
                    Utils.showSystemUI(this@MainActivity)
                    navController.popBackStack()
                } else if (fragment is UmacaRegisterFragment || fragment is UmacaInfoFragment || fragment is NumberLinkFragment || fragment is RegisterMemberFragment || fragment is InputChangeInformationUserFragment || fragment is SettingsFragment || fragment is DetailBettingTicketFragment || fragment is SecuritySettingsFragment || fragment is BiometricSettingFragment || fragment is FavouriteSearchResultFragment) {
                    if ((fragment as BaseFragment<*, *>).isLoading) Unit
                    else navController.popBackStack()
                } else if (fragment is ListBettingTicketMemorialFragment) {
                    if (fragment.isLoading) Unit
                    else {
                        if (!fragment.isExpanded) navController.popBackStack()
                        else fragment.resetExpansion()
                    }
                } else if (fragment is FavouriteListFragment) {
                    if (fragment.isLoading) Unit
                    else {
                        if (!fragment.isExpanded) navController.popBackStack()
                        else fragment.resetExpansion()
                    }
                } else if (fragment is VotingOnlineFragment) {
                    if (fragment.getWebView().canGoBack()) fragment.getWebView().goBack()
                    else navController.popBackStack(R.id.homeFragment, false)
                } else navController.popBackStack()
            }
        })

//        getUnreadNotiCountPeriodically()
        LocalBroadcastManager.getInstance(this)
            .registerReceiver(broadcastReceiver, IntentFilter(Constants.ACTION_UPDATE_NOTI_COUNT))

        checkShouldShowGuide()

        //todo hardcode navigate to NewVotingFragment, Do not merge to release branch
        mViewBinding.iv70thAnni.setOnClickListener {
            navController.navigateSafely(
                MainNavDirections.actionGlobalVotingOnlineFragment())
        }
    }

    override fun onStart() {
        super.onStart()
        Log.i(TAG, "onStart")
//        checkKeepLogin()

//        getLatestUserInfo(true)
        processPushNotificationIfAny(intent)
//        checkChangeEmail(intent)
        updateLatestLoginValue()
        if (!checkingVersion) checkVersion()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        Log.i(TAG, "onNewIntent")
        setIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        Log.i(TAG, "onResume")
        intent?.let {
            processPushNotificationIfAny(it)
            checkChangeEmail(it)
        }
    }

    private fun processPushNotificationIfAny(intent: Intent) {
        val type = intent.getStringExtra(Constants.TYPE) ?: "-1"
        val messageCode = intent.getStringExtra(Constants.MESSAGE_CODE)
        val category = intent.getStringExtra(Constants.CATEGORY) ?: "-1"
        val url = intent.getStringExtra(Constants.URL)
        Log.i(TAG, "type $type, messageCode $messageCode, category $category, url $url")

        val typeParsed = try {
            type.toInt()
        } catch (ex: Exception) {
            Log.e(TAG, ex.toString())
            -1
        }
        // 1: Automatic
        if (typeParsed == Constants.NotificationType.Automatic.value) {
            navWithNoti = true
            navController.apply {
                popBackStack(R.id.homeFragment, false)
                when (category) {
                    "50", "51", "52", "53", "54", "61", "64" -> {
                        if (!url.isNullOrEmpty()) navigate(
                            HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                                url, shouldUsePost = true
                            )
                        )
                    }

                    "62", "63" -> {
                        if (!url.isNullOrEmpty()) navigate(
                            HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                                url
                            )
                        )
                    }

                    else -> navigate(
                        HomeFragmentDirections.actionHomeFragmentToWebViewFragment(
                            Constants.CONDITIONS, shouldUsePost = true
                        )
                    )
                }
                intent.replaceExtras(null)
            }
        }
        // 0: Manual
        else if (typeParsed == Constants.NotificationType.Manual.value) {
            navWithNoti = true
            navController.popBackStack(R.id.homeFragment, false)
            if (!url.isNullOrEmpty()) {
                navController.apply {
                    navigate(HomeFragmentDirections.actionHomeFragmentToProfileFragment())
                    navigate(ProfileFragmentDirections.goToNoti())
                    navigate(
                        NotificationsFragmentDirections.notificationsFragmentToNotificationDetailFragment(
                            messageCode ?: ""
                        )
                    )
                    navigate(
                        NotificationDetailFragmentDirections.actionNotificationDetailFragmentToWebViewFragment(
                            link = url, messageCode = messageCode
                        )
                    )
                }
            } else {
                navController.apply {
                    navigate(HomeFragmentDirections.actionHomeFragmentToProfileFragment())
                    navigate(ProfileFragmentDirections.goToNoti())
                }
            }
            intent.replaceExtras(null)
        }
    }

    private fun getLatestUserInfo(shouldSubTopic: Boolean) {
        val userId = Utils.getUserId(this)
        mViewModel.getUserInfoLoggedIn(userId).observe(this) { resource ->
            when (resource.status) {
                Status.LOADING -> Log.d(TAG, "getting user info")
                Status.SUCCESS -> resource.data?.let { response ->
                    when (response.success) {
                        false -> response.message?.let {
                            Toast.makeText(this, response.message, Toast.LENGTH_SHORT).show()
                        }

                        true -> {
                            response.data?.run {
                                SharedPrefUtils.saveData(
                                    this@MainActivity, SharedPrefUtils.USER_INFO_LOGGED_IN, Gson().toJson(this)
                                )
                            }
                        }
                    }
                    if (shouldSubTopic) checkSubTopic()
                }

                Status.ERROR -> {
//                    Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                    if (shouldSubTopic) checkSubTopic()
                }
            }

        }
    }


    @OptIn(ExperimentalBadgeUtils::class)
    @SuppressLint("UseCompatLoadingForDrawables")
    private fun setUpNavigation() {
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.navController) as NavHostFragment
        navController = navHostFragment.navController
        appBarConfiguration = AppBarConfiguration(navController.graph)
        mViewBinding.toolbar.setupWithNavController(navController, appBarConfiguration)
        mViewBinding.bottomNavigationView.setupWithNavController(navController)
        // icon size
        mViewBinding.bottomNavigationView.menu.getItem(2).apply {
            val itemView = mViewBinding.bottomNavigationView.findViewById<NavigationBarItemView>(this.itemId)
            val iconView = itemView.findViewById<View>(com.google.android.material.R.id.navigation_bar_item_icon_view)
            val iconViewParams: FrameLayout.LayoutParams = iconView.layoutParams as FrameLayout.LayoutParams
            iconViewParams.width =
                TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 28f, resources.displayMetrics).toInt()
            iconViewParams.height =
                TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 28f, resources.displayMetrics).toInt()
            iconViewParams.bottomMargin =
                TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 4f, resources.displayMetrics).toInt()
            iconView.layoutParams = iconViewParams
        }


        navController.addOnDestinationChangedListener { _, destination, _ ->
            getUnreadNotiCount()

            when (destination.id) {
                R.id.homeFragment -> mViewBinding.toolbar.navigationIcon = null
                R.id.profileFragment -> {
                    mViewBinding.toolbar.navigationIcon = AppCompatResources.getDrawable(this, R.drawable.ic_back)
                    getLatestUserInfo(false)
                }

                R.id.trainingOrRaceFragment -> {
                    mViewBinding.toolbar.navigationIcon = AppCompatResources.getDrawable(this, R.drawable.ic_back)
                    Utils.logEventAF(this, Constants.AF_TRAINING_RACE_TAB)
                }

                R.id.raceLiveFragment -> {
                    mViewBinding.toolbar.navigationIcon = AppCompatResources.getDrawable(this, R.drawable.ic_back)
                    Utils.logEventAF(this, Constants.AF_LIVE_TAB)
                }

                R.id.votingOnlineFragment -> {
                    mViewBinding.toolbar.navigationIcon = AppCompatResources.getDrawable(this, R.drawable.ic_back)
                    isVotingOnlineScreen = true
                }

                else -> mViewBinding.toolbar.navigationIcon =
                    AppCompatResources.getDrawable(this, R.drawable.ic_back)
            }
        }
        mViewBinding.bottomNavigationView.setOnItemReselectedListener { item ->
            if (item.itemId == R.id.votingOnlineFragment) {
                blockUi(true)
                BiometricPromptUtils.checkBiometricAuthentication(activity = this@MainActivity, processSuccess = {
                    Utils.logEventAF(this, Constants.AF_ONLINE_VOTING_BTN)
                    checkBirthday()
                }, cancel = { blockUi(false)})
            } else {
                handleOnBottomMenuItemReselectGeneralCase(item)
            }
        }

        mViewBinding.bottomNavigationView.setOnItemSelectedListener { item ->
            if (item.itemId == R.id.votingOnlineFragment) {
                blockUi(true)
                BiometricPromptUtils.checkBiometricAuthentication(activity = this@MainActivity, processSuccess = {
                    Utils.logEventAF(this, Constants.AF_ONLINE_VOTING_BTN)
                    checkBirthday()
                },cancel = { blockUi(false)})
                false
            } else if (item.itemId == R.id.homeFragment) {
                val result = NavigationUI.onNavDestinationSelected(item, navController)
                if (!result && navWithNoti) {
                    navWithNoti = false
                    navController.popBackStack(R.id.homeFragment, false).apply {
                        try {
                            (supportFragmentManager.fragments.first()?.childFragmentManager?.fragments?.get(0) as HomeFragment).mViewBinding.svHome.scrollTo(
                                0, 0
                            )
                        } catch (ex: Exception) {
                            Log.e(TAG, ex.stackTraceToString())
                        }
                    }
                } else if(!result && isVotingOnlineScreen){
                    isVotingOnlineScreen = false
                    navController.popBackStack(R.id.homeFragment, false)
                }
                true
            } else {
                handleOnBottomMenuItemSelectGeneralCase(item)
                true
            }
        }

        mViewBinding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        return false
    }

    private fun handleOnBottomMenuItemSelectGeneralCase(item: MenuItem) {
        NavigationUI.onNavDestinationSelected(item, navController)
//                if (item.itemId != R.id.homeFragment) navController.popBackStack()
//                navController.popBackStack(item.itemId, false)
        try {
            val fragment = supportFragmentManager.fragments.first()?.childFragmentManager?.fragments?.get(0)
            if (fragment?.id != item.itemId && item.itemId != R.id.homeFragment) navController.popBackStack(
                item.itemId, false
            )
            if (fragment is HomeFragment) {
                fragment.mViewBinding.svHome.smoothScrollTo(0, 0)
                Log.i(TAG, "Selected refresh")
            }
        } catch (_: Exception) {
        }
    }

    private fun handleOnBottomMenuItemReselectGeneralCase(item: MenuItem) {
        val fragment = supportFragmentManager.fragments.first()?.childFragmentManager?.fragments?.get(0)
        if (fragment?.id != item.itemId) navController.popBackStack(item.itemId, false)
        if (fragment is HomeFragment) {
            fragment.mViewBinding.svHome.smoothScrollTo(0, 0)
            Log.i(TAG, "Reselected refresh")
            try {
                fragment.setUpData()
            } catch (ex: Exception) {
                Log.e(TAG, ex.stackTraceToString())
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }

    fun showLinkNumberDialog() {
        val linkNumberDialog = LinkNumberDialog()
        linkNumberDialog.isCancelable = false
        linkNumberDialog.show(supportFragmentManager, "null")
    }


    private fun checkBirthday() {
        if (Utils.isUserUnderage(this)) showUnderAgeDialog()
        else skipLoginExternalBrowser()
    }

    private fun showUnderAgeDialog() {
        UnderAgeDialogFragment().apply {
//            isCancelable = false
            show(supportFragmentManager, null)
        }
        blockUi(false)
    }

    private fun skipLoginExternalBrowser() {
        lifecycleScope.launch {
            val userInfo = Utils.getCurrentIpatSkipLoggin(this@MainActivity)
            val umacaInfo = withContext(Dispatchers.IO) {
                mViewModel.getUmaca(Utils.getUserId(this@MainActivity))
            }
            if (userInfo != null && userInfo.siteUserId.isNotEmpty()) {
                if (umacaInfo == null || !umacaInfo.isSelected) {
                    try {
                        val supervisorJob = SupervisorJob()
                        when (userInfo.siteUserId.startsWith("20")) {
                            // DIRECT
                            true -> {
                                val htmlJob = async(supervisorJob + Dispatchers.IO) {
                                    URL(Constants.DIRECT_TEST).readText(
                                        Charset.forName(
                                            "euc-jp"
                                        )
                                    )
                                }
                                val htmlText = htmlJob.await()
                                val uhIdx = htmlText.indexOf("NAME=uh VALUE=\"")
                                // NOT VOTING TIME
                                if (uhIdx == -1) startActivity(
                                    Intent(
                                        ACTION_VIEW, Uri.parse(Constants.DIRECT_TEST)
                                    )
                                )
                                // VOTING TIME
                                else {
                                    processUh(htmlText, uhIdx, Constants.SKIP_LOGIN_DIRECT, userInfo)
                                }
                            }
                            // IPAT or N-IPAT
                            else -> {
                                val htmlJob = async(supervisorJob + Dispatchers.IO) {
                                    URL(Constants.IPAT).readText(
                                        Charset.forName("euc-jp")
                                    )
                                }
                                val htmlText = htmlJob.await()
                                val uhIdx = htmlText.indexOf("NAME=uh VALUE=\"")
                                // NOT VOTING TIME
                                if (uhIdx == -1) {
                                    val htmlLocalJob = async(supervisorJob + Dispatchers.IO) {
                                        URL(Constants.LOCAL_IPAT).readText(Charset.forName("euc-jp"))
                                    }
                                    val htmlTextLocal = htmlLocalJob.await()
                                    val uhIdxLocal = htmlTextLocal.indexOf("NAME=uh VALUE=\"")
                                    if (uhIdxLocal == -1)
                                    // NOT VOTING TIME (LOCAL)
//                                        startActivity(
//                                            Intent(
//                                                ACTION_VIEW, Uri.parse(Constants.IPAT)
//                                            )
//                                        )
                                    //Show dialog Ticket not on sale this time
                                        TicketNotOnSaleDialog().show(supportFragmentManager, null)
                                    // VOTING TIME (LOCAL)
                                    else userInfo.let {
                                        processUh(
                                            htmlTextLocal, uhIdxLocal, Constants.SKIP_LOGIN_LOCAL_IPAT, it
                                        )
                                    }
                                }
                                // VOTING TIME
                                else {
//                                    processUh(
//                                        htmlText, uhIdx, Constants.SKIP_LOGIN_IPAT, userInfo
//                                    )
                                    //navigate to voting online
                                    navigateToVotingOnline()
                                }
                            }
                        }
                    } catch (ex: Exception) {
                        Toast.makeText(
                            this@MainActivity, getString(R.string.connection_error), Toast.LENGTH_SHORT
                        ).show()
                        Log.e("Skip Login", ex.toString())
                    }
                } else {
                    SkipLoginDialogFragment.newInstance(
                        ipatNo = userInfo.siteUserId, ipatPars = userInfo.parsNo, ipatPass = userInfo.pinCode,
                        umacaNo = umacaInfo.accountNo, umacaDob = umacaInfo.birthday, umacaPass = umacaInfo.pin
                    ).show(supportFragmentManager, null)
                }
            } else {
                if (umacaInfo == null || !umacaInfo.isSelected) showLinkNumberDialog()
                else {
                    try {
                        val htmlJob = async(SupervisorJob() + Dispatchers.IO) {
                            URL(Constants.UMACA_LOGIN).readText(
                                Charset.forName(
                                    "euc-jp"
                                )
                            )
                        }
                        htmlJob.await().apply {
                            val idx = this.indexOf("NAME=uh VALUE=\"")
                            if (idx != -1) processUhUmaca(umacaInfo, this, idx)
                            else startActivity(Intent(ACTION_VIEW, Uri.parse(Constants.UMACA_LOGIN)))
                        }
                    } catch (ex: Exception) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                this@MainActivity,
                                getString(R.string.connection_error),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        Log.e(TAG, ex.stackTraceToString())
                    }
                }
            }
            blockUi(false)
        }
    }

    private fun processUh(htmlText: String, uhIdx: Int, url: String, userInfo: UserInfoModel) {
        var idx = uhIdx + "NAME=uh VALUE=\"".length
        val uh = StringBuilder()
        while (htmlText[idx] != '\"') {
            uh.append(htmlText[idx])
            idx++
        }
        Log.i("Skip Login", "uh = $uh")
        val g = "730"
        val i = userInfo.siteUserId
        val p = userInfo.pinCode
        val r = userInfo.parsNo
        val lf = "1"
        // uh + g + ipr + p + r + lf
        "$url$uh&$g&$i$p$r&$i&$p&$r&$lf".apply {
            Log.d(TAG, this)
            startActivity(Intent(ACTION_VIEW, Uri.parse(this)))
        }
    }

    private fun processUhUmaca(umacaUiModel: UmacaUiModel, htmlText: String, uhIdx: Int) {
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
            startActivity(Intent(ACTION_VIEW, Uri.parse(this)))
        }
    }

    private fun getUnreadNotiCount() {
        val userId = Utils.getUserId(this)
        mViewModel.getCountNotification(userId).observe(this@MainActivity) {
            when (it.status) {
                Status.LOADING -> {}
                Status.SUCCESS -> {
                    it.data?.let { baseResponseUiModel ->
                        when (baseResponseUiModel.success) {
                            true -> {
                                val count = baseResponseUiModel.data?.count
                                if (count != 0 && count != null) {
                                    mViewModel.setShowBadge(true)
                                    try {
                                        val fragment =
                                            supportFragmentManager.fragments.first()?.childFragmentManager?.fragments?.get(
                                                0
                                            )
                                        if (fragment is ProfileFragment) {
                                            fragment.mViewBinding.tvNumNotificationUnread.visibility = View.VISIBLE
                                            fragment.mViewBinding.tvNumNotificationUnread.text = count.toString()
                                        } else {
                                        }
                                    } catch (ex: Exception) {
                                        Log.e(TAG, ex.toString())
                                    }
                                } else {
                                    mViewModel.setShowBadge(false)
                                    try {
                                        val fragment =
                                            supportFragmentManager.fragments.first()?.childFragmentManager?.fragments?.get(
                                                0
                                            )
                                        if (fragment is ProfileFragment) {
                                            fragment.mViewBinding.tvNumNotificationUnread.visibility = View.GONE
                                        } else {
                                        }
                                    } catch (ex: Exception) {
                                        Log.e(TAG, ex.toString())
                                    }

                                }
                            }

                            false -> {}
                        }
                    }
                }

                Status.ERROR -> {
//                                Toast.makeText(mContext, it.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun getUnreadNotiCountPeriodically() {
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    getUnreadNotiCount()
                    delay(2 * 30000L)
                }
            }
        }
    }

    private fun checkSubTopic() {
        val userId = Utils.getUserId(this)
        FirebaseMessaging.getInstance().subscribeToTopic(userId.trim()).addOnCompleteListener {
            if (!it.isSuccessful) {
                Log.d(TAG, "$userId sub failed")
                return@addOnCompleteListener
            }
            Log.d(TAG, "$userId sub success")
        }
        val userKbn = try {
            Gson().fromJson(
                SharedPrefUtils.getStringData(this, SharedPrefUtils.USER_INFO_LOGGED_IN),
                UserInfoDataUiModel::class.java
            ).userKbn
        } catch (_: Exception) {
            ""
        }
        if (userKbn == UserType.TEST.type) FirebaseMessaging.getInstance()
            .subscribeToTopic(Constants.TEST_USER_TOPIC)
            .addOnCompleteListener {
                if (!it.isSuccessful) {
                    Log.d(TAG, "${Constants.TEST_USER_TOPIC}: Subscribe failed")
                    return@addOnCompleteListener
                }
                Log.d(TAG, "${Constants.TEST_USER_TOPIC}: Subscribe Success")

            }
        else if (userKbn == UserType.REGULAR.type) {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(Constants.TEST_USER_TOPIC).addOnCompleteListener {
                if (!it.isSuccessful) {
                    Log.d(TAG, "${Constants.TEST_USER_TOPIC}: Unsubscribe failed")
                    return@addOnCompleteListener
                }
                Log.d(TAG, "${Constants.TEST_USER_TOPIC}: Unsubscribe success")
            }
            topicMap.forEach { (_, value) ->
                FirebaseMessaging.getInstance().unsubscribeFromTopic(value + "TEST").addOnCompleteListener {
                    if (!it.isSuccessful) {
                        Log.d(TAG, "${value + "TEST"}: Unsubscribe failed")
                        return@addOnCompleteListener
                    }
                    Log.d(TAG, "${value + "TEST"}: Unsubscribe success")
                }
            }
        }

        FirebaseMessaging.getInstance().subscribeToTopic(Constants.EMERGENCY_TOPIC).addOnCompleteListener {
            if (!it.isSuccessful) {
                Log.d(TAG, "${Constants.EMERGENCY_TOPIC}: Subscribe failed")
                return@addOnCompleteListener
            }
            Log.d(TAG, "${Constants.EMERGENCY_TOPIC}: Subscribe success")
        }
        mViewModel.getNotificationSettings(userId).observe(this) { resource ->
            when (resource.status) {
                Status.LOADING -> {}
                Status.ERROR -> Log.e(TAG, resource.message.toString())
                Status.SUCCESS -> {
                    resource.data?.let { response ->
                        when (response.success) {
                            false -> response.message?.let {
                                Toast.makeText(this, response.message, Toast.LENGTH_SHORT).show()
                            }

                            true -> {
                                response.data?.run {
                                    mViewModel.settingsMap[Settings.TORIKESHI.optionName] = this.torikeshi ?: "0"
                                    mViewModel.settingsMap[Settings.JOGAI.optionName] = this.jogai ?: "0"
                                    mViewModel.settingsMap[Settings.KISYU.optionName] = this.kisyu ?: "0"
                                    mViewModel.settingsMap[Settings.JIKOKU.optionName] = this.jikoku ?: "0"
                                    mViewModel.settingsMap[Settings.BABA.optionName] = this.baba ?: "0"
                                    mViewModel.settingsMap[Settings.WEATHER.optionName] = this.weather ?: "0"
                                    mViewModel.settingsMap[Settings.UMAWEIGHT.optionName] = this.umaWeight ?: "0"
                                    mViewModel.settingsMap[Settings.HARAI.optionName] = this.harai ?: "0"
                                    mViewModel.settingsMap[Settings.UTOKUBETSU.optionName] = this.utokubetsu ?: "0"
                                    mViewModel.settingsMap[Settings.MOKUDEN.optionName] = this.mokuden ?: "0"
                                    mViewModel.settingsMap[Settings.YOKUDEN.optionName] = this.yokuden ?: "0"
                                    mViewModel.settingsMap[Settings.THISWEEK.optionName] = this.thisWeek ?: "0"
                                    mViewModel.settingsMap[Settings.NEWS.optionName] = this.news ?: "0"
                                    mViewModel.settingsMap[Settings.FAVTOKUBETSU.optionName] =
                                        this.favTokubetsu ?: "0"
                                    mViewModel.settingsMap[Settings.FAVYOKUDEN.optionName] = this.favYokuden ?: "0"
                                    mViewModel.settingsMap[Settings.FAVHARAI.optionName] = this.favHarai ?: "0"
                                    mViewModel.settingsMap[Settings.FAVJOC.optionName] = this.favJoc ?: "0"
                                    mViewModel.settingsMap.forEach { (key, value) ->
                                        if (value == "0") FirebaseMessaging.getInstance().unsubscribeFromTopic(
                                            if (userKbn == UserType.TEST.type) {
                                                topicMap[key] + "TEST"
                                            } else {
                                                topicMap[key]
                                            } ?: ""
                                        ).addOnCompleteListener {
                                            if (!it.isSuccessful) {
                                                Log.d(
                                                    TAG, "${
                                                        if (userKbn == UserType.TEST.type) {
                                                            topicMap[key] + "TEST"
                                                        } else {
                                                            topicMap[key]
                                                        }
                                                    }: Unsubscribe failed"
                                                )
                                                return@addOnCompleteListener
                                            }
                                            Log.d(
                                                TAG, "${
                                                    if (userKbn == UserType.TEST.type) {
                                                        topicMap[key] + "TEST"
                                                    } else {
                                                        topicMap[key]
                                                    }
                                                }: Unsubscribe Success"
                                            )

                                        } else if (value == "1") FirebaseMessaging.getInstance().subscribeToTopic(
                                            if (userKbn == UserType.TEST.type) {
                                                topicMap[key] + "TEST"
                                            } else {
                                                topicMap[key]
                                            } ?: ""
                                        ).addOnCompleteListener {
                                            if (!it.isSuccessful) {
                                                Log.d(
                                                    TAG, "${
                                                        if (userKbn == UserType.TEST.type) {
                                                            topicMap[key] + "TEST"
                                                        } else {
                                                            topicMap[key]
                                                        }
                                                    }: Subscribe Failed"
                                                )
                                                return@addOnCompleteListener
                                            }
                                            Log.d(
                                                TAG, "${
                                                    if (userKbn == UserType.TEST.type) {
                                                        topicMap[key] + "TEST"
                                                    } else {
                                                        topicMap[key]
                                                    }
                                                }: Subscribe Success"
                                            )
                                        }
                                    }
                                    mViewModel.getJockeyList(userId).observe(this@MainActivity) {
                                        when (it.status) {
                                            Status.LOADING -> {}
                                            Status.ERROR -> Log.e(TAG, it.message.toString())
                                            Status.SUCCESS -> {
                                                it.data?.let { list ->
                                                    list.forEach { jockey ->
                                                        jockey.joccode?.let { jockeyId ->
                                                            "64${jockeyId.padStart(10, '0')}".apply {
                                                                if (this@run.favJoc == "1") Utils.subScribeToTopic(
                                                                    this,
                                                                    TAG
                                                                )
                                                                else Utils.unSubscribeFromTopic(this, TAG)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    mViewModel.getHorseList(userId).observe(this@MainActivity) {
                                        when (it.status) {
                                            Status.LOADING -> {}
                                            Status.ERROR -> Log.e(TAG, it.message.toString())
                                            Status.SUCCESS -> {
                                                it.data?.let { list ->
                                                    list.forEach { horse ->
                                                        horse.blr?.let { horseId ->
                                                            // FAVTOKUBETSU
                                                            "61$horseId".apply {
                                                                if (this@run.favTokubetsu == "1") Utils.subScribeToTopic(
                                                                    this,
                                                                    TAG
                                                                )
                                                                else Utils.unSubscribeFromTopic(this, TAG)
                                                            }

                                                            // FAVYOKUDEN
                                                            "62$horseId".apply {
                                                                if (this@run.favYokuden == "1") Utils.subScribeToTopic(
                                                                    this,
                                                                    TAG
                                                                )
                                                                else Utils.unSubscribeFromTopic(this, TAG)
                                                            }

                                                            // FAVHARAI
                                                            "63$horseId".apply {
                                                                if (this@run.favHarai == "1") Utils.subScribeToTopic(
                                                                    this,
                                                                    TAG
                                                                )
                                                                else Utils.unSubscribeFromTopic(this, TAG)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun checkKeepLogin() {
        val userId = Utils.getUserId(this)
        val email = Utils.getUserEmail(this)
        mViewModel.checkLogin(userId, email).observe(this) {
            when (it.status) {
                Status.LOADING -> Log.d(TAG, "checking keep login")
                Status.ERROR -> it.message?.let { msg ->
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                }

                Status.SUCCESS -> it.data?.let { response ->
                    SharedPrefUtils.saveData(this, SharedPrefUtils.IS_LOGGED_IN, response.success)
                    when (response.success) {
                        true -> {
                            response.data?.let {
                                SharedPrefUtils.saveData(
                                    this@MainActivity,
                                    SharedPrefUtils.USER_INFO_LOGGED_IN,
                                    Gson().toJson(response.data)
                                )
                            }
                            getLatestUserInfo(true)
                        }

                        false -> {
                            Log.d(TAG, "kicking")
                            SharedPrefUtils.saveData(
                                this@MainActivity, SharedPrefUtils.IS_LOGGED_IN, false
                            )
                            response.message?.let { msg ->
                                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                            }
                            if (userId == response.data?.userId) {
                                Utils.changeSavedInfo(
                                    this@MainActivity, true, response.data.email ?: ""
                                )
                            }
                            val intent = Intent(this, AuthActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                    }
                }
            }
        }
    }

    private fun checkChangeEmail(intent: Intent) {
        val url = intent.getStringExtra(Constants.URI_KEY)
        Log.i(TAG, "url = $url")
        if (url != null) {
            navController.popBackStack(R.id.homeFragment, false)
            if (BuildConfig.FLAVOR == Constants.DEV) {
                val trustAllCerts =
                    arrayOf<TrustManager>(@SuppressLint("CustomX509TrustManager") object : X509TrustManager {
                        override fun getAcceptedIssuers(): Array<X509Certificate>? {
                            return null
                        }

                        @SuppressLint("TrustAllX509TrustManager")
                        override fun checkClientTrusted(
                            certs: Array<X509Certificate>, authType: String
                        ) {
                        }

                        @SuppressLint("TrustAllX509TrustManager")
                        override fun checkServerTrusted(
                            certs: Array<X509Certificate>, authType: String
                        ) {
                        }
                    })
                try {
                    val sc = SSLContext.getInstance("SSL")
                    sc.init(null, trustAllCerts, SecureRandom())
                    HttpsURLConnection.setDefaultSSLSocketFactory(sc.socketFactory)
                } catch (_: java.lang.Exception) {
                }
            }
            mViewBinding.progressBarMain.isVisible = true
            lifecycleScope.launch(Dispatchers.IO) {
                withContext(Dispatchers.Main) {
                    supportFragmentManager.fragments.filterIsInstance<NavHostFragment>()
                        .firstOrNull()?.childFragmentManager?.fragments?.firstOrNull()?.let { frag ->
                            if (frag is HomeFragment) frag.mViewBinding.svHome.scrollTo(0, 0)
                        }
                }
                try {
                    val temp = URL(url).readText()
                    Log.d(TAG, temp)
                    withContext(Dispatchers.Main) {
                        val userId = Utils.getUserId(this@MainActivity)
                        val userEmail = Utils.getUserEmail(this@MainActivity)
                        mViewModel.checkLogin(userId, userEmail).observe(this@MainActivity) {
                            when (it.status) {
                                Status.LOADING -> {
                                    Log.d(TAG, "changing email")
                                }

                                Status.ERROR -> {
                                    mViewBinding.progressBarMain.isVisible = false
                                    intent.replaceExtras(null)
                                }

                                Status.SUCCESS -> {
                                    mViewBinding.progressBarMain.isVisible = false
                                    intent.replaceExtras(null)
                                    it.data?.let { response ->
                                        when (response.success) {
                                            // failed changing email
                                            true -> {
                                                Log.d(TAG, "failed changing email")
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "Failed to change email address.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                response.data?.let {
                                                    SharedPrefUtils.saveData(
                                                        this@MainActivity,
                                                        SharedPrefUtils.USER_INFO_LOGGED_IN,
                                                        Gson().toJson(response.data)
                                                    )
                                                }
                                                getLatestUserInfo(true)
                                            }
                                            // continue checking
                                            false -> {
                                                response.data?.let {
                                                    Log.d(TAG, "succeeded changing email")
                                                    Utils.changeSavedInfo(
                                                        this@MainActivity, true, response.data.email ?: ""
                                                    )
                                                    SharedPrefUtils.saveData(
                                                        this@MainActivity,
                                                        SharedPrefUtils.USER_INFO_LOGGED_IN,
                                                        Gson().toJson(response.data)
                                                    )
                                                    Toast.makeText(
                                                        this@MainActivity,
                                                        "Email address change completed.",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                    getLatestUserInfo(true)
                                                } ?: run {
                                                    Log.d(TAG, "kicking")
                                                    SharedPrefUtils.saveData(
                                                        this@MainActivity, SharedPrefUtils.IS_LOGGED_IN, false
                                                    )
                                                    response.message?.let { msg ->
                                                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT)
                                                            .show()
                                                    }
                                                    val newIntent =
                                                        Intent(this@MainActivity, AuthActivity::class.java)
                                                    startActivity(newIntent)
                                                    finish()
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@MainActivity, "Failed to change email address.", Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        } else checkKeepLogin()
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT in Build.VERSION_CODES.O..Build.VERSION_CODES.Q) {
            try {
                val fragment = supportFragmentManager.fragments.first()?.childFragmentManager?.fragments?.get(0)
                if ((fragment is GeckoViewFragment && fragment.getUrl().contains(Constants.STREAMING_SERVICE))) {
                    mViewModel.started.observe(this) { started ->
                        when (started) {
                            true -> {
                                fragment.mediaSession.play()
                                enterPictureInPictureMode(fragment.updatePictureInPictureParams(true))
                            }

                            false -> {
                                fragment.mediaSession.pause()
                                enterPictureInPictureMode(fragment.updatePictureInPictureParams(false))
                            }
                        }
                    }
                } else if (fragment is LiveFragment) {
                    mViewModel.started.observe(this) { started ->
                        when (started) {
                            true -> {
                                fragment.mediaSession.play()
                                setPictureInPictureParams(fragment.updatePictureInPictureParams(true))
                            }

                            false -> {
                                fragment.mediaSession.pause()
                                setPictureInPictureParams(fragment.updatePictureInPictureParams(false))
                            }
                        }
                    }
                }
            } catch (ex: Exception) {
                Log.e(TAG, ex.toString())
            }
        } else {
            // Not supported below android O
        }
    }

    private val broadcastReceiver = object : BroadcastReceiver() {

        // Called when an item is clicked.
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null || intent.action != Constants.ACTION_UPDATE_NOTI_COUNT) {
                return
            }

            val value = intent.getIntExtra(Constants.NOTI_COUNT_KEY, -1)
            if (value != -1 && value != 0) {
                mViewModel.setShowBadge(true)
                try {
                    val fragment = supportFragmentManager.fragments.first()?.childFragmentManager?.fragments?.get(
                        0
                    )
                    if (fragment is ProfileFragment) {
                        fragment.mViewBinding.tvNumNotificationUnread.visibility = View.VISIBLE
                        fragment.mViewBinding.tvNumNotificationUnread.text = value.toString()
                    }
                } catch (ex: Exception) {
                    Log.e(TAG, ex.toString())
                }
            } else {
                mViewModel.setShowBadge(false)
                try {
                    val fragment = supportFragmentManager.fragments.first()?.childFragmentManager?.fragments?.get(
                        0
                    )
                    if (fragment is ProfileFragment) {
                        fragment.mViewBinding.tvNumNotificationUnread.visibility = View.GONE
                    }
                } catch (ex: Exception) {
                    Log.e(TAG, ex.toString())
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(broadcastReceiver)
    }

    private fun checkShouldShowGuide() {
        if (!(SharedPrefUtils.getBooleanData(this, SharedPrefUtils.SKIP_USER_GUIDE + Utils.getUserId(this)))) {
            mViewBinding.root.post {
                val userGuidePopupWindow = UserGuidePopupWindow()
                userGuidePopupWindow.showPopupWindow(
                    mViewBinding.root, this, supportFragmentManager, lifecycle
                )
            }
        }
    }

    private fun updateLatestLoginValue() {
        val latestLoginStr =
            SharedPrefUtils.getStringData(this, SharedPrefUtils.LATEST_LOGIN + Utils.getUserId(this))
        latestLoginStr?.let {
            val latestLogin = try {
                LocalDate.parse(it)
            } catch (_: Exception) {
                null
            }
            latestLogin?.let {
                val curr = LocalDate.now(ZoneId.of(Constants.VN_TZ))
                Log.i(TAG, "current: $curr, saved: $latestLoginStr $latestLogin")
                if (curr.isAfter(latestLogin)) {
                    mViewModel.updateLatestLoginValue(Utils.getUserId(this@MainActivity)).observe(this) { res ->
                        when (res.status) {
                            Status.LOADING -> Log.i(TAG, "updating LATESTLOGIN after")
                            Status.ERROR -> Log.i(TAG, "failed updating LATESTLOGIN after")
                            Status.SUCCESS -> res.data?.let { response ->
                                if (response.success) SharedPrefUtils.saveData(
                                    this, SharedPrefUtils.LATEST_LOGIN + Utils.getUserId(this), curr.toString()
                                )
                            }
                        }
                    }
                }
            } ?: run {
                val curr = LocalDate.now(ZoneId.of(Constants.VN_TZ))
                Log.i(TAG, "current: $curr, saved: couldn't parse")
                mViewModel.updateLatestLoginValue(Utils.getUserId(this@MainActivity)).observe(this) { res ->
                    when (res.status) {
                        Status.LOADING -> Log.i(TAG, "updating LATESTLOGIN no parsing")
                        Status.ERROR -> Log.i(TAG, "failed updating LATESTLOGIN no parsing")
                        Status.SUCCESS -> res.data?.let { response ->
                            if (response.success) SharedPrefUtils.saveData(
                                this, SharedPrefUtils.LATEST_LOGIN + Utils.getUserId(this), curr.toString()
                            )
                        }
                    }
                }
            }
        } ?: run {
            val curr = LocalDate.now(ZoneId.of(Constants.VN_TZ))
            Log.i(TAG, "current: $curr, saved: null")
            mViewModel.updateLatestLoginValue(Utils.getUserId(this@MainActivity)).observe(this) { res ->
                when (res.status) {
                    Status.LOADING -> Log.i(TAG, "updating LATESTLOGIN null")
                    Status.ERROR -> Log.i(TAG, "failed updating LATESTLOGIN null")
                    Status.SUCCESS -> res.data?.let { response ->
                        if (response.success) SharedPrefUtils.saveData(
                            this, SharedPrefUtils.LATEST_LOGIN + Utils.getUserId(this), curr.toString()
                        )
                    }
                }
            }
        }
    }

    private fun checkVersion() {
        mViewModel.getUrgentNotice().observe(this) {
            when (it.status) {
                Status.LOADING -> {}
                Status.ERROR -> Log.e(TAG, "Urgent Notice: " + it.message)
                Status.SUCCESS -> it.data?.let { model ->
                    val forcedVer = model.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0015" }?.sys01value
                    val latestVer = model.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0017" }?.sys01value
                    val currentVer = BuildConfig.VERSION_NAME

                    Log.i(TAG, "forcedVer $forcedVer latestVer $latestVer currentVer $currentVer")

                    forcedVer?.let {
                        when (ComparableVersion(forcedVer).compareTo(ComparableVersion(currentVer))) {
                            in 1..Int.MAX_VALUE -> {
                                Log.i(TAG, "forced upgrade available")
                                if (!isInPipMode && !checkingVersion) {
                                    checkingVersion = true
                                    VersionUpgradeDialogFragment.newInstance(forcedUpgrade = true) { }
                                        .show(supportFragmentManager, null)
                                } else {
                                }
                            }

                            else -> {
                                latestVer?.let {
                                    when (ComparableVersion(latestVer).compareTo(ComparableVersion(currentVer))) {
                                        in 1..Int.MAX_VALUE -> {
                                            if (!isInPipMode && !checkingVersion) {
                                                checkingVersion = true
                                                Log.i(TAG, "normal upgrade available")
                                                VersionUpgradeDialogFragment.newInstance(
                                                    forcedUpgrade = false
                                                ) { checkingVersion = false }.show(supportFragmentManager, null)
                                            } else {
                                            }
                                        }

                                        else -> Log.i(TAG, "no need to upgrade")
                                    }
                                }
                            }
                        }
                    } ?: run {
                        latestVer?.let {
                            when (ComparableVersion(latestVer).compareTo(ComparableVersion(currentVer))) {
                                in 1..Int.MAX_VALUE -> {
                                    if (!isInPipMode && !checkingVersion) {
                                        checkingVersion = true
                                        Log.i(TAG, "normal upgrade available")
                                        VersionUpgradeDialogFragment.newInstance(
                                            forcedUpgrade = false
                                        ) { checkingVersion = false }.show(supportFragmentManager, null)
                                    } else {
                                    }
                                }

                                else -> Log.i(TAG, "no need to upgrade")
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode = isInPictureInPictureMode
        try {
            if (isInPictureInPictureMode) {
                supportFragmentManager.fragments.filterIsInstance<DialogFragment>().forEach {
                    it.dismiss()
                    checkingVersion = false
                }
            } else {
                if (!checkingVersion) checkVersion()
            }
        } catch (ex: Exception) {
            Log.e(TAG, ex.stackTraceToString())
        }
    }

    override fun onSelected(string: String?) {
        Log.d(TAG, "fromSkipLoginDialog: $string")
        if(string == Constants.SKIP_LOGIN_WEBVIEW) {
            //navigate to voting online
            navigateToVotingOnline()
        }
    }

    private fun navigateToVotingOnline() {
        val savedPassword = try {
            Gson().fromJson(
                EncryptedSharedPrefUtil.getInfo(this),
                LoginInfo::class.java
            ).password
        } catch (ex: Exception) {
            null
        } ?: ""
        val email = Utils.getUserEmail(this)
        mViewModel.checkKeepLogin(email, savedPassword).observe(this)  {
            when (it.status) {
                Status.LOADING -> mViewBinding.progressBarMain.isVisible = true
                Status.ERROR -> it.message?.let { msg ->
                    mViewBinding.progressBarMain.isVisible = false
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                }

                Status.SUCCESS -> it.data?.let { response ->
                    mViewBinding.progressBarMain.isVisible = false
                    when (response.success) {
                        true -> {
                            navController.navigateSafely(
                                MainNavDirections.actionGlobalVotingOnlineFragment())
                        }

                        false -> {
                            AlertReloginDialog().show(supportFragmentManager, null)
                        }
                    }
                }
            }
        }
    }
}