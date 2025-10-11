/*
* Date: March 7, 2024
* Description: Remove Encryption
* */
package com.imt.test.common.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.navigation.NavController
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.util.Utils
import com.imt.test.ui.webView.WebViewFragmentDirections
import java.net.URLDecoder

open class AppWebViewClients(
    private val context: Context,
    private val navController: NavController,
    private val favCallback: ((String) -> Unit)? = null
) :
    WebViewClient() {
    private var count = 0

    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
        return if (request?.url.toString().endsWith(".pdf")) {
            try {
                view?.loadUrl(Constants.DOC_SERVICE + request?.url.toString())
            } catch (ex: Exception) {
                Log.e("AppWebViewClients", ex.toString())

            }
            true
        } else if (request?.url.toString().contains(Constants.STREAMING_SERVICE)) {
            try {
                navController.navigate(WebViewFragmentDirections.actionWebViewFragmentToGeckoViewFragment(request?.url.toString()))
            } catch (ex: Exception) {
                Log.e("AppWebViewClients", ex.toString())
            }
            true
        } else if (request?.url.toString().startsWith(Constants.TWITTER_OG)
            || request?.url.toString().startsWith(Constants.TWITTER_X)
            || request?.url.toString().startsWith(Constants.TWITTER_OG_W)
            || request?.url.toString().startsWith(Constants.TWITTER_X_W)
        ) {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(request?.url.toString())))
            true
        } else if (request?.url.toString().startsWith("intent://")) {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(request?.url.toString().replace("intent://", "https://"))
                )
            )
            true
        } else if (request?.url.toString().startsWith(Constants.FACEBOOK_SHARE)) {
            val newUrl = request?.url.toString().replace(Constants.FACEBOOK_SHARE, Constants.FACEBOOK_SHARER)
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(newUrl)))
            true
        } else if (request?.url.toString().startsWith(Constants.FACEBOOK_SHARED_SECURED)) {
            val newUrl = request?.url.toString().replace(Constants.FACEBOOK_SHARED_SECURED, Constants.FACEBOOK_SHARER)
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(newUrl)))
            true
        } else if (request?.url.toString().startsWith(Constants.FACEBOOK_SHARE_DIALOG)
            || request?.url.toString().startsWith(Constants.FACEBOOK_SHARE_DIALOG_SECURED)
            || request?.url.toString().startsWith(Constants.FACEBOOK_SHARER)
        ) {
            if (Utils.isAppInstalled(context, Constants.FACEBOOK_PACKAGE)) {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(request?.url.toString())
                    )
                )
                true
            } else false
        } else if (request?.url.toString().startsWith(Constants.FACEBOOK_URL)) {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(request?.url.toString())))
            true
        } else if (request?.url.toString().startsWith(Constants.LINE_SHARE)) {
            if (Utils.isAppInstalled(context, Constants.LINE_PACKAGE)) {
                val text = request?.url?.getQueryParameter("text")
                val url = request?.url?.getQueryParameter("url")
                val intent = Intent(Intent.ACTION_SEND)
                intent.apply {
                    putExtra(Intent.EXTRA_TEXT, (text ?: "") + (if (text == null) "" else " ") + (url ?: ""))
                    type = "text/*"
                    setClassName(Constants.LINE_PACKAGE, Constants.LINE_LAUNCH_CLASSNAME)
                }
                context.startActivity(intent)
            } else context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(request?.url.toString())))
            true
        } else if (request?.url.toString().startsWith(Constants.LINE_URL_SEND_TEXT)) {
            if (Utils.isAppInstalled(context, Constants.LINE_PACKAGE)) {
                val text = URLDecoder.decode(
                    request?.url.toString().replace(Constants.LINE_URL_SEND_TEXT, ""),
                    "UTF-8"
                )
                val intent = Intent(Intent.ACTION_SEND)
                intent.apply {
                    putExtra(Intent.EXTRA_TEXT, text)
                    type = "text/*"
                    setClassName(Constants.LINE_PACKAGE, Constants.LINE_LAUNCH_CLASSNAME)
                }
                context.startActivity(intent)
            } else context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(request?.url.toString())))
            true
        } else if (request?.url.toString().startsWith(Constants.LINE_URL_DEPRECATED)
            || request?.url.toString().startsWith(Constants.LINE_URL_SHORT)
            || request?.url.toString().startsWith(Constants.LINE_URL)
            || request?.url.toString().startsWith(Constants.LINE_URL_HTTP)
        ) {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(request?.url.toString())))
            true
        } else if (request?.url?.scheme == "mailto") {
            if(Utils.isMailClientPresent(context)){
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(request.url.toString())))
                } catch (ex: Exception) {
                    Log.e("AppWebViewClients", ex.toString())
                }
            }else{
                Toast.makeText(
                    context, context.getString(R.string.not_installed_mail_client), Toast.LENGTH_SHORT).show()
            }
            true
        } else false
    }

    override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)
        Log.d("WebView", "onPageStarted $url")
        favCallback?.invoke("")
    }

    override fun onPageFinished(view: WebView, url: String) {
        super.onPageFinished(view, url)
        Log.d("WebView", "onPageFinished $url")
        if (url == Constants.VOTE_REF) {
            view.clearHistory()
            val userInfo = Utils.getCurrentIpatSkipLoggin(context)
            val jsCode = "javascript: " +
                    "document.getElementById('UID').value = '${userInfo?.siteUserId}';" +
                    "document.getElementById('PWD').value = '${userInfo?.pinCode}';" +
                    "document.getElementById('PARS').value = '${userInfo?.parsNo}';" +
                    "document.getElementsByName('UID')[0].value = '${userInfo?.siteUserId}';" +
                    "document.getElementsByName('PWD')[0].value = '${userInfo?.pinCode}';" +
                    "document.getElementsByName('PARS')[0].value = '${userInfo?.parsNo}';"
            view.evaluateJavascript(jsCode) {
                if (count == 0) {
                    view.evaluateJavascript("javascript: document.getElementsByName('P010Form')[0].submit();") {
                        count++
                    }
                }
            }
        } else if (url.startsWith(Constants.YOUTUBE) || url.startsWith(Constants.YOUTUBE_MOBILE)) {
            val jsCode =
                "let style = document.createElement('style'); style.innerHTML = '.mobile-topbar-back-arrow { display: none }'; document.head.appendChild(style);"
            view.evaluateJavascript(jsCode) {}
        }

        if (url.startsWith("https://app.localhost/TESTDB/accessU.html?CNAME=sj01ude")) {
            favCallback?.invoke(url)
        } else if (url.startsWith("https://app.localhost/TESTDB/accessK.html")) {
            view.evaluateJavascript(
                """
                var title = document.getElementById('titleDiv').textContent;
                if (title === 'Jockey Information') {
                    var text = document.querySelector('.linkBtn a').getAttribute('onclick')
                    .replace('return doAction(', '')
                    .slice(0, -2)
                    .replaceAll('\'', '')
                    .replaceAll(' ', '')
                    .split(',');
                    Android.getData(text[0], text[1]);
                } else {
                    Android.getData('/TESTDB/accessK.html', '');
                }
            """.trimIndent()
            ) {
            }
        } else {
            favCallback?.invoke(url)
        }
    }

}