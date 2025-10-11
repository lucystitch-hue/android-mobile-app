package com.imt.test.ui.webView

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.*
import android.content.Context.CLIPBOARD_SERVICE
import android.content.Context.DOWNLOAD_SERVICE
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.ContextMenu
import android.view.LayoutInflater
import android.view.View
import android.webkit.*
import android.webkit.WebView.HitTestResult
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.AppWebViewClients
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.FavAction
import com.imt.test.common.util.Utils
import com.imt.test.common.util.blockUi
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentWebviewBinding
import com.imt.test.ui.MainActivity
import com.imt.test.ui.favourite.FavouriteActionDialogFragment
import com.imt.test.ui.favourite.OverLimitFavDialogFragment
import com.imt.test.ui.favourite.REQUEST_KEY
import com.imt.test.ui.favourite.ResultChangeFavouriteDialogFragment
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.NotificationSettingsUiModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.URLEncoder


@AndroidEntryPoint
class WebViewFragment : BaseFragment<WebViewViewModel, FragmentWebviewBinding>() {
    override val mViewModel: WebViewViewModel by hiltNavGraphViewModels(R.id.webViewFragment)
    private val args: WebViewFragmentArgs by navArgs()
    private var mCustomView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var isFullScreen = false
    private lateinit var permissionGrantedCallback: Unit
    private var downloadId = -1L
    private val TAG = "WebViewFragment"

    override fun createViewBinding(inflater: LayoutInflater): FragmentWebviewBinding {
        return FragmentWebviewBinding.inflate(layoutInflater)
    }

