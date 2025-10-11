package com.imt.test.ui.profile.policy

import android.os.Build
import android.os.Bundle
import android.text.Html
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.text.style.AlignmentSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.text.HtmlCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.imt.test.R
import com.imt.test.databinding.FragmentPolicyBinding
import com.imt.test.ui.MainActivity

// 0 = privacy policy
// 1 = usage terms
class PolicyFragment : Fragment() {
    private lateinit var mViewBinding: FragmentPolicyBinding
    private val args: PolicyFragmentArgs by navArgs()
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mViewBinding = FragmentPolicyBinding.inflate(layoutInflater)
        return mViewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val type = args.type
        if (type == 0) {
            (requireActivity() as MainActivity).mViewBinding.toolbar.title = getString(R.string.privacy_policy)
            val text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                Html.fromHtml(getString(R.string.privacy_terms), Html.FROM_HTML_MODE_COMPACT)
            } else {
                HtmlCompat.fromHtml(getString(R.string.privacy_terms), HtmlCompat.FROM_HTML_MODE_COMPACT)
            }
            val idx = text.indexOf(getString(R.string.test_privacy_policy))
            val str = SpannableString(text)
            str.setSpan(
                AlignmentSpan.Standard(Layout.Alignment.ALIGN_CENTER),
                idx,
                idx + getString(R.string.test_privacy_policy).length,
                Spanned.SPAN_INCLUSIVE_INCLUSIVE
            )
            str.setSpan(
                AbsoluteSizeSpan(16, true), idx,
                idx + getString(R.string.test_privacy_policy).length,
                Spanned.SPAN_INCLUSIVE_INCLUSIVE
            )

            mViewBinding.tvPrivacyTerms.text = str
        } else if (type == 1) {
            (requireActivity() as MainActivity).mViewBinding.toolbar.title = getString(R.string.login_terms_title)
            val text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                Html.fromHtml(getString(R.string.usage_policy), Html.FROM_HTML_MODE_COMPACT)
            } else {
                HtmlCompat.fromHtml(getString(R.string.usage_policy), HtmlCompat.FROM_HTML_MODE_COMPACT)
            }
            val str = SpannableString(text)
            val idx1 = text.indexOf(getString(R.string.test_terms))
            val idx2 = text.indexOf(getString(R.string.date_effective))
            str.setSpan(
                AlignmentSpan.Standard(Layout.Alignment.ALIGN_CENTER),
                idx1,
                idx1 + getString(R.string.test_terms).length,
                Spanned.SPAN_INCLUSIVE_INCLUSIVE
            )
            str.setSpan(
                AbsoluteSizeSpan(16, true), idx1,
                idx1 + getString(R.string.test_terms).length,
                Spanned.SPAN_INCLUSIVE_INCLUSIVE
            )
            str.setSpan(
                AlignmentSpan.Standard(Layout.Alignment.ALIGN_OPPOSITE),
                idx2,
                idx2 + getString(R.string.date_effective).length,
                Spanned.SPAN_INCLUSIVE_INCLUSIVE
            )
            mViewBinding.tvPrivacyTerms.text = str
        }
    }
}