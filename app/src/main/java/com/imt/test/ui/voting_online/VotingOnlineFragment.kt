package com.imt.test.ui.voting_online

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.content.res.AppCompatResources
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import com.google.gson.Gson
import com.imt.test.BuildConfig
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.EncryptedSharedPrefUtil
import com.imt.test.common.util.Utils
import com.imt.test.databinding.FragmentVotingOnlineBinding
import com.imt.test.ui.MainActivity
import com.imt.test.ui.models.LoginInfo
import dagger.hilt.android.AndroidEntryPoint
import java.net.URLEncoder


@AndroidEntryPoint
class VotingOnlineFragment : BaseFragment<VotingOnlineViewModel, FragmentVotingOnlineBinding>() {
    override val mViewModel: VotingOnlineViewModel by hiltNavGraphViewModels(R.id.votingOnlineFragment)
    private val TAG = "VotingOnlineFragment"

    override fun createViewBinding(inflater: LayoutInflater): FragmentVotingOnlineBinding {
        return FragmentVotingOnlineBinding.inflate(layoutInflater)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mViewBinding = FragmentVotingOnlineBinding.inflate(inflater)
        return mViewBinding.root
    }

    fun getWebView() : WebView {
        return mViewBinding.wvVotingOnline
    }
    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mViewBinding.wvVotingOnline.settings.apply {
            javaScriptEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            builtInZoomControls = true
            displayZoomControls = false
            cacheMode = android.webkit.WebSettings.LOAD_NO_CACHE
            javaScriptCanOpenWindowsAutomatically = true
        }
        mViewBinding.wvVotingOnline.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                if (newProgress in 1..99) {
                    mViewBinding.progressBarOnlineVoting.visibility = View.VISIBLE
                } else {
                    mViewBinding.progressBarOnlineVoting.visibility = View.GONE
                }
            }
        }

        mViewBinding.wvVotingOnline.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                if (view?.canGoBack() == true) (mContext as MainActivity).mViewBinding.toolbar.navigationIcon =
                    AppCompatResources.getDrawable(requireContext(), R.drawable.ic_back)
//                else (mContext as MainActivity).mViewBinding.toolbar.navigationIcon = null
            }
        }
        //add user-agent in webview
        val userAgent = "TESTAPP V.${BuildConfig.VERSION_NAME} "
        mViewBinding.wvVotingOnline.settings.userAgentString = userAgent + mViewBinding.wvVotingOnline.settings.userAgentString
        Log.d(TAG, mViewBinding.wvVotingOnline.settings.userAgentString)

        skipLogin()

    }
    private fun skipLogin() {
        val savedPassword = try {
            Gson().fromJson(
                EncryptedSharedPrefUtil.getInfo(mContext),
                LoginInfo::class.java
            ).password
        } catch (ex: Exception) {
            null
        } ?: ""
        val email = Utils.getUserEmail(mContext)
        val postData = "username=${URLEncoder.encode(email, "UTF-8")}" +
                "&password=${URLEncoder.encode(savedPassword,"UTF-8")}"
        mViewBinding.wvVotingOnline.postUrl(Constants.VOTING_ONLINE, postData.toByteArray())
        Log.d(TAG, "Load url: ${Constants.VOTING_ONLINE}")

    }
}