/*
* Date: March 7, 2024
* Description: Remove Encryption
* */
package com.imt.test.ui.profile.inquiries_or_improvement_requests

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.imt.test.BuildConfig
import com.imt.test.common.Constants
import com.imt.test.common.ui.AppWebViewClients
import com.imt.test.common.util.Utils
import com.imt.test.databinding.FragmentInquiriesOrImprovementRequestsBinding
import java.net.URLEncoder

class InquiriesOrImprovementRequestsFragment : Fragment() {
    private lateinit var mViewBinding: FragmentInquiriesOrImprovementRequestsBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mViewBinding = FragmentInquiriesOrImprovementRequestsBinding.inflate(layoutInflater)
        return mViewBinding.root
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewBinding.wvInquiry.apply {
            clearCache(true)
            webViewClient = object : AppWebViewClients(
                requireContext(), findNavController()
            ) {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    return if (request?.url.toString() == BuildConfig.FAQ_REDIRECT) {
                        findNavController().popBackStack()
                        true
                    } else false
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    mViewBinding.progressBarInquiry.progress = newProgress
                    if (progress in 1..99) {
                        mViewBinding.progressBarInquiry.visibility = View.VISIBLE
                    } else {
                        mViewBinding.progressBarInquiry.visibility = View.GONE
                    }
                }
            }

            settings.javaScriptEnabled = true
            settings.useWideViewPort = false
            settings.loadWithOverviewMode = true
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            settings.cacheMode = WebSettings.LOAD_NO_CACHE
            settings.userAgentString = Constants.USER_AGENT

            loadUrl(
                "${BuildConfig.FAQ_EMAIL}?email=${
                    URLEncoder.encode(Utils.getUserEmail(requireContext()), "UTF-8")
                }&ver=${BuildConfig.VERSION_NAME}"
            )
        }
    }
}