package com.imt.test.ui.webView

import android.app.*
import android.content.*
import android.content.Intent.EXTRA_TEXT
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.webkit.MimeTypeMap
import android.webkit.URLUtil
import android.webkit.WebSettings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.Utils
import com.imt.test.common.util.navigateSafely
import com.imt.test.databinding.FragmentLiveBinding
import com.imt.test.ui.MainActivity
import com.imt.test.ui.live.LiveFragment
import dagger.hilt.android.AndroidEntryPoint
import org.mozilla.geckoview.*
import org.mozilla.geckoview.GeckoSession.ContentDelegate.ContextElement
import org.mozilla.geckoview.GeckoSession.PermissionDelegate
import org.mozilla.geckoview.GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW
import org.mozilla.geckoview.GeckoSession.PermissionDelegate.MediaSource.SOURCE_MICROPHONE
import java.net.URLDecoder
import javax.inject.Inject

@AndroidEntryPoint
class GeckoViewFragment @Inject constructor() : BaseFragment<GeckoViewViewModel, FragmentLiveBinding>() {
    override val mViewModel: GeckoViewViewModel by hiltNavGraphViewModels(R.id.geckoViewFragment)
    override fun createViewBinding(inflater: LayoutInflater): FragmentLiveBinding {
        return FragmentLiveBinding.inflate(layoutInflater)
    }

    private val args: GeckoViewFragmentArgs by navArgs()
    private val TAG = "GeckoViewFragment"
    private var isFullScreen = false
    private var canGoBackGecko = false
    lateinit var mediaSession: MediaSession
    private var downloadId = -1L