    fun getWebView() = mViewBinding.wvTrainingRace
    fun getUrl() = args.link

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            permissionGrantedCallback
        } else {
            Toast.makeText(
                requireContext(), "Microphone permission required", Toast.LENGTH_SHORT
            ).show()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewBinding.wvTrainingRace.apply {
            clearCache(true)
            webViewClient = AppWebViewClients(mContext, findNavController()) { url -> mViewModel.setCurrentUrl(url) }
            settings.javaScriptEnabled = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            settings.cacheMode = WebSettings.LOAD_NO_CACHE
            settings.javaScriptCanOpenWindowsAutomatically = true
            registerForContextMenu(this)
            addJavascriptInterface(WebAppInterface(), "Android")

            webChromeClient = object : WebChromeClient() {
                override fun onHideCustomView() {
                    isFullScreen = false
                    showSystemUI()
                    requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    if (mCustomView == null) return
                    mViewBinding.wvTrainingRace.visibility = View.VISIBLE
                    mViewBinding.flVideo.visibility = View.GONE

                    // Hide the custom view.
                    mCustomView?.visibility = View.GONE

                    // Remove the custom view from its container.
                    mViewBinding.flVideo.removeView(mCustomView)
                    customViewCallback?.onCustomViewHidden()
                    mCustomView = null
                }

                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    isFullScreen = true
                    // if a view already exists then immediately terminate the new one
                    requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
                    hideSystemUI()
                    if (mCustomView != null) {
                        onHideCustomView()
                        return
                    }
                    mCustomView = view
                    mViewBinding.wvTrainingRace.visibility = View.GONE
                    mViewBinding.flVideo.visibility = View.VISIBLE
                    mViewBinding.flVideo.addView(view)
                    customViewCallback = callback
                }

                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    if (newProgress in 1..99) {
                        isLoading = true
                        (mContext as? FragmentActivity)?.blockUi(true)
                        mViewBinding.progressBarTrainingRace.visibility = View.VISIBLE
                    } else {
                        isLoading = false
                        (mContext as? FragmentActivity)?.blockUi(false)
                        mViewBinding.progressBarTrainingRace.visibility = View.GONE
                    }
                }

                override fun onPermissionRequest(request: PermissionRequest) {
                    request.resources.forEach {
                        if (it == PermissionRequest.RESOURCE_AUDIO_CAPTURE) {
                            permissionGrantedCallback = request.grant(request.resources)
                            if (requireActivity().checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) requestPermissionLauncher.launch(
                                android.Manifest.permission.RECORD_AUDIO
                            )
                            return@forEach
                        }
                    }
                }
            }

            this.settings.userAgentString += " ${Constants.USER_AGENT}"

            if (mViewModel.webViewState.isEmpty) {
                if (args.shouldUsePost) {
                    // "cname=".length = 6
                    val idx = args.link.lowercase().indexOf("cname=") + 6
                    val postData = "cname=${URLEncoder.encode(args.link.substring(idx), "UTF-8")}"
                    postUrl(args.link, postData.toByteArray())
                } else {
                    if (args.link.contains(Constants.STREAMING_SERVICE)) loadUrl(
                        args.link, mapOf("Referer" to Constants.TEST_REFERER)
                    )
                    else loadUrl(args.link)
                }
            } else {
                mViewBinding.wvTrainingRace.restoreState(mViewModel.webViewState)
                mViewModel.webViewState.clear()
            }

            args.messageCode?.let {
                val userId = Utils.getUserId(mContext)
                mViewModel.getNotificationDetail(userId, it).observe(viewLifecycleOwner) {}
            }
        }
        ContextCompat.registerReceiver(
            mContext,
            onDownloadComplete,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            ContextCompat.RECEIVER_EXPORTED
        )

        mViewModel.currentUrl.observe(viewLifecycleOwner) { str ->
            if (str == "https://localhost/TESTDB/accessK.html?CNAME=") {
                mViewBinding.btFav.visibility = View.GONE
            } else if (str.startsWith("https://localhost/TESTDB/accessU.html?CNAME=sj01ude")) {
                val horseId = str.dropLast(3).takeLast(10)
                mViewBinding.btFav.setIconResource(R.drawable.ic_horse_fav)
                mViewBinding.btFav.text = "Fav Horse"
                mViewModel.getFavHorseList(Utils.getUserId(mContext)).observe(viewLifecycleOwner) {
                    when (it.status) {
                        Status.LOADING -> {
                            mViewBinding.progressBarTrainingRace.show()
                        }

                        Status.ERROR -> {
                            mViewBinding.progressBarTrainingRace.hide()
                            it.message?.let { msg ->
                                Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                            }
                        }

                        Status.SUCCESS -> {
                            mViewBinding.progressBarTrainingRace.hide()
                            it.data?.let { list ->
                                val idList = list.map { elem -> elem.blr }
                                if (horseId in idList) {
                                    mViewBinding.btFav.apply {
                                        visibility = View.VISIBLE
                                        setIconTintResource(R.color.dark_orange)
                                        setTextColor(resources.getColor(R.color.dark_orange, null))
                                        setOnClickListener {
                                            requireActivity().blockUi(true)
                                            mViewBinding.wvTrainingRace.evaluateJavascript(
                                                Constants.SCRIPT_HORSE_NAME
                                            ) {
                                                FavouriteActionDialogFragment.newInstance(
                                                    FavAction.HORSE_DELETE.value, horseId, mViewModel.currentName
                                                ).show(childFragmentManager, null)
                                            }
                                        }
                                    }
                                } else {
                                    mViewBinding.btFav.apply {
                                        visibility = View.VISIBLE
                                        setIconTintResource(R.color.image_disable_tint)
                                        setTextColor(resources.getColor(R.color.image_disable_tint, null))
                                        setOnClickListener {
                                            (mContext as? FragmentActivity)?.blockUi(true)
                                            mViewModel.getUrgentNotice().observe(viewLifecycleOwner) { resource ->
                                                when (resource.status) {
                                                    Status.LOADING -> {
                                                        mViewBinding.progressBarTrainingRace.show()
                                                    }

                                                    Status.ERROR -> {
                                                        (mContext as? FragmentActivity)?.blockUi(false)
                                                        mViewBinding.progressBarTrainingRace.hide()
                                                        resource.message?.let { msg ->
                                                            Toast.makeText(
                                                                mContext, msg, Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    }

                                                    Status.SUCCESS -> {
                                                        mViewBinding.progressBarTrainingRace.hide()
                                                        resource.data?.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0018" }?.sys01value?.toIntOrNull()
                                                            ?.let { maxValue ->
                                                                mViewModel.getFavHorseList(Utils.getUserId(mContext))
                                                                    .observe(viewLifecycleOwner) { res ->
                                                                        when (res.status) {
                                                                            Status.LOADING -> {
                                                                                mViewBinding.progressBarTrainingRace.show()
                                                                            }

                                                                            Status.ERROR -> {
                                                                                (mContext as? FragmentActivity)?.blockUi(
                                                                                    false
                                                                                )
                                                                                mViewBinding.progressBarTrainingRace.hide()
                                                                                res.message?.let { msg ->
                                                                                    Toast.makeText(
                                                                                        mContext,
                                                                                        msg,
                                                                                        Toast.LENGTH_SHORT
                                                                                    ).show()
                                                                                }
                                                                            }

                                                                            Status.SUCCESS -> {
                                                                                mViewBinding.progressBarTrainingRace.hide()
                                                                                res.data?.let { list ->
                                                                                    if (list.size >= maxValue) {
                                                                                        OverLimitFavDialogFragment.newInstance(
                                                                                            FavAction.HORSE_ADD.value,
                                                                                            maxValue
                                                                                        ).show(
                                                                                            childFragmentManager,
                                                                                            null
                                                                                        )
                                                                                    } else {
                                                                                        mViewBinding.wvTrainingRace.evaluateJavascript(
                                                                                            Constants.SCRIPT_HORSE_NAME
                                                                                        ) {
                                                                                            FavouriteActionDialogFragment.newInstance(
                                                                                                FavAction.HORSE_ADD.value,
                                                                                                horseId,
                                                                                                mViewModel.currentName
                                                                                            ).show(
                                                                                                childFragmentManager,
                                                                                                null
                                                                                            )
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                            } ?: run {
                                                            (mContext as? FragmentActivity)?.blockUi(false)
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
            } else if (str.startsWith("https://localhost/TESTDB/accessK.html?CNAME=")) {
                val jockeyId = str.dropLast(3).takeLast(4)
                mViewBinding.btFav.setIconResource(R.drawable.ic_jockey_fav)
                mViewBinding.btFav.text = "Fav Jockey"
                mViewModel.getJockeyList(Utils.getUserId(mContext)).observe(viewLifecycleOwner) {
                    when (it.status) {
                        Status.LOADING -> {
                            mViewBinding.progressBarTrainingRace.show()
                        }

                        Status.ERROR -> {
                            mViewBinding.progressBarTrainingRace.hide()
                            it.message?.let { msg ->
                                Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                            }
                        }

                        Status.SUCCESS -> {
                            mViewBinding.progressBarTrainingRace.hide()
                            it.data?.let { list ->
                                val idList = list.map { elem -> elem.joccode }
                                if (jockeyId in idList) {
                                    mViewBinding.btFav.apply {
                                        visibility = View.VISIBLE
                                        setIconTintResource(R.color.dark_orange)
                                        setTextColor(resources.getColor(R.color.dark_orange, null))
                                        setOnClickListener {
                                            requireActivity().blockUi(true)
                                            mViewBinding.wvTrainingRace.evaluateJavascript(Constants.SCRIPT_JOCKEY_NAME) {
                                                FavouriteActionDialogFragment.newInstance(
                                                    FavAction.JOCKEY_DELETE.value, jockeyId, mViewModel.currentName
                                                ).show(childFragmentManager, null)
                                            }
                                        }
                                    }
                                } else {
                                    mViewBinding.btFav.apply {
                                        visibility = View.VISIBLE
                                        setIconTintResource(R.color.image_disable_tint)
                                        setTextColor(resources.getColor(R.color.image_disable_tint, null))
                                        setOnClickListener {
                                            (mContext as? FragmentActivity)?.blockUi(true)
                                            mViewModel.getUrgentNotice().observe(viewLifecycleOwner) { resource ->
                                                when (resource.status) {
                                                    Status.LOADING -> {
                                                        mViewBinding.progressBarTrainingRace.show()
                                                    }

                                                    Status.ERROR -> {
                                                        (mContext as? FragmentActivity)?.blockUi(false)
                                                        mViewBinding.progressBarTrainingRace.hide()
                                                        resource.message?.let { msg ->
                                                            Toast.makeText(
                                                                mContext, msg, Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    }

                                                    Status.SUCCESS -> {
                                                        mViewBinding.progressBarTrainingRace.hide()
                                                        resource.data?.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0019" }?.sys01value?.toIntOrNull()
                                                            ?.let { maxValue ->
                                                                mViewModel.getJockeyList(Utils.getUserId(mContext))
                                                                    .observe(viewLifecycleOwner) { res ->
                                                                        when (res.status) {
                                                                            Status.LOADING -> {
                                                                                mViewBinding.progressBarTrainingRace.show()
                                                                            }

                                                                            Status.ERROR -> {
                                                                                (mContext as? FragmentActivity)?.blockUi(
                                                                                    false
                                                                                )
                                                                                mViewBinding.progressBarTrainingRace.hide()
                                                                                res.message?.let { msg ->
                                                                                    Toast.makeText(
                                                                                        mContext,
                                                                                        msg,
                                                                                        Toast.LENGTH_SHORT
                                                                                    ).show()
                                                                                }
                                                                            }

                                                                            Status.SUCCESS -> {
                                                                                mViewBinding.progressBarTrainingRace.hide()
                                                                                res.data?.let { list ->
                                                                                    if (list.size >= maxValue) {
                                                                                        OverLimitFavDialogFragment.newInstance(
                                                                                            FavAction.JOCKEY_ADD.value,
                                                                                            maxValue
                                                                                        ).show(
                                                                                            childFragmentManager,
                                                                                            null
                                                                                        )
                                                                                    } else {
                                                                                        mViewBinding.wvTrainingRace.evaluateJavascript(
                                                                                            Constants.SCRIPT_JOCKEY_NAME
                                                                                        ) {
                                                                                            FavouriteActionDialogFragment.newInstance(
                                                                                                FavAction.JOCKEY_ADD.value,
                                                                                                jockeyId,
                                                                                                mViewModel.currentName
                                                                                            ).show(
                                                                                                childFragmentManager,
                                                                                                null
                                                                                            )
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                            } ?: run {
                                                            (mContext as? FragmentActivity)?.blockUi(false)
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
            } else {
                mViewBinding.btFav.visibility = View.GONE
            }
        }
        setResultListener()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val currentOrientation = resources.configuration.orientation
        (requireActivity() as MainActivity).apply {
            if (currentOrientation == Configuration.ORIENTATION_LANDSCAPE || isFullScreen) {
                mViewBinding.bottomNavigationView.isVisible = false
                mViewBinding.toolbar.isVisible = false
            } else {
                mViewBinding.bottomNavigationView.isVisible = true
                mViewBinding.toolbar.isVisible = true
            }
        }
    }

    override fun onDestroyView() {
        mViewBinding.wvTrainingRace.saveState(mViewModel.webViewState)
        mContext.unregisterReceiver(onDownloadComplete)
        showSystemUI()
        (mContext as? FragmentActivity)?.blockUi(false)
        super.onDestroyView()
    }

    private fun hideSystemUI() {
        requireActivity().apply {
            WindowCompat.setDecorFitsSystemWindows(this.window, false)
            WindowInsetsControllerCompat(this.window, this.window.decorView).let { controller ->
                controller.hide(WindowInsetsCompat.Type.systemBars())
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
            (this as MainActivity).mViewBinding.bottomNavigationView.isVisible = false
            this.mViewBinding.toolbar.isVisible = false
        }
    }

    private fun showSystemUI() {
        requireActivity().apply {
            WindowCompat.setDecorFitsSystemWindows(this.window, true)
            WindowInsetsControllerCompat(this.window, this.window.decorView).show(WindowInsetsCompat.Type.systemBars())
            if (resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
                (this as MainActivity).mViewBinding.bottomNavigationView.isVisible = true
                this.mViewBinding.toolbar.isVisible = true
            }
        }
    }

    override fun onCreateContextMenu(menu: ContextMenu, v: View, menuInfo: ContextMenu.ContextMenuInfo?) {
        super.onCreateContextMenu(menu, v, menuInfo)
        val webViewHitTestResult: HitTestResult = mViewBinding.wvTrainingRace.getHitTestResult()

        if (webViewHitTestResult.type == HitTestResult.IMAGE_TYPE || webViewHitTestResult.type == HitTestResult.SRC_IMAGE_ANCHOR_TYPE) {
            menu.add(0, 1, 0, "Save to \"Photos\"").setOnMenuItemClickListener {
                val downloadImageURL = webViewHitTestResult.extra
                if (URLUtil.isValidUrl(downloadImageURL)) {
                    val extension = MimeTypeMap.getFileExtensionFromUrl(downloadImageURL)
                    val request = DownloadManager.Request(Uri.parse(downloadImageURL)).apply {
                        addRequestHeader(
                            "User-agent",
                            "${Constants.USER_AGENT} ${mViewBinding.wvTrainingRace.settings.userAgentString}"
                        )
                        setDestinationInExternalPublicDir(
                            Environment.DIRECTORY_PICTURES, "${System.currentTimeMillis()}.$extension"
                        )
                        setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    }
                    (mContext.getSystemService(DOWNLOAD_SERVICE) as DownloadManager?)?.enqueue(request)
                    Toast.makeText(mContext, "Saving...", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(mContext, "Save failed", Toast.LENGTH_LONG).show()
                }
                false
            }
            menu.add(0, 1, 1, "Copy").setOnMenuItemClickListener {
                val downloadImageURL = webViewHitTestResult.extra
                if (URLUtil.isValidUrl(downloadImageURL)) {
                    val request = DownloadManager.Request(Uri.parse(downloadImageURL)).apply {
                        addRequestHeader(
                            "User-agent",
                            "${Constants.USER_AGENT} ${mViewBinding.wvTrainingRace.settings.userAgentString}"
                        )
                        setNotificationVisibility(DownloadManager.Request.VISIBILITY_HIDDEN)
                    }
                    downloadId =
                        (mContext.getSystemService(DOWNLOAD_SERVICE) as DownloadManager?)?.enqueue(request) ?: -1
                }
                false
            }
        }
    }

    private val onDownloadComplete: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent) {
            //Fetching the download id received with the broadcast
            val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
            //Checking if the received broadcast is for our enqueued download by matching download id
            if (downloadId == id && downloadId != -1L) {
                val manager = mContext.getSystemService(DOWNLOAD_SERVICE) as DownloadManager
                val uri = manager.getUriForDownloadedFile(downloadId)
                try {
                    val clipboard = mContext.getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newUri(mContext.contentResolver, "Image", uri)
                    clipboard.setPrimaryClip(clip)
                } catch (e: java.lang.Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun setResultListener() {
        childFragmentManager.setFragmentResultListener(REQUEST_KEY, viewLifecycleOwner) { _, bundle ->
            val typeAction = bundle.getInt(FavouriteActionDialogFragment.ACTION_TYPE, -1)
            val itemId = bundle.getString(FavouriteActionDialogFragment.ITEM_ID, "")
            val name = bundle.getString(FavouriteActionDialogFragment.NAME, "")
            when (typeAction) {
                FavAction.JOCKEY_ADD.value, FavAction.JOCKEY_ADD_SEARCH_PAGE.value -> {
                    isLoading = true
                    requireActivity().blockUi(true)
                    mViewBinding.progressBarTrainingRace.show()
                    mViewModel.saveFavJockey(userId = Utils.getUserId(mContext), jockeyId = itemId)
                        .observe(viewLifecycleOwner) {
                            when (it.status) {
                                Status.LOADING -> {}
                                Status.ERROR -> {
                                    isLoading = false
                                    requireActivity().blockUi(false)
                                    mViewBinding.progressBarTrainingRace.hide()
                                    it.message?.let { msg ->
                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }

                                Status.SUCCESS -> {
                                    mViewModel.getNotificationSettings(Utils.getUserId(mContext)).apply {
                                        observeForever(object :
                                            Observer<Resource<BaseResponseUiModel<NotificationSettingsUiModel>>> {
                                            override fun onChanged(value: Resource<BaseResponseUiModel<NotificationSettingsUiModel>>) {
                                                when (value.status) {
                                                    Status.LOADING -> {}
                                                    Status.ERROR -> {
                                                        Log.e(TAG, value.message.toString())
                                                        removeObserver(this)
                                                    }

                                                    Status.SUCCESS -> value.data?.let { innerRes ->
                                                        if (innerRes.success) {
                                                            innerRes.data?.let { settings ->
                                                                // PUSHFAVJOC
                                                                "64${itemId.padStart(10, '0')}".apply {
                                                                    if (settings.favJoc == "1") Utils.subScribeToTopic(
                                                                        this,
                                                                        TAG
                                                                    )
                                                                }
                                                                removeObserver(this)
                                                            } ?: run { removeObserver(this) }
                                                        } else removeObserver(this)
                                                    } ?: run { removeObserver(this) }
                                                }
                                            }
                                        })
                                    }
                                    viewLifecycleOwner.lifecycleScope.launch {
                                        delay(Constants.DELAY_SYNC)
                                        isLoading = false
                                        requireActivity().blockUi(false)
                                        mViewBinding.progressBarTrainingRace.hide()
                                        mViewBinding.btFav.apply {
                                            setIconTintResource(R.color.dark_orange)
                                            setTextColor(resources.getColor(R.color.dark_orange, null))
                                            setOnClickListener {
                                                requireActivity().blockUi(true)
                                                mViewBinding.wvTrainingRace.evaluateJavascript(
                                                    Constants.SCRIPT_JOCKEY_NAME
                                                ) {
                                                    FavouriteActionDialogFragment.newInstance(
                                                        FavAction.JOCKEY_DELETE.value, itemId, mViewModel.currentName
                                                    ).show(childFragmentManager, null)
                                                }
                                            }
                                        }
                                        viewLifecycleOwner.lifecycle.withResumed {
                                            ResultChangeFavouriteDialogFragment.newInstance(
                                                FavAction.JOCKEY_ADD.value, itemId, mViewModel.currentName
                                            ).show(childFragmentManager, null)
                                        }
                                    }
                                }
                            }
                        }
                }

                FavAction.JOCKEY_DELETE.value -> {
                    isLoading = true
                    requireActivity().blockUi(true)
                    mViewBinding.progressBarTrainingRace.show()
                    mViewModel.deleteFavJockey(userId = Utils.getUserId(mContext), jockeyId = itemId)
                        .observe(viewLifecycleOwner) {
                            when (it.status) {
                                Status.LOADING -> {}
                                Status.ERROR -> {
                                    isLoading = false
                                    requireActivity().blockUi(false)
                                    mViewBinding.progressBarTrainingRace.hide()
                                    it.message?.let { msg ->
                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }

                                Status.SUCCESS -> {
                                    "64${itemId.padStart(10, '0')}".apply {
                                        Utils.unSubscribeFromTopic(this, TAG)
                                    }
                                    viewLifecycleOwner.lifecycleScope.launch {
                                        delay(Constants.DELAY_SYNC)
                                        isLoading = false
                                        requireActivity().blockUi(false)
                                        mViewBinding.progressBarTrainingRace.isVisible = false
                                        mViewBinding.btFav.apply {
                                            setIconTintResource(R.color.image_disable_tint)
                                            setTextColor(resources.getColor(R.color.image_disable_tint, null))
                                            setOnClickListener {
                                                requireActivity().blockUi(true)
                                                mViewBinding.wvTrainingRace.evaluateJavascript(
                                                    Constants.SCRIPT_JOCKEY_NAME
                                                ) {
                                                    FavouriteActionDialogFragment.newInstance(
                                                        FavAction.JOCKEY_ADD.value, itemId, mViewModel.currentName
                                                    ).show(childFragmentManager, null)
                                                }
                                            }
                                        }
                                        viewLifecycleOwner.lifecycle.withResumed {
                                            FavouriteActionDialogFragment.newInstance(
                                                favTypeAction = FavAction.JOCKEY_DELETE_FAV_PAGE_SUCCESS.value,
                                                itemId = itemId,
                                                name = name
                                            ).show(childFragmentManager, null)
                                        }
                                    }
                                }
                            }
                        }
                }

                FavAction.HORSE_ADD.value, FavAction.HORSE_ADD_SEARCH_PAGE.value -> {
                    isLoading = true
                    requireActivity().blockUi(true)
                    mViewBinding.progressBarTrainingRace.isVisible = true
                    mViewModel.saveFavHorse(userId = Utils.getUserId(mContext), horseId = itemId)
                        .observe(viewLifecycleOwner) {
                            when (it.status) {
                                Status.LOADING -> {}
                                Status.ERROR -> {
                                    isLoading = false
                                    requireActivity().blockUi(false)
                                    mViewBinding.progressBarTrainingRace.hide()
                                    it.message?.let { msg ->
                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }

                                Status.SUCCESS -> {
                                    mViewModel.getNotificationSettings(Utils.getUserId(mContext)).apply {
                                        observeForever(object :
                                            Observer<Resource<BaseResponseUiModel<NotificationSettingsUiModel>>> {
                                            override fun onChanged(value: Resource<BaseResponseUiModel<NotificationSettingsUiModel>>) {
                                                when (value.status) {
                                                    Status.LOADING -> {}
                                                    Status.ERROR -> {
                                                        Log.e(TAG, value.message.toString())
                                                        removeObserver(this)
                                                    }

                                                    Status.SUCCESS -> value.data?.let { innerRes ->
                                                        if (innerRes.success) {
                                                            innerRes.data?.let { settings ->
                                                                // FAVTOKUBETSU
                                                                "61$itemId".apply {
                                                                    if (settings.favTokubetsu == "1") Utils.subScribeToTopic(
                                                                        this,
                                                                        TAG
                                                                    )
                                                                }
                                                                // FAVYOKUDEN
                                                                "62$itemId".apply {
                                                                    if (settings.favYokuden == "1") Utils.subScribeToTopic(
                                                                        this,
                                                                        TAG
                                                                    )
                                                                }
                                                                // FAVHARAI
                                                                "63$itemId".apply {
                                                                    if (settings.favHarai == "1") Utils.subScribeToTopic(
                                                                        this,
                                                                        TAG
                                                                    )
                                                                }
                                                                removeObserver(this)
                                                            } ?: run { removeObserver(this) }
                                                        } else removeObserver(this)
                                                    } ?: run { removeObserver(this) }
                                                }
                                            }
                                        })
                                    }

                                    viewLifecycleOwner.lifecycleScope.launch {
                                        delay(Constants.DELAY_SYNC)
                                        isLoading = false
                                        requireActivity().blockUi(false)
                                        mViewBinding.progressBarTrainingRace.hide()
                                        mViewBinding.btFav.apply {
                                            setIconTintResource(R.color.dark_orange)
                                            setTextColor(resources.getColor(R.color.dark_orange, null))
                                            setOnClickListener {
                                                requireActivity().blockUi(true)
                                                mViewBinding.wvTrainingRace.evaluateJavascript(
                                                    Constants.SCRIPT_HORSE_NAME
                                                ) {
                                                    FavouriteActionDialogFragment.newInstance(
                                                        FavAction.HORSE_DELETE.value, itemId, mViewModel.currentName
                                                    ).show(childFragmentManager, null)
                                                }
                                            }
                                        }
                                        viewLifecycleOwner.lifecycle.withResumed {
                                            ResultChangeFavouriteDialogFragment.newInstance(
                                                FavAction.HORSE_ADD.value, itemId, mViewModel.currentName
                                            ).show(childFragmentManager, null)
                                        }
                                    }
                                }
                            }
                        }
                }

                FavAction.HORSE_DELETE.value -> {
                    isLoading = true
                    requireActivity().blockUi(true)
                    mViewBinding.progressBarTrainingRace.isVisible = true

                    mViewModel.deleteFavHorse(userId = Utils.getUserId(mContext), horseId = itemId)
                        .observe(viewLifecycleOwner) {
                            when (it.status) {
                                Status.LOADING -> {}
                                Status.ERROR -> {
                                    isLoading = false
                                    requireActivity().blockUi(false)
                                    mViewBinding.progressBarTrainingRace.hide()
                                    it.message?.let { msg ->
                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }

                                Status.SUCCESS -> {
                                    viewLifecycleOwner.lifecycleScope.launch {
                                        delay(Constants.DELAY_SYNC)
                                        isLoading = false
                                        requireActivity().blockUi(false)
                                        mViewBinding.progressBarTrainingRace.isVisible = false
                                        mViewBinding.btFav.apply {
                                            setIconTintResource(R.color.image_disable_tint)
                                            setTextColor(resources.getColor(R.color.image_disable_tint, null))
                                            setOnClickListener {
                                                requireActivity().blockUi(true)
                                                mViewBinding.wvTrainingRace.evaluateJavascript(
                                                    Constants.SCRIPT_HORSE_NAME
                                                ) {
                                                    FavouriteActionDialogFragment.newInstance(
                                                        FavAction.HORSE_ADD.value, itemId, mViewModel.currentName
                                                    ).show(childFragmentManager, null)
                                                }
                                            }
                                        }
                                        viewLifecycleOwner.lifecycle.withResumed {
                                            FavouriteActionDialogFragment.newInstance(
                                                favTypeAction = FavAction.HORSE_DELETE_FAV_PAGE_SUCCESS.value,
                                                itemId = itemId,
                                                name = name
                                            ).show(childFragmentManager, null)
                                        }
                                    }
                                    Utils.unSubscribeFromTopic("61$itemId", TAG)
                                    Utils.unSubscribeFromTopic("62$itemId", TAG)
                                    Utils.unSubscribeFromTopic("63$itemId", TAG)
                                }
                            }
                        }
                }

                else -> requireActivity().blockUi(false)
            }
        }
    }

    /** Instantiate the interface and set the context.  */
    inner class WebAppInterface {
        /** Show a toast from the web page.  */
        @JavascriptInterface
        fun getData(url: String, cname: String) {
            viewLifecycleOwner.lifecycleScope.launch {
                val newUrl = if (url == "/TESTDB/accessK.html") {
                    "https://localhost$url?CNAME=$cname"
                } else {
                    "https://localhost$url?CNAME=$cname"
                }
                mViewModel.setCurrentUrl(newUrl)
            }
        }

        @JavascriptInterface
        fun saveName(name: String) {
            viewLifecycleOwner.lifecycleScope.launch {
                mViewModel.currentName = name
            }
        }
    }
}