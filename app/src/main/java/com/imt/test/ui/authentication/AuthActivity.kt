package com.imt.test.ui.authentication

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.imt.test.BuildConfig
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.ActivityAuthBinding
import com.imt.test.ui.version_upgrade.ComparableVersion
import com.imt.test.ui.version_upgrade.VersionUpgradeDialogFragment
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class AuthActivity : AppCompatActivity() {
    private lateinit var navController: NavController
    lateinit var mViewBinding: ActivityAuthBinding
    private val TAG = "AuthActivity"
    private var appLinkData: Uri? = null
    private val mViewModel by lazy {
        ViewModelProvider(this)[AuthActivityViewModel::class.java]
    }
    private var backFromMain = false

    companion object {
        var checkingVersion = false
    }

//    private lateinit var onSwipeTouchListener: OnSwipeTouchListener
//    override fun dispatchTouchEvent(event: MotionEvent?): Boolean {
//        onSwipeTouchListener.gestureDetector.onTouchEvent(event!!)
//        return super.dispatchTouchEvent(event)
//    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        backFromMain = intent.getBooleanExtra(Constants.BACK_FROM_MAIN, false)
        mViewBinding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(mViewBinding.root)
        setUpNavigation()
//        onSwipeTouchListener = object : OnSwipeTouchListener(this@AuthActivity) {
//            override fun onSwipeLeft() {
//                Log.i(
//                    "AuthActivity",
//                    supportFragmentManager.fragments.last()?.childFragmentManager?.backStackEntryCount.toString()
//                )
//                if (supportFragmentManager.fragments.last()?.childFragmentManager?.backStackEntryCount != 0)
//                    this@AuthActivity.onBackPressedDispatcher.onBackPressed()
//            }

//            override fun onSwipeRight() {
//                Log.i(
//                    "AuthActivity",
//                    supportFragmentManager.fragments.last()?.childFragmentManager?.backStackEntryCount.toString()
//                )
//                if (supportFragmentManager.fragments.last()?.childFragmentManager?.backStackEntryCount != 0)
//                    this@AuthActivity.onBackPressedDispatcher.onBackPressed()
//            }
//        }
//        mViewBinding.root.setOnTouchListener(
//            onSwipeTouchListener
//        )
        if (Build.VERSION.SDK_INT > 32) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                ActivityCompat.requestPermissions(
                    this, arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    0
                )
        }
        appLinkData = intent.data
//        checkChangeEmail()
    }


    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }

    private fun setUpNavigation() {
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.navControllerAuth) as NavHostFragment
        navController = navHostFragment.navController
        val inflater = navHostFragment.navController.navInflater
        val navGraph = inflater.inflate(R.navigation.auth_navigation)

        // second or subsequent
        if (SharedPrefUtils.getBooleanData(this, SharedPrefUtils.SKIP_TERMS_OF_USE)) {
            navGraph.setStartDestination(R.id.loginFragment)
        }
        // first time
        else {
            navGraph.setStartDestination(R.id.termsConditionsFragment)
        }

        navController.graph = navGraph
        val appBarConfiguration = AppBarConfiguration(navController.graph)
        mViewBinding.toolbarAuth.setupWithNavController(navController, appBarConfiguration)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {

                R.id.loginFragment,
                R.id.biometricFragment,
                R.id.termsConditionsFragment -> {
                    mViewBinding.toolbarAuth.navigationIcon = null
                }

                else -> {
                    mViewBinding.toolbarAuth.navigationIcon =
                        ResourcesCompat.getDrawable(resources, R.drawable.ic_back, null)
                }
            }
        }
    }

//    override fun onNewIntent(intent: Intent?) {
//        appLinkData = intent?.data
//        checkChangeEmail()
//        super.onNewIntent(intent)
//
//    }