    @Inject
    lateinit var sRuntime: GeckoRuntime
    private lateinit var permissionGrantedCallback: Unit
    private val requestAndroidPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            permissionGrantedCallback
        } else {
            Toast.makeText(
                requireContext(),
                "Microphone permission is required",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun canGoBack() = canGoBackGecko
    fun getGeckoSession() = mViewBinding.geckoView.session

    fun getUrl() = args.link

//    override fun onCreate(savedInstanceState: Bundle?) {
//        if (args.link.contains(Constants.STREAMING_SERVICE)) (requireActivity() as MainActivity).requestedOrientation =
//            ActivityInfo.SCREEN_ORIENTATION_SENSOR
//        super.onCreate(savedInstanceState)
//    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val geckoView = mViewBinding.geckoView.apply {
            coverUntilFirstPaint(Color.WHITE)
        }
        val settings = when (args.link.contains(Constants.STREAMING_SERVICE)) {
            false -> GeckoSessionSettings.Builder()
                .allowJavascript(true)
                .userAgentOverride("${Constants.USER_AGENT} ${WebSettings.getDefaultUserAgent(requireContext())}")

            true -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    mViewModel.started.observe(viewLifecycleOwner) { started ->
                        when (started) {
                            true -> {
                                mediaSession.play()
                                requireActivity().setPictureInPictureParams(updatePictureInPictureParams(true))
                            }

                            false -> {
                                mediaSession.pause()
                                requireActivity().setPictureInPictureParams(updatePictureInPictureParams(false))
                            }
                        }
                    }
                }
                GeckoSessionSettings.Builder().allowJavascript(true)
            }
        }

        val session = GeckoSession(settings.build())
        session.open(sRuntime)
        geckoView.setSession(session)
        Log.i(TAG, session.settings.userAgentOverride.toString())

        mediaSession = object : MediaSession(session) {}

        session.mediaSessionDelegate = object : MediaSession.Delegate {
            override fun onPlay(session: GeckoSession, mediaSession: MediaSession) {
                mViewModel.setStartOrPause(true)
                super.onPlay(session, mediaSession)
            }

            override fun onPause(session: GeckoSession, mediaSession: MediaSession) {
                mViewModel.setStartOrPause(false)
                super.onPause(session, mediaSession)
            }
        }
        // Handle events from the action icons on the picture-in-picture mode.
        ContextCompat.registerReceiver(
            mContext,
            broadcastReceiver,
            IntentFilter(Constants.ACTION_STOPWATCH_CONTROL),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onProgressChange(session: GeckoSession, progress: Int) {
                mViewBinding.progressBarLive.progress = progress
                if (progress in 1..99) {
                    mViewBinding.progressBarLive.visibility = View.VISIBLE
                } else {
                    mViewBinding.progressBarLive.visibility = View.GONE
                }
            }

            override fun onSessionStateChange(session: GeckoSession, sessionState: GeckoSession.SessionState) {
                mViewModel.savedSessionStateGecko = sessionState
            }
        }

        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onNewSession(session: GeckoSession, uri: String): GeckoResult<GeckoSession>? {
                session.loadUri(uri)
                return super.onNewSession(session, uri)
            }

            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                canGoBackGecko = canGoBack
            }

            override fun onLoadRequest(
                session: GeckoSession,
                request: GeckoSession.NavigationDelegate.LoadRequest
            ): GeckoResult<AllowOrDeny> {
                return if (request.uri.endsWith(".pdf")) {
                    findNavController().navigateSafely(
                        GeckoViewFragmentDirections.actionGeckoViewFragmentToWebViewFragment(
                            Constants.DOC_SERVICE + request.uri
                        )
                    )
                    GeckoResult.fromValue(AllowOrDeny.DENY)
                } else if (request.uri.startsWith(Constants.TWITTER_OG)
                    || request.uri.startsWith(Constants.TWITTER_X)
                    || request.uri.startsWith(Constants.TWITTER_OG_W)
                    || request.uri.startsWith(Constants.TWITTER_X_W)
                ) {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(request.uri)))
                    GeckoResult.fromValue(AllowOrDeny.DENY)
                } else if (request.uri.startsWith("intent://")) {
                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(request.uri.replace("intent://", "https://"))
                        )
                    )
                    GeckoResult.fromValue(AllowOrDeny.DENY)
                } else if (request.uri.startsWith(Constants.FACEBOOK_SHARE)) {
                    val newUrl = request.uri.replace(Constants.FACEBOOK_SHARE, Constants.FACEBOOK_SHARER)
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(newUrl)))
                    GeckoResult.fromValue(AllowOrDeny.DENY)
                } else if (request.uri.startsWith(Constants.FACEBOOK_SHARED_SECURED)) {
                    val newUrl = request.uri.replace(Constants.FACEBOOK_SHARED_SECURED, Constants.FACEBOOK_SHARER)
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(newUrl)))
                    GeckoResult.fromValue(AllowOrDeny.DENY)
                } else if (request.uri.startsWith(Constants.FACEBOOK_SHARE_DIALOG)
                    || request.uri.startsWith(Constants.FACEBOOK_SHARE_DIALOG_SECURED)
                    || request.uri.startsWith(Constants.FACEBOOK_SHARER)
                ) {
                    if (Utils.isAppInstalled(mContext, Constants.FACEBOOK_PACKAGE)) {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(request.uri)))
                        GeckoResult.fromValue(AllowOrDeny.DENY)
                    } else GeckoResult.fromValue(AllowOrDeny.ALLOW)
                } else if (request.uri.startsWith(Constants.LINE_SHARE)) {
                    if (Utils.isAppInstalled(mContext, Constants.LINE_PACKAGE)) {
                        val text = Uri.parse(request.uri).getQueryParameter("text")
                        val url = Uri.parse(request.uri).getQueryParameter("url")
                        val intent = Intent(Intent.ACTION_SEND)
                        intent.apply {
                            putExtra(EXTRA_TEXT, (text ?: "") + (if (text == null) "" else " ") + (url ?: ""))
                            type = "text/*"
                            setClassName(Constants.LINE_PACKAGE, Constants.LINE_LAUNCH_CLASSNAME)
                        }
                        startActivity(intent)
                    } else startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(request.uri)))
                    GeckoResult.fromValue(AllowOrDeny.DENY)
                } else if (request.uri.startsWith(Constants.LINE_URL_SEND_TEXT)) {
                    if (Utils.isAppInstalled(mContext, Constants.LINE_PACKAGE)) {
                        val text = URLDecoder.decode(
                            request.uri.replace(Constants.LINE_URL_SEND_TEXT, ""),
                            "UTF-8"
                        )
                        val intent = Intent(Intent.ACTION_SEND)
                        intent.apply {
                            putExtra(EXTRA_TEXT, text)
                            type = "text/*"
                            setClassName(Constants.LINE_PACKAGE, Constants.LINE_LAUNCH_CLASSNAME)
                        }
                        startActivity(intent)
                    } else startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(request.uri)))
                    GeckoResult.fromValue(AllowOrDeny.DENY)
                } else if (request.uri.startsWith(Constants.LINE_URL_SHORT)
                    || request.uri.startsWith(Constants.LINE_URL_DEPRECATED)
                    || request.uri.startsWith(Constants.LINE_URL)
                    || request.uri.startsWith(Constants.LINE_URL_HTTP)
                ) {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(request.uri)))
                    GeckoResult.fromValue(AllowOrDeny.DENY)
                } else if (request.uri.startsWith(Constants.FACEBOOK_URL)) {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(request.uri)))
                    GeckoResult.fromValue(AllowOrDeny.DENY)
                } else if (request.uri.startsWith("mailto")) {
                    if(Utils.isMailClientPresent(mContext)){
                        try {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(request.uri)))
                        }catch (e: Exception){
                            Log.e("GeckoViewFragment", e.toString())
                        }
                    }else{
                        Toast.makeText(
                            mContext, mContext.getString(R.string.not_installed_mail_client), Toast.LENGTH_SHORT).show()
                    }

                    GeckoResult.fromValue(AllowOrDeny.DENY)
                } else {
                    GeckoResult.fromValue(AllowOrDeny.ALLOW)
                }
            }
        }

        session.promptDelegate = GeckoPromptDelegate(requireActivity())

        session.permissionDelegate = object : PermissionDelegate {
            override fun onContentPermissionRequest(
                session: GeckoSession,
                perm: PermissionDelegate.ContentPermission
            ): GeckoResult<Int> {
                return GeckoResult.fromValue(VALUE_ALLOW)
            }

            override fun onAndroidPermissionsRequest(
                session: GeckoSession,
                permissions: Array<out String>?,
                callback: PermissionDelegate.Callback
            ) {
                permissions?.forEach {
                    if (it == android.Manifest.permission.RECORD_AUDIO) {
                        permissionGrantedCallback = callback.grant()
                        if (requireActivity().checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED)
                            requestAndroidPermissionLauncher.launch(it)
                        return@forEach
                    }
                }
            }

            override fun onMediaPermissionRequest(
                session: GeckoSession,
                uri: String,
                video: Array<out PermissionDelegate.MediaSource>?,
                audio: Array<out PermissionDelegate.MediaSource>?,
                callback: PermissionDelegate.MediaCallback
            ) {
                audio?.forEach {
                    if (it.source == SOURCE_MICROPHONE) {
                        permissionGrantedCallback = callback.grant(null, it)
                        return@forEach
                    }
                }
            }
        }

        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onFullScreen(session: GeckoSession, fullScreen: Boolean) {
                isFullScreen = fullScreen
                if (fullScreen) hideSystemUI()
                else showSystemUI()
                super.onFullScreen(session, fullScreen)
            }

            override fun onContextMenu(
                session: GeckoSession,
                screenX: Int,
                screenY: Int,
                element: ContextElement
            ) {
                if (element.type == ContextElement.TYPE_IMAGE) {
                    AlertDialog.Builder(mContext).setItems(arrayOf("Save to \"Photos\"", "Copy")) { _, idx ->
                        val downloadImageURL = element.srcUri
                        if (idx == 0) {
                            if (URLUtil.isValidUrl(downloadImageURL)) {
                                val extension = MimeTypeMap.getFileExtensionFromUrl(downloadImageURL)
                                val request = DownloadManager.Request(Uri.parse(downloadImageURL)).apply {
                                    addRequestHeader(
                                        "User-agent",
                                        "${Constants.USER_AGENT} ${WebSettings.getDefaultUserAgent(requireContext())}"
                                    )
                                    setDestinationInExternalPublicDir(
                                        Environment.DIRECTORY_PICTURES,
                                        "${System.currentTimeMillis()}.$extension"
                                    )
                                    setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                }
                                (mContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager?)?.enqueue(
                                    request
                                )
                                Toast.makeText(mContext, "Saving...", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(mContext, "Save failed", Toast.LENGTH_LONG).show()
                            }
                        } else if (idx == 1) {
                            if (URLUtil.isValidUrl(downloadImageURL)) {
                                val request = DownloadManager.Request(Uri.parse(downloadImageURL)).apply {
                                    addRequestHeader(
                                        "User-agent",
                                        "${Constants.USER_AGENT} ${WebSettings.getDefaultUserAgent(requireContext())}"
                                    )
                                    setNotificationVisibility(DownloadManager.Request.VISIBILITY_HIDDEN)
                                }
                                downloadId =
                                    (mContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager?)?.enqueue(
                                        request
                                    ) ?: -1
                            }
                        }
                    }.show()
                } else {
                    super.onContextMenu(session, screenX, screenY, element)
                }
            }
        }
        mViewModel.savedSessionStateGecko?.let {
            session.restoreState(it)
            mViewModel.savedSessionStateGecko = null
        } ?: run {
            GeckoSession.Loader().apply {
                uri(args.link)
                referrer(Constants.TEST_REFERER)
                session.load(this)
            }
        }
        ContextCompat.registerReceiver(
            mContext,
            onDownloadComplete,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    //    @SuppressLint("SourceLockedOrientationActivity")
    override fun onDestroyView() {
        mViewBinding.geckoView.session?.close()
        showSystemUI()
        (requireActivity()).apply {
            try {
                val fragment =
                    this.supportFragmentManager.fragments.first()?.childFragmentManager?.fragments?.get(0)
                if (fragment is LiveFragment) {
                    this.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
                }
            } catch (ex: Exception) {
                Log.e(TAG, ex.toString())
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                this.setPictureInPictureParams(
                    PictureInPictureParams.Builder()
                        .setAutoEnterEnabled(false)
                        .build()
                )
            }
        }
        mContext.unregisterReceiver(broadcastReceiver)
        mContext.unregisterReceiver(onDownloadComplete)
        super.onDestroyView()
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

    private fun hideSystemUI() {
        requireActivity().apply {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
            WindowCompat.setDecorFitsSystemWindows(this.window, false)
            WindowInsetsControllerCompat(
                this.window,
                this.window.decorView
            ).let { controller ->
                controller.hide(WindowInsetsCompat.Type.systemBars())
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
            (this as MainActivity).mViewBinding.bottomNavigationView.isVisible = false
            this.mViewBinding.toolbar.isVisible = false
        }
    }

    private fun showSystemUI() {
        requireActivity().apply {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            WindowCompat.setDecorFitsSystemWindows(this.window, true)
            WindowInsetsControllerCompat(this.window, this.window.decorView).show(
                WindowInsetsCompat.Type.systemBars()
            )
            if (resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
                (this as MainActivity).mViewBinding.bottomNavigationView.isVisible = true
                this.mViewBinding.toolbar.isVisible = true
            }
        }
    }


    /**
     * Updates the parameters of the picture-in-picture mode for this activity based on the current
     * [started] state of the stopwatch.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun updatePictureInPictureParams(started: Boolean): PictureInPictureParams {
        val params =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PictureInPictureParams.Builder()
                    // Set action items for the picture-in-picture mode. These are the only custom controls
                    // available during the picture-in-picture mode.
                    .setActions(
                        listOf(
                            if (started) {
                                // "Pause" action when the stopwatch is already started.
                                createRemoteAction(
                                    R.drawable.ic_pause,
                                    0,
                                    Constants.CONTROL_TYPE_START_OR_PAUSE
                                )
                            } else {
                                // "Start" action when the stopwatch is not started.
                                createRemoteAction(
                                    R.drawable.ic_play_arrow,
                                    1,
                                    Constants.CONTROL_TYPE_START_OR_PAUSE
                                )
                            }
                        )
                    )
                    // Turn the screen into the picture-in-picture mode if it's hidden by the "Home" button.
                    .setAutoEnterEnabled(true)
                    // Disables the seamless resize. The seamless resize works great for videos where the
                    // content can be arbitrarily scaled, but you can disable this for non-video content so
                    // that the picture-in-picture mode is resized with a cross fade animation.
                    .setSeamlessResizeEnabled(false)
                    .build()
            } else {
                PictureInPictureParams.Builder()
                    .setActions(
                        listOf(
                            if (started) {
                                createRemoteAction(
                                    R.drawable.ic_pause,
                                    0,
                                    Constants.CONTROL_TYPE_START_OR_PAUSE
                                )
                            } else {
                                createRemoteAction(
                                    R.drawable.ic_play_arrow,
                                    1,
                                    Constants.CONTROL_TYPE_START_OR_PAUSE
                                )
                            }
                        )
                    )
                    .build()
            }
        requireActivity().setPictureInPictureParams(params)
        return params
    }

    /**
     * Creates a [RemoteAction]. It is used as an action icon on the overlay of the
     * picture-in-picture mode.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private fun createRemoteAction(
        @DrawableRes iconResId: Int,
        requestCode: Int,
        controlType: Int
    ): RemoteAction {
        return RemoteAction(
            Icon.createWithResource(requireContext(), iconResId),
            "",
            "",
            PendingIntent.getBroadcast(
                requireContext(),
                requestCode,
                Intent(Constants.ACTION_STOPWATCH_CONTROL)
                    .putExtra(Constants.EXTRA_CONTROL_TYPE, controlType),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )
    }

    private val broadcastReceiver = object : BroadcastReceiver() {

        // Called when an item is clicked.
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null || intent.action != Constants.ACTION_STOPWATCH_CONTROL) {
                return
            }

            when (intent.getIntExtra(Constants.EXTRA_CONTROL_TYPE, 0)) {
                Constants.CONTROL_TYPE_START_OR_PAUSE -> mViewModel.startOrPause()
                Constants.CONTROL_TYPE_CLEAR -> {}
            }
        }
    }

    private val onDownloadComplete: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent) {
            //Fetching the download id received with the broadcast
            val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
            //Checking if the received broadcast is for our enqueued download by matching download id
            if (downloadId == id && downloadId != -1L) {
                val manager = mContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                val uri = manager.getUriForDownloadedFile(downloadId)
                try {
                    val clipboard = mContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newUri(mContext.contentResolver, "Image", uri)
                    clipboard.setPrimaryClip(clip)
                } catch (e: java.lang.Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}