package com.imt.test.ui.favourite.search.jockey

import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.navigateSafely
import com.imt.test.common.util.searchInitialPairList
import com.imt.test.databinding.FragmentFavouriteSearchJockeyBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FavouriteSearchJockeyFragment :
    BaseFragment<FavouriteSearchJockeyViewModel, FragmentFavouriteSearchJockeyBinding>() {
    override val mViewModel: FavouriteSearchJockeyViewModel by hiltNavGraphViewModels(R.id.favouriteSearchJockeyFragment)

    override fun createViewBinding(inflater: LayoutInflater): FragmentFavouriteSearchJockeyBinding {
        return FragmentFavouriteSearchJockeyBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpButton(mViewBinding.btSearchA, 0)
        setUpButton(mViewBinding.btSearchKa, 1)
        setUpButton(mViewBinding.btSearchSa, 2)
        setUpButton(mViewBinding.btSearchTa, 3)
        setUpButton(mViewBinding.btSearchNa, 4)
        setUpButton(mViewBinding.btSearchHa, 5)
        setUpButton(mViewBinding.btSearchMa, 6)
        setUpButton(mViewBinding.btSearchYa, 7)
        setUpButton(mViewBinding.btSearchRa, 8)
        setUpButton(mViewBinding.btSearchWa, 9)
        setUpButton(mViewBinding.btSearchA, 10)
    }

    private fun setUpButton(button: MaterialButton, idx: Int) {
        searchInitialPairList.getOrNull(idx)?.let {
            val ss = SpannableString(it.first)
            ss.setSpan(
                ForegroundColorSpan(
                    resources.getColor(R.color.colorPrimary, null)
                ), 0, 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE
            )
            ss.setSpan(
                ForegroundColorSpan(
                    resources.getColor(R.color.text_primary_color, null)
                ), 1, 2, Spannable.SPAN_EXCLUSIVE_INCLUSIVE
            )
            ss.setSpan(AbsoluteSizeSpan(30, true), 0, 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
            ss.setSpan(AbsoluteSizeSpan(16, true), 1, 2, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)

            button.apply {
                text = ss
                setOnClickListener {
                    findNavController().navigateSafely(
                        FavouriteSearchJockeyFragmentDirections.actionFavouriteSearchJockeyFragmentToFavouriteSearchJockeyResultFragment(
                            index = idx
                        )
                    )
                }
            }
        }
    }
}