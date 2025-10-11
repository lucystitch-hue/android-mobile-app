package com.imt.test.ui.favourite.search.horse

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.DynamicDrawableSpan
import android.text.style.ImageSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.RecyclerView
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.extension.gone
import com.imt.test.common.extension.show
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.FavAction
import com.imt.test.common.util.SearchType
import com.imt.test.common.util.Utils
import com.imt.test.common.util.blockUi
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentFavouriteSearchResultBinding
import com.imt.test.ui.favourite.*
import com.imt.test.ui.favourite.search.FavouriteSearchItemAdapter
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.NotificationSettingsUiModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FavouriteSearchResultFragment :
    BaseFragment<FavouriteSearchResultViewModel, FragmentFavouriteSearchResultBinding>() {
    override val mViewModel: FavouriteSearchResultViewModel by hiltNavGraphViewModels(R.id.favouriteSearchResultFragment)
    private val args: FavouriteSearchResultFragmentArgs by navArgs()
    private lateinit var adapter: FavouriteSearchItemAdapter
    override fun createViewBinding(inflater: LayoutInflater): FragmentFavouriteSearchResultBinding {
        return FragmentFavouriteSearchResultBinding.inflate(inflater)
    }

    private val TAG = "FavouriteSearchResultFragment"

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        when (args.type) {
            SearchType.HORSE_SEARCH -> {
                "\"${args.keyword}\" Search Results".apply { mViewBinding.tvTitleResult.text = this }
                mViewBinding.tvPushResult.text = getString(R.string.text_select_horse)
                val iconText = SpannableString(getString(R.string.text_oroshi_horse))
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) iconText.setSpan(
                    ImageSpan(
                        mContext, R.drawable.ic_start_selected, DynamicDrawableSpan.ALIGN_CENTER
                    ), 1, 2, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                ) else iconText.setSpan(
                    ImageSpanCenteredVertically(mContext, R.drawable.ic_start_selected),
                    1,
                    2,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                mViewBinding.tvIconResult.text = iconText

                adapter = FavouriteSearchItemAdapter(
                    addToFavCallback = { item ->
                        mViewBinding.viewUi.show()
                        (mContext as? FragmentActivity)?.blockUi(true)
                        mViewModel.getUrgentNotice().observe(viewLifecycleOwner) {
                            when (it.status) {
                                Status.LOADING -> {
                                    mViewBinding.progressIndicator.show()
                                }

                                Status.ERROR -> {
                                    (mContext as? FragmentActivity)?.blockUi(false)
                                    mViewBinding.progressIndicator.gone()
                                    mViewBinding.viewUi.gone()
                                    it.message?.let { msg ->
                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }

                                Status.SUCCESS -> {
                                    it.data?.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0018" }?.sys01value?.toIntOrNull()
                                        ?.let { maxValue ->
                                            mViewModel.getFavHorseList(Utils.getUserId(mContext))
                                                .observe(viewLifecycleOwner) { it1 ->
                                                    when (it1.status) {
                                                        Status.LOADING -> {}
                                                        Status.ERROR -> {
                                                            mViewBinding.progressIndicator.gone()
                                                            mViewBinding.viewUi.gone()
                                                            (mContext as? FragmentActivity)?.blockUi(false)
                                                            it1.message?.let { msg ->
                                                                Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                                            }
                                                        }

                                                        Status.SUCCESS -> {
                                                            it1.data?.let { list ->
                                                                mViewBinding.progressIndicator.gone()
                                                                if (list.size >= maxValue) {
                                                                    OverLimitFavDialogFragment.newInstance(
                                                                        FavAction.HORSE_ADD.value, maxValue
                                                                    ).show(childFragmentManager, null)
                                                                    val text =
                                                                        getString(R.string.text_over_30_horse).replace(
                                                                            "30 items", "${maxValue} items"
                                                                        )
                                                                    mViewBinding.tvCurrentList30.text = text
                                                                    mViewBinding.tvCurrentList30.show()
                                                                    mViewBinding.viewUi.gone()
                                                                    (mContext as? FragmentActivity)?.blockUi(false)
                                                                } else {
                                                                    FavouriteActionDialogFragment.newInstance(
                                                                        FavAction.HORSE_ADD_SEARCH_PAGE.value,
                                                                        itemId = item.blr ?: "",
                                                                        name = item.bna ?: "",
                                                                        url = item.url ?: ""
                                                                    ).show(childFragmentManager, null)
                                                                    mViewBinding.tvCurrentList30.gone()
                                                                }
                                                            } ?: run {
                                                                mViewBinding.progressIndicator.gone()
                                                                mViewBinding.viewUi.gone()
                                                                (mContext as? FragmentActivity)?.blockUi(false)
                                                            }
                                                        }
                                                    }
                                                }
                                        } ?: run {
                                        mViewBinding.progressIndicator.gone()
                                        mViewBinding.viewUi.gone()
                                        (mContext as? FragmentActivity)?.blockUi(false)
                                    }
                                }
                            }
                        }
                    },
                    viewDetailCallback = { item ->
                        requireActivity().blockUi(true)
                        ResultChangeFavouriteDialogFragment.newInstance(
                            FavAction.HORSE_VIEW_DETAIL.value,
                            itemId = item.blr ?: "",
                            name = item.bna ?: "",
                            url = item.url ?: ""
                        ).show(childFragmentManager, null)
                    },
                    isHorse = true
                )

                mViewBinding.rvSearchResult.itemAnimator = null
                mViewBinding.rvSearchResult.adapter = adapter
                mViewBinding.rvSearchResult.addItemDecoration(object : RecyclerView.ItemDecoration() {
                    private var mDivider = ResourcesCompat.getDrawable(resources, R.drawable.divider_race, null).also {
                        it?.setTint(Color.parseColor("#e6e6e6"))
                    }

                    override fun onDrawOver(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
                        val dividerLeft = resources.getDimension(R.dimen.margin_screen_horizontal).toInt()
                        val dividerRight =
                            parent.width - resources.getDimension(R.dimen.margin_screen_horizontal).toInt()
                        val childCount = parent.childCount
                        for (i in 0..childCount - 2) {
                            val child = parent.getChildAt(i)
                            val params = child.layoutParams as RecyclerView.LayoutParams
                            val dividerTop = child.bottom + params.bottomMargin
                            val dividerBottom = dividerTop + mDivider!!.intrinsicHeight
                            mDivider!!.setBounds(dividerLeft, dividerTop, dividerRight, dividerBottom)
                            mDivider!!.draw(c)
                        }
                    }
                })

                args.resultListOriginalSize.apply {
                    if (this > 50) mViewBinding.tvOver50Result.show()
                    else mViewBinding.tvOver50Result.gone()
                    "${this} heads".apply { mViewBinding.tvAmountResult.text = this }
                }

                args.resultList.toList().apply {
                    adapter.submitList(this)
                }

                mViewModel.getUrgentNotice().observe(viewLifecycleOwner) {
                    when (it.status) {
                        Status.LOADING -> {
                            mViewBinding.progressIndicator.show()
                            mViewBinding.viewUi.show()
                        }

                        Status.ERROR -> {
                            mViewBinding.progressIndicator.gone()
                            mViewBinding.viewUi.gone()
                            it.message?.let { msg ->
                                Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                            }
                        }

                        Status.SUCCESS -> {
                            it.data?.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0018" }?.sys01value?.toIntOrNull()
                                ?.let { maxValue ->
                                    mViewModel.getFavHorseList(Utils.getUserId(mContext))
                                        .observe(viewLifecycleOwner) { it1 ->
                                            when (it1.status) {
                                                Status.LOADING -> {}
                                                Status.ERROR -> {
                                                    mViewBinding.progressIndicator.gone()
                                                    mViewBinding.viewUi.gone()
                                                    it1.message?.let { msg ->
                                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                                    }
                                                }

                                                Status.SUCCESS -> {
                                                    mViewBinding.progressIndicator.gone()
                                                    mViewBinding.viewUi.gone()
                                                    it1.data?.let { list ->
                                                        if (list.size >= maxValue) {
                                                            val text =
                                                                getString(R.string.text_over_30_horse).replace(
                                                                    "30 items", "${maxValue} items"
                                                                )
                                                            mViewBinding.tvCurrentList30.text = text
                                                            mViewBinding.tvCurrentList30.show()
                                                        } else mViewBinding.tvCurrentList30.gone()
                                                        val idList = list.map { elem -> elem.blr }
                                                        val updatedList = adapter.currentList.toMutableList()
                                                        updatedList.forEachIndexed { index, elem ->
                                                            if (elem.blr in idList) updatedList[index] =
                                                                elem.copy(torokuzumi = "TRUE")
                                                            else updatedList[index] = elem.copy(torokuzumi = "FALSE")
                                                        }
                                                        adapter.submitList(updatedList)
                                                        mViewModel.resultList = updatedList
                                                    }
                                                }
                                            }
                                        }
                                } ?: run {
                                mViewBinding.progressIndicator.gone()
                                mViewBinding.viewUi.gone()
                            }
                        }
                    }
                }

            }

            SearchType.JOCKEY_SEARCH -> {
                "\"${args.keyword}\" Search Results".apply { mViewBinding.tvTitleResult.text = this }
                mViewBinding.tvPushResult.text = getString(R.string.text_select_jockey)
                val iconText = SpannableString(getString(R.string.text_oroshi_jockey))
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) iconText.setSpan(
                    ImageSpan(
                        mContext, R.drawable.ic_start_selected, DynamicDrawableSpan.ALIGN_CENTER
                    ), 1, 2, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                ) else iconText.setSpan(
                    ImageSpanCenteredVertically(mContext, R.drawable.ic_start_selected),
                    1,
                    2,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                mViewBinding.tvIconResult.text = iconText

                adapter = FavouriteSearchItemAdapter(
                    addToFavCallback = { item ->
                        mViewBinding.viewUi.show()
                        (mContext as? FragmentActivity)?.blockUi(true)
                        mViewModel.getUrgentNotice().observe(viewLifecycleOwner) {
                            when (it.status) {
                                Status.LOADING -> {
                                    mViewBinding.progressIndicator.show()
                                }

                                Status.ERROR -> {
                                    (mContext as? FragmentActivity)?.blockUi(false)
                                    mViewBinding.progressIndicator.gone()
                                    mViewBinding.viewUi.gone()
                                    it.message?.let { msg ->
                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }

                                Status.SUCCESS -> {
                                    it.data?.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0019" }?.sys01value?.toIntOrNull()
                                        ?.let { maxValue ->
                                            mViewModel.getJockeyList(Utils.getUserId(mContext))
                                                .observe(viewLifecycleOwner) { it1 ->
                                                    when (it1.status) {
                                                        Status.LOADING -> {}
                                                        Status.ERROR -> {
                                                            mViewBinding.progressIndicator.gone()
                                                            mViewBinding.viewUi.gone()
                                                            (mContext as? FragmentActivity)?.blockUi(false)
                                                            it1.message?.let { msg ->
                                                                Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                                            }
                                                        }

                                                        Status.SUCCESS -> {
                                                            it1.data?.let { list ->
                                                                mViewBinding.progressIndicator.gone()
                                                                if (list.size >= maxValue) {
                                                                    OverLimitFavDialogFragment.newInstance(
                                                                        FavAction.JOCKEY_ADD.value, maxValue
                                                                    ).show(childFragmentManager, null)
                                                                    val text =
                                                                        getString(R.string.text_over_30_jockey).replace(
                                                                            "30 items", "${maxValue} items"
                                                                        )
                                                                    mViewBinding.tvCurrentList30.text = text
                                                                    mViewBinding.tvCurrentList30.show()
                                                                    mViewBinding.viewUi.gone()
                                                                    (mContext as? FragmentActivity)?.blockUi(false)
                                                                } else {
                                                                    FavouriteActionDialogFragment.newInstance(
                                                                        FavAction.JOCKEY_ADD_SEARCH_PAGE.value,
                                                                        itemId = item.joccode ?: "",
                                                                        name = item.jon ?: "",
                                                                        url = (item.url ?: "") + "?CNAME=" + (item.param
                                                                            ?: "")
                                                                    ).show(childFragmentManager, null)
                                                                    mViewBinding.tvCurrentList30.gone()
                                                                }
                                                            } ?: run {
                                                                mViewBinding.progressIndicator.gone()
                                                                mViewBinding.viewUi.gone()
                                                                (mContext as? FragmentActivity)?.blockUi(false)
                                                            }
                                                        }
                                                    }
                                                }
                                        } ?: run {
                                        mViewBinding.progressIndicator.gone()
                                        mViewBinding.viewUi.gone()
                                        (mContext as? FragmentActivity)?.blockUi(false)
                                    }
                                }
                            }
                        }
                    },
                    viewDetailCallback = { item ->
                        (mContext as? FragmentActivity)?.blockUi(false)
                        ResultChangeFavouriteDialogFragment.newInstance(
                            FavAction.JOCKEY_VIEW_DETAIL.value,
                            itemId = item.joccode ?: "",
                            name = item.jon ?: "",
                            url = (item.url ?: "") + "?CNAME=" + (item.param ?: "")
                        ).show(childFragmentManager, null)
                    },
                    isHorse = false
                )

                args.resultListOriginalSize.apply {
                    if (this > 50) mViewBinding.tvOver50Result.show()
                    else mViewBinding.tvOver50Result.gone()
                    "${this} people".apply { mViewBinding.tvAmountResult.text = this }
                }

                args.resultList.toList().apply {
                    adapter.submitList(this)
                }

                mViewBinding.rvSearchResult.adapter = adapter
                mViewBinding.rvSearchResult.itemAnimator = null
                mViewBinding.rvSearchResult.addItemDecoration(object : RecyclerView.ItemDecoration() {
                    private var mDivider = ResourcesCompat.getDrawable(resources, R.drawable.divider_race, null).also {
                        it?.setTint(Color.parseColor("#e6e6e6"))
                    }

                    override fun onDrawOver(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
                        val dividerLeft = resources.getDimension(R.dimen.margin_screen_horizontal).toInt()
                        val dividerRight =
                            parent.width - resources.getDimension(R.dimen.margin_screen_horizontal).toInt()
                        val childCount = parent.childCount
                        for (i in 0..childCount - 2) {
                            val child = parent.getChildAt(i)
                            val params = child.layoutParams as RecyclerView.LayoutParams
                            val dividerTop = child.bottom + params.bottomMargin
                            val dividerBottom = dividerTop + mDivider!!.intrinsicHeight
                            mDivider!!.setBounds(dividerLeft, dividerTop, dividerRight, dividerBottom)
                            mDivider!!.draw(c)
                        }
                    }
                })

                mViewModel.getUrgentNotice().observe(viewLifecycleOwner) {
                    when (it.status) {
                        Status.LOADING -> {
                            mViewBinding.progressIndicator.show()
                            mViewBinding.viewUi.show()
                        }

                        Status.ERROR -> {
                            mViewBinding.progressIndicator.gone()
                            mViewBinding.viewUi.gone()
                            it.message?.let { msg ->
                                Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                            }
                        }

                        Status.SUCCESS -> {
                            it.data?.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0019" }?.sys01value?.toIntOrNull()
                                ?.let { maxValue ->
                                    mViewModel.getJockeyList(Utils.getUserId(mContext))
                                        .observe(viewLifecycleOwner) { it1 ->
                                            when (it1.status) {
                                                Status.LOADING -> {}
                                                Status.ERROR -> {
                                                    mViewBinding.progressIndicator.gone()
                                                    mViewBinding.viewUi.gone()
                                                    it1.message?.let { msg ->
                                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                                    }
                                                }

                                                Status.SUCCESS -> {
                                                    mViewBinding.progressIndicator.gone()
                                                    mViewBinding.viewUi.gone()
                                                    it1.data?.let { list ->
                                                        if (list.size >= maxValue) {
                                                            val text =
                                                                getString(R.string.text_over_30_jockey).replace(
                                                                    "30 items", "${maxValue} items"
                                                                )
                                                            mViewBinding.tvCurrentList30.text = text
                                                            mViewBinding.tvCurrentList30.show()
                                                        } else mViewBinding.tvCurrentList30.gone()
                                                        val idList = list.map { elem -> elem.joccode }
                                                        val updatedList = adapter.currentList.toMutableList()
                                                        updatedList.forEachIndexed { index, elem ->
                                                            if (elem.joccode in idList) updatedList[index] =
                                                                elem.copy(torokuzumi = "TRUE")
                                                            else updatedList[index] = elem.copy(torokuzumi = "FALSE")
                                                        }
                                                        adapter.submitList(updatedList)
                                                        mViewModel.resultList = updatedList
                                                    }
                                                }
                                            }
                                        }
                                } ?: run {
                                mViewBinding.progressIndicator.gone()
                                mViewBinding.viewUi.gone()
                            }
                        }
                    }
                }
            }
        }


        childFragmentManager.setFragmentResultListener(REQUEST_KEY, viewLifecycleOwner) { _, bundle ->
            val typeAction = bundle.getInt(FavouriteActionDialogFragment.ACTION_TYPE, -1)
            val itemId = bundle.getString(FavouriteActionDialogFragment.ITEM_ID, "")
            val name = bundle.getString(FavouriteActionDialogFragment.NAME, "")
            if (typeAction == FavAction.HORSE_ADD_SEARCH_PAGE.value) {
                isLoading = true
                (mContext as? FragmentActivity)?.blockUi(true)
                mViewBinding.progressIndicator.show()
                mViewModel.saveFavHorse(userId = Utils.getUserId(mContext), horseId = itemId)
                    .observe(viewLifecycleOwner) {
                        when (it.status) {
                            Status.LOADING -> {}
                            Status.ERROR -> {
                                mViewBinding.progressIndicator.gone()
                                mViewBinding.viewUi.gone()
                                (mContext as? FragmentActivity)?.blockUi(false)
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

                                                Status.SUCCESS -> value.data?.let { it2 ->
                                                    if (it2.success) {
                                                        it2.data?.let { settings ->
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
                                    mViewBinding.progressIndicator.gone()
                                    mViewBinding.viewUi.gone()
                                    viewLifecycleOwner.lifecycle.withResumed {
                                        ResultChangeFavouriteDialogFragment.newInstance(
                                            FavAction.HORSE_ADD_SEARCH_PAGE.value, itemId, name = name
                                        ).show(childFragmentManager, null)
                                    }
                                    adapter.currentList.indexOfFirst { elem -> elem.blr == itemId }.apply {
                                        if (this != -1) {
                                            val tempList = adapter.currentList.toMutableList()
                                            tempList[this] = tempList[this].copy(torokuzumi = "TRUE")
                                            adapter.submitList(tempList)
                                            mViewModel.resultList = tempList
                                        }
                                    }
                                    (mContext as? FragmentActivity)?.blockUi(false)
                                }
                            }
                        }
                    }
            } else if (typeAction == FavAction.JOCKEY_ADD_SEARCH_PAGE.value) {
                isLoading = true
                (mContext as? FragmentActivity)?.blockUi(true)
                mViewBinding.progressIndicator.show()
                mViewModel.saveFavJockey(userId = Utils.getUserId(mContext), jockeyId = itemId)
                    .observe(viewLifecycleOwner) {
                        when (it.status) {
                            Status.LOADING -> {}
                            Status.ERROR -> {
                                mViewBinding.progressIndicator.gone()
                                mViewBinding.viewUi.gone()
                                (mContext as? FragmentActivity)?.blockUi(false)
                                it.message?.let { msg ->
                                    Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                }
                            }

                            Status.SUCCESS -> {
                                viewLifecycleOwner.lifecycleScope.launch {
                                    delay(Constants.DELAY_SYNC)
                                    isLoading = false
                                    mViewBinding.progressIndicator.gone()
                                    mViewBinding.viewUi.gone()
                                    viewLifecycleOwner.lifecycle.withResumed {
                                        ResultChangeFavouriteDialogFragment.newInstance(
                                            FavAction.JOCKEY_ADD_SEARCH_PAGE.value, itemId, name = name
                                        ).show(childFragmentManager, null)
                                    }
                                    adapter.currentList.indexOfFirst { elem -> elem.joccode == itemId }.apply {
                                        if (this != -1) {
                                            val tempList = adapter.currentList.toMutableList()
                                            tempList[this] = tempList[this].copy(torokuzumi = "TRUE")
                                            adapter.submitList(tempList)
                                            mViewModel.resultList = tempList
                                        }
                                    }
                                    (mContext as? FragmentActivity)?.blockUi(false)
                                }
                            }
                        }
                    }
            } else {
                (mContext as? FragmentActivity)?.blockUi(false)
            }
        }

        childFragmentManager.setFragmentResultListener(ALLOW_TOUCH, viewLifecycleOwner) { _, bundle ->
            val allowTouch = bundle.getBoolean(ALLOW_TOUCH)
            if (allowTouch) {
                mViewBinding.viewUi.gone()
                (mContext as? FragmentActivity)?.blockUi(false)
            }
        }
    }

    override fun onDestroyView() {
        requireActivity().blockUi(false)
        super.onDestroyView()
    }

    override fun onResume() {
        super.onResume()
        mViewModel.resultList.apply {
            if (this.isNotEmpty()) adapter.submitList(this)
        }
    }

    inner class ImageSpanCenteredVertically(context: Context, @DrawableRes resId: Int) : ImageSpan(
        context, resId
    ) {
        override fun draw(
            canvas: Canvas,
            text: CharSequence?,
            start: Int,
            end: Int,
            x: Float,
            top: Int,
            y: Int,
            bottom: Int,
            paint: Paint
        ) {
            canvas.save()
            val transY = (bottom - top) / 2 - drawable.bounds.height() / 2
            canvas.translate(x, transY.toFloat())
            drawable.draw(canvas)
            canvas.restore()
        }
    }

}