//    private fun checkChangeEmail() {
//        appLinkData?.let {
//            val url = it.toString()
//            if (BuildConfig.FLAVOR == Constants.DEV) {
//                val trustAllCerts = arrayOf<TrustManager>(
//                    @SuppressLint("CustomX509TrustManager")
//                    object : X509TrustManager {
//                        override fun getAcceptedIssuers(): Array<X509Certificate>? {
//                            return null
//                        }
//
//                        @SuppressLint("TrustAllX509TrustManager")
//                        override fun checkClientTrusted(
//                            certs: Array<X509Certificate>, authType: String
//                        ) {
//                        }
//
//                        @SuppressLint("TrustAllX509TrustManager")
//                        override fun checkServerTrusted(
//                            certs: Array<X509Certificate>, authType: String
//                        ) {
//                        }
//                    }
//                )
//                try {
//                    val sc = SSLContext.getInstance("SSL")
//                    sc.init(null, trustAllCerts, SecureRandom())
//                    HttpsURLConnection.setDefaultSSLSocketFactory(sc.socketFactory)
//                } catch (_: java.lang.Exception) {
//                }
//            }
//
//            lifecycleScope.launch(Dispatchers.IO) {
//                try {
//                    val temp = URL(url).readText()
//                    withContext(Dispatchers.Main) {
//                        appLinkData = null
//                        if (temp.contains("Email address change failed") || !temp.contains("200")) Toast.makeText(
//                            this@AuthActivity,
//                            "Email address change failed", Toast.LENGTH_SHORT
//                        ).show()
//                        else {
//                            Toast.makeText(
//                                this@AuthActivity,
//                                "Email address change completed.",
//                                Toast.LENGTH_SHORT
//                            ).show()
//                        }
//                    }
//                } catch (e: Exception) {
//                    appLinkData = null
//                    withContext(Dispatchers.Main)
//                    {
//                        Toast.makeText(
//                            this@AuthActivity,
//                            "Email address change failed.", Toast.LENGTH_SHORT
//                        ).show()
//                    }
//                }
//            }
//        }
//    }

    override fun onStart() {
        super.onStart()
        if (!SharedPrefUtils.getBooleanData(this, SharedPrefUtils.IS_LOGGED_IN)) {
            if (!checkingVersion && !backFromMain) {
                checkVersion()
            }
        }
    }

    override fun onStop() {
        super.onStop()
        backFromMain = false
    }

    private fun checkVersion() {
        mViewModel.getUrgentNotice().observe(this) { value ->
            when (value.status) {
                Status.LOADING -> {}
                Status.ERROR -> {
                    Log.e(TAG, "Urgent Notice: " + value.message)
                }

                Status.SUCCESS -> {
                    value.data?.let { model ->
                        val forcedVer =
                            model.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0015" }?.sys01value
                        val latestVer =
                            model.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0017" }?.sys01value
                        val currentVer = BuildConfig.VERSION_NAME

                        Log.i(TAG, "forcedVer $forcedVer latestVer $latestVer currentVer $currentVer")

                        forcedVer?.let {
                            when (ComparableVersion(forcedVer).compareTo(ComparableVersion(currentVer))) {
                                in 1..Int.MAX_VALUE -> {
                                    Log.i(TAG, "forced upgrade available")
                                    checkingVersion = true
                                    mViewModel.setDialogState(true)
                                    VersionUpgradeDialogFragment.newInstance(forcedUpgrade = true) {
                                        mViewModel.setDialogState(
                                            false
                                        )
                                    }
                                        .show(supportFragmentManager, null)
                                }

                                else -> {
                                    latestVer?.let {
                                        when (ComparableVersion(latestVer).compareTo(
                                            ComparableVersion(
                                                currentVer
                                            )
                                        )) {
                                            in 1..Int.MAX_VALUE -> {
                                                checkingVersion = true
                                                Log.i(TAG, "normal upgrade available")
                                                mViewModel.setDialogState(true)
                                                VersionUpgradeDialogFragment.newInstance(
                                                    forcedUpgrade = false
                                                ) {
                                                    checkingVersion = false
                                                    mViewModel.setDialogState(false)
                                                }.show(supportFragmentManager, null)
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
                                        checkingVersion = true
                                        mViewModel.setDialogState(true)
                                        Log.i(TAG, "normal upgrade available")
                                        VersionUpgradeDialogFragment.newInstance(
                                            forcedUpgrade = false
                                        ) {
                                            checkingVersion = false
                                            mViewModel.setDialogState(false)
                                        }.show(supportFragmentManager, null)
                                    }

                                    else -> Log.i(TAG, "no need to upgrade")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}