package com.imt.test.ui.authentication.termsConditions

import android.os.Bundle
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.widget.ScrollView
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.navigateSafely
import com.imt.test.databinding.FragmentTermsConditionsBinding
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class TermsConditionsFragment : BaseFragment<TermsConditionsViewModel, FragmentTermsConditionsBinding>() {
    override val mViewModel: TermsConditionsViewModel by hiltNavGraphViewModels(R.id.termsConditionsFragment)
    private var isBottom = false
    override fun createViewBinding(inflater: LayoutInflater): FragmentTermsConditionsBinding {
        return FragmentTermsConditionsBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewBinding.btTerms.isEnabled = false
        mViewBinding.btTerms.setOnClickListener {
            findNavController().navigateSafely(TermsConditionsFragmentDirections.actionTermsConditionsFragmentToLoginFragment())
        }
        mViewBinding.tvTermsText.text = Html.fromHtml(getString(R.string.usage_policy), Html.FROM_HTML_MODE_COMPACT)

        mViewBinding.scrollViewTermsText.post {
            if (mViewBinding.scrollViewTermsText.measuredHeight >= mViewBinding.scrollViewTermsText.getChildAt(0).measuredHeight) {
                mViewBinding.btTerms.isEnabled = true
            } else {
                if (!isBottom) {
                    mViewBinding.btTerms.isEnabled = false
                    mViewBinding.scrollViewTermsText.setOnScrollChangeListener { v, _, scrollY, _, _ ->
                        if ((v as ScrollView).getChildAt(0).bottom <= (v.height + scrollY)) {
                            mViewBinding.btTerms.isEnabled = true
                            isBottom = true
                        }
                    }
                } else {
                    mViewBinding.btTerms.isEnabled = true
                }
            }
        }
    }
}