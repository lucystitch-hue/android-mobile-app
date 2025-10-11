package com.imt.test.ui.home

import android.R.attr.versionName
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View.*
import androidx.appcompat.app.AppCompatActivity
import com.imt.test.BuildConfig
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.databinding.ActivityWebviewBinding
import dagger.hilt.android.AndroidEntryPoint
import java.net.URLEncoder
import java.util.*


const val keyUrl : String = "123"
const val keyType : String = "888"

@AndroidEntryPoint
class WebViewActivity : AppCompatActivity() {
    private lateinit var viewBinding: ActivityWebviewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewBinding = ActivityWebviewBinding.inflate(layoutInflater)
        setContentView(viewBinding.root)

        viewBinding.imgBack.setOnClickListener{
            onBackPressedDispatcher.onBackPressed()
        }
        setContentWebView()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setContentWebView() {
        val bundle = intent.extras
        val url = bundle?.getString(keyUrl)
        val isVoting = bundle?.getSerializable(keyType) == TypeWebView.VOTING_ONLINE
        viewBinding.webView.settings.javaScriptEnabled = true
        viewBinding.webView.settings.loadWithOverviewMode = true
        viewBinding.webView.settings.useWideViewPort = true
        viewBinding.webView.settings.builtInZoomControls = true
        viewBinding.webView.settings.displayZoomControls = false
//        viewBinding.webView.webViewClient = AppWebViewClients(
//            viewBinding.progressBar, nav
//        )

        //Web view secondary
        viewBinding.webView2.settings.javaScriptEnabled = true
        viewBinding.webView2.settings.loadWithOverviewMode = true
        viewBinding.webView2.settings.useWideViewPort = true
        viewBinding.webView2.settings.builtInZoomControls = true
        viewBinding.webView2.settings.displayZoomControls = false
//        viewBinding.webView2.webViewClient = AppWebViewClients(
//            viewBinding.progressBar,
//            this
//        )

        //add user-agent in webview
        val myUserAgent = "User-agent: TESTAPP  V.${BuildConfig.VERSION_NAME} "
        viewBinding.webView.settings.userAgentString = myUserAgent + viewBinding.webView.settings.userAgentString
        Log.d("WebviewActivity", viewBinding.webView.settings.userAgentString)

        if (isVoting) {
            checkVotingOnline()
        } else {
            viewBinding.webView.visibility = VISIBLE
            viewBinding.webView2.visibility = GONE
            url?.let {
                if (it == Constants.CONDITIONS
                    || it.contains("https://sp.localhost/TESTDB/accessS")
                    || it.contains("https://sp.localhost/TESTDB/accessO")
                    || it.contains("https://sp.localhost/TESTDB/accessR")
                    || it.contains("https://sp.localhost/TESTDB/accessD")
                    || it.contains("https://sp.localhost/TESTDB/accessK")
                    || it.contains("https://sp.localhost/TESTDB/accessC")
                ) {
                    // "cname=".length = 6
                    val idx = it.lowercase().indexOf("cname=") + 6
                    val postData = "cname=${URLEncoder.encode(it.substring(idx), "UTF-8")}"
                    viewBinding.webView.postUrl(it, postData.toByteArray())
                } else if (it.contains("https://test.webcdn.stream.ne.jp")) {
                    val extraHeader = mapOf("Referer" to "https://sp.localhost")
                    viewBinding.webView.loadUrl(it, extraHeader)
                } else
                    viewBinding.webView.loadUrl(it)
            }
        }
    }

    private fun checkVotingOnline() {
        //check voting online
        viewBinding.webView.visibility = INVISIBLE
        var numberOfMatchesWebView1 = 0

        viewBinding.webView2.visibility = INVISIBLE
        var numberOfMatchesWebView2 = 0

        viewBinding.webView.loadUrl(Constants.IPAT)
        viewBinding.webView.findAllAsync (getString(R.string.not_accept_votting))
        viewBinding.webView.setFindListener { _, numberOfMatches, _ ->
            if(numberOfMatches > 0){
                numberOfMatchesWebView1 = numberOfMatches
            }
        }
        viewBinding.webView2.loadUrl(Constants.LOCAL_IPAT)
        viewBinding.webView2.findAllAsync (getString(R.string.votting_closed))
        viewBinding.webView2.setFindListener { _, num, _ ->
            if(num > 0){
                numberOfMatchesWebView2 = num
            }
        }
        Handler(Looper.getMainLooper()).postDelayed({
            if(numberOfMatchesWebView1 > 0){
                if(numberOfMatchesWebView2 > 0){
                    viewBinding.webView.clearMatches()
                    viewBinding.webView.visibility = VISIBLE
                    viewBinding.webView2.visibility = GONE
                }else{
                    viewBinding.webView2.clearMatches()
                    viewBinding.webView2.visibility = VISIBLE
                    viewBinding.webView.visibility = GONE
                }
            }else {
                viewBinding.webView2.clearMatches()
                viewBinding.webView2.visibility = VISIBLE
                viewBinding.webView.visibility = GONE
            }
        }, 2000)
    }

    companion object {
        fun start(context: Context, url : String, type: TypeWebView) {
            val bundle = Bundle()
            bundle.putString(keyUrl, url)
            bundle.putSerializable(keyType,type)
            val intent = Intent(context, WebViewActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
            intent.putExtras(bundle)
            context.startActivity(intent)
        }
    }

}
enum class TypeWebView {
    VOTING_ONLINE,
    NORMAL,
}