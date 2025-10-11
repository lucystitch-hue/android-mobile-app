package com.imt.test.ui.live

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.databinding.FragmentLiveBinding
import com.imt.test.ui.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import org.mozilla.geckoview.*
import org.mozilla.geckoview.GeckoSession.ProgressDelegate
import javax.inject.Inject

@AndroidEntryPoint
class LiveFragment @Inject constructor() : BaseFragment<LiveViewModel, FragmentLiveBinding>() {
    override val mViewModel: LiveViewModel by hiltNavGraphViewModels(R.id.raceLiveFragment)
    private var isFullScreen = false
    lateinit var mediaSession: MediaSession


    @Inject
    lateinit var sRuntime: GeckoRuntime

//    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
//        mViewBinding = FragmentLiveBinding.inflate(layoutInflater)
//        return mViewBinding.root
//    }

    override fun createViewBinding(inflater: LayoutInflater): FragmentLiveBinding {
        return FragmentLiveBinding.inflate(inflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        (requireActivity() as MainActivity).requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
        super.onCreate(savedInstanceState)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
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
        val geckoView = mViewBinding.geckoView.apply {
            coverUntilFirstPaint(Color.WHITE)
        }
        val settings = GeckoSessionSettings.Builder()
            .allowJavascript(true)
        val session = GeckoSession(settings.build())
        session.open(sRuntime)
        geckoView.setSession(session)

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

        session.progressDelegate = object : ProgressDelegate {
            override fun onProgressChange(session: GeckoSession, progress: Int) {
                mViewBinding.progressBarLive.progress = progress
                if (progress in 1..99) {
                    mViewBinding.progressBarLive.visibility = View.VISIBLE
                } else {
                    mViewBinding.progressBarLive.visibility = View.GONE
                }
            }
        }

        session.permissionDelegate = object : GeckoSession.PermissionDelegate {
            override fun onContentPermissionRequest(
                session: GeckoSession,
                perm: GeckoSession.PermissionDelegate.ContentPermission
            ): GeckoResult<Int> {
                return GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW)
            }
        }

        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onFullScreen(session: GeckoSession, fullScreen: Boolean) {
                isFullScreen = fullScreen
                if (fullScreen) hideSystemUI()
                else showSystemUI()
                super.onFullScreen(session, fullScreen)
            }
        }

        GeckoSession.Loader().apply {
            uri(Constants.LIVE_RACE)
            referrer(Constants.TEST_REFERER)
            session.load(this)
        }
    }

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onDestroyView() {
        mViewBinding.geckoView.session?.close()
        showSystemUI()
        requireActivity().apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                this.setPictureInPictureParams(
                    PictureInPictureParams.Builder()
                        .setAutoEnterEnabled(false)
                        .build()
                )
            }
        }
        mContext.unregisterReceiver(broadcastReceiver)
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
}