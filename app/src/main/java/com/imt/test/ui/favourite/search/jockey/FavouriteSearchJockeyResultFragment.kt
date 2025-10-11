package com.imt.test.ui.favourite.search.jockey

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.text.style.TypefaceSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.children
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import androidx.navigation.fragment.navArgs
import com.google.android.material.chip.Chip
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.extension.gone
import com.imt.test.common.extension.show
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.FavAction
import com.imt.test.common.util.Utils
import com.imt.test.common.util.blockUi
import com.imt.test.common.util.searchInitialPairList
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentFavouriteSearchJockeyResultBinding
import com.imt.test.ui.favourite.*
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.FavouriteItemUiModel
import com.imt.test.ui.models.NotificationSettingsUiModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FavouriteSearchJockeyResultFragment :
    BaseFragment<FavouriteSearchJockeyResultViewModel, FragmentFavouriteSearchJockeyResultBinding>() {
    private val args: FavouriteSearchJockeyResultFragmentArgs by navArgs()
    private var chipList = mutableListOf<Chip>()
    private lateinit var adapter: FavouriteSearchJockeyItemAdapter
    private var prevIdx = -1

    override val mViewModel: FavouriteSearchJockeyResultViewModel by hiltNavGraphViewModels(R.id.favouriteSearchJockeyResultFragment)

    override fun createViewBinding(inflater: LayoutInflater): FragmentFavouriteSearchJockeyResultBinding {
        return FragmentFavouriteSearchJockeyResultBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = FavouriteSearchJockeyItemAdapter(addToFavCallback = ::addToFav, viewDetailCallback = ::viewDetail)
        mViewBinding.rvJockeyList.itemAnimator = null
        mViewBinding.rvJockeyList.adapter = adapter

        mViewModel.jockeyList.observe(viewLifecycleOwner) {
            adapter.submitList(it)
        }

        chipList.apply {
            clear()
            mViewBinding.clSearchJockeyResult.children.forEach {
                if (it is Chip) chipList.add(it)
            }
        }

        setUpChip(mViewBinding.chipSearchA, 0)
        setUpChip(mViewBinding.chipSearchKa, 1)
        setUpChip(mViewBinding.chipSearchSa, 2)
        setUpChip(mViewBinding.chipSearchTa, 3)
        setUpChip(mViewBinding.chipSearchNa, 4)
        setUpChip(mViewBinding.chipSearchHa, 5)
        setUpChip(mViewBinding.chipSearchMa, 6)
        setUpChip(mViewBinding.chipSearchYa, 7)
        setUpChip(mViewBinding.chipSearchRa, 8)
        setUpChip(mViewBinding.chipSearchWa, 9)

        if (prevIdx == -1) {
            when (args.index) {
                0 -> mViewBinding.chipSearchA.isChecked = true
                1 -> mViewBinding.chipSearchKa.isChecked = true
                2 -> mViewBinding.chipSearchSa.isChecked = true
                3 -> mViewBinding.chipSearchTa.isChecked = true
                4 -> mViewBinding.chipSearchNa.isChecked = true
                5 -> mViewBinding.chipSearchHa.isChecked = true
                6 -> mViewBinding.chipSearchMa.isChecked = true
                7 -> mViewBinding.chipSearchYa.isChecked = true
                8 -> mViewBinding.chipSearchRa.isChecked = true
                9 -> mViewBinding.chipSearchWa.isChecked = true
            }
        }

        childFragmentManager.setFragmentResultListener(REQUEST_KEY, viewLifecycleOwner) { _, bundle ->
            val typeAction = bundle.getInt(FavouriteActionDialogFragment.ACTION_TYPE, -1)
            val itemId = bundle.getString(FavouriteActionDialogFragment.ITEM_ID, "")
            val name = bundle.getString(FavouriteActionDialogFragment.NAME, "")

            if (typeAction == FavAction.JOCKEY_ADD_SEARCH_PAGE.value) {
                isLoading = true
                requireActivity().blockUi(true)
                mViewBinding.progressIndicator.show()
                mViewModel.saveFavJockey(userId = Utils.getUserId(mContext), jockeyId = itemId)
                    .observe(viewLifecycleOwner) {
                        when (it.status) {
                            Status.LOADING -> {}
                            Status.ERROR -> {
                                mViewBinding.progressIndicator.gone()
                                mViewBinding.viewUi.gone()
                                requireActivity().blockUi(false)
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
                                                    Log.e(
                                                        "FavouriteSearchJockeyResultFragment",
                                                        value.message.toString()
                                                    )
                                                    removeObserver(this)
                                                }

                                                Status.SUCCESS -> value.data?.let { it2 ->
                                                    if (it2.success) {
                                                        it2.data?.let { settings ->
                                                            // PUSHFAVJOC
                                                            "64${itemId.padStart(10, '0')}".apply innerApply@{
                                                                if (settings.favJoc == "1") Utils.subScribeToTopic(
                                                                    this@innerApply,
                                                                    "FavouriteSearchJockeyResultFragment"
                                                                )
                                                            }
                                                            removeObserver(this)
                                                        } ?: { removeObserver(this) }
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
                                            FavAction.JOCKEY_ADD_SEARCH_PAGE.value, itemId, name = name
                                        ).show(childFragmentManager, null)
                                    }
                                    val tempList = adapter.currentList.flatMap { elem -> elem.second }.toMutableList()
                                    tempList.indexOfFirst { elem -> elem.joccode == itemId }.apply {
                                        tempList[this] = tempList[this].copy(torokuzumi = "TRUE")
                                        mViewModel.setData(tempList.groupBy { elem -> elem.initial ?: "" }.toList())
//                                        mViewModel.resultList = tempList.groupBy { elem -> elem.initial ?: "" }.toList()
//                                        adapter.submitList(mViewModel.resultList)
                                    }
                                    requireActivity().blockUi(false)
                                }
                            }
                        }
                    }
            } else {
                requireActivity().blockUi(false)
            }
        }

        childFragmentManager.setFragmentResultListener(ALLOW_TOUCH, viewLifecycleOwner) { _, bundle ->
            val allowTouch = bundle.getBoolean(ALLOW_TOUCH)
            if (allowTouch) {
                mViewBinding.viewUi.gone()
                requireActivity().blockUi(false)
            }
        }

//        mViewBinding.chipGroupSearchResult.apply {
//            setOnCheckedStateChangeListener { group, _ ->
//                val checkedId = group.checkedChipId
//                group.children.forEach { item ->
//                    val chip = item as Chip
//                    val ss = SpannableString(item.text)
//                    if (chip.id != checkedId) {
//                        ss.setSpan(
//                            ForegroundColorSpan(
//                                resources.getColor(R.color.colorPrimary, null)
//                            ), 0, 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE
//                        )
//                        ss.setSpan(
//                            ForegroundColorSpan(
//                                resources.getColor(R.color.text_primary_color, null)
//                            ), 1, 2, Spannable.SPAN_EXCLUSIVE_INCLUSIVE
//                        )
//                        ss.setSpan(AbsoluteSizeSpan(22, true), 0, 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
//                        ss.setSpan(StyleSpan(Typeface.BOLD), 0, 2, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
//                    } else {
//                        ss.setSpan(
//                            ForegroundColorSpan(
//                                Color.WHITE
//                            ), 0, 2, Spannable.SPAN_INCLUSIVE_INCLUSIVE
//                        )
//                        ss.setSpan(AbsoluteSizeSpan(22, true), 0, 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
//                        ss.setSpan(StyleSpan(Typeface.BOLD), 0, 2, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
//                    }
//                    chip.text = ss
//                }
//            }
//            when (args.index) {
//                0 -> this.check(mViewBinding.chipSearchA.id)
//                1 -> this.check(mViewBinding.chipSearchKa.id)
//                2 -> this.check(mViewBinding.chipSearchSa.id)
//                3 -> this.check(mViewBinding.chipSearchTa.id)
//                4 -> this.check(mViewBinding.chipSearchNa.id)
//                5 -> this.check(mViewBinding.chipSearchHa.id)
//                6 -> this.check(mViewBinding.chipSearchMa.id)
//                7 -> this.check(mViewBinding.chipSearchYa.id)
//                8 -> this.check(mViewBinding.chipSearchRa.id)
//                9 -> this.check(mViewBinding.chipSearchWa.id)
//            }
//        }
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
                                                    mViewBinding.tvOverlimitJockeyResult.text = text
                                                    mViewBinding.tvOverlimitJockeyResult.show()
                                                } else mViewBinding.tvOverlimitJockeyResult.gone()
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

    @SuppressLint("ClickableViewAccessibility")
    private fun setUpChip(chip: Chip, idx: Int) {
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
            ss.setSpan(
                TypefaceSpan(
                    Typeface.create(ResourcesCompat.getFont(mContext, R.font.fonts), Typeface.BOLD)
                ),
                0, 2,
                Spannable.SPAN_INCLUSIVE_INCLUSIVE
            )
            ss.setSpan(AbsoluteSizeSpan(22, true), 0, 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
            ss.setSpan(AbsoluteSizeSpan(15, true), 1, 2, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
            chip.text = ss

            chip.setOnCheckedChangeListener { buttonView, isChecked ->
                val ss = SpannableString(buttonView.text)
                if (isChecked) {
                    prevIdx = idx
                    ss.setSpan(
                        ForegroundColorSpan(
                            Color.WHITE
                        ), 0, 2, Spannable.SPAN_INCLUSIVE_INCLUSIVE
                    )
                    ss.setSpan(AbsoluteSizeSpan(22, true), 0, 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    ss.setSpan(AbsoluteSizeSpan(15, true), 1, 2, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    ss.setSpan(
                        TypefaceSpan(
                            Typeface.create(ResourcesCompat.getFont(mContext, R.font.fonts), Typeface.BOLD)
                        ),
                        0, 2,
                        Spannable.SPAN_INCLUSIVE_INCLUSIVE
                    )
                    retrieveInitialList(it.second)
                } else {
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
                    ss.setSpan(AbsoluteSizeSpan(22, true), 0, 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    ss.setSpan(AbsoluteSizeSpan(15, true), 1, 2, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    ss.setSpan(
                        TypefaceSpan(
                            Typeface.create(ResourcesCompat.getFont(mContext, R.font.fonts), Typeface.BOLD)
                        ),
                        0, 2,
                        Spannable.SPAN_INCLUSIVE_INCLUSIVE
                    )
                }
                buttonView.text = ss
            }
        }

        chip.setOnTouchListener { v, event ->
            val currentSelectedChip = chipList.firstOrNull { elem -> elem.isChecked }
            currentSelectedChip?.let {
                if (event.action == MotionEvent.ACTION_DOWN) {
                    if (v.id == it.id) {
                        true
                    } else {
                        it.isChecked = false
                        false
                    }
                } else true
            } ?: run {
                false
            }
        }
    }

    private fun retrieveInitialList(value: String) {
        mViewModel.searchJockey(userId = Utils.getUserId(mContext), param = value)
            .observe(viewLifecycleOwner) {
                when (it.status) {
                    Status.LOADING -> {
                        mViewBinding.progressIndicator.show()
                        requireActivity().blockUi(true)
                    }

                    Status.ERROR -> {
                        it.message?.let { msg ->
                            Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                        }
                        mViewBinding.progressIndicator.gone()
                        requireActivity().blockUi(false)
                    }

                    Status.SUCCESS -> {
                        mViewBinding.progressIndicator.gone()
                        requireActivity().blockUi(false)
                        it.data?.let { list ->
                            mViewModel.setData(list.groupBy { elem -> elem.initial ?: "" }.toList())
//                            mViewModel.resultList = list.groupBy { elem -> elem.initial ?: "" }.toList()
//                            adapter.submitList(mViewModel.resultList)
                        }
                    }
                }
            }
    }

    private fun addToFav(item: FavouriteItemUiModel) {
        mViewBinding.viewUi.show()
        requireActivity().blockUi(true)
        mViewModel.getUrgentNotice().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.progressIndicator.show()
                }

                Status.ERROR -> {
                    requireActivity().blockUi(false)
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
                                            requireActivity().blockUi(false)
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
                                                    mViewBinding.viewUi.gone()
                                                    requireActivity().blockUi(false)
                                                    val text =
                                                        getString(R.string.text_over_30_jockey).replace(
                                                            "30 items", "${maxValue} items"
                                                        )
                                                    mViewBinding.tvOverlimitJockeyResult.text = text
                                                    mViewBinding.tvOverlimitJockeyResult.show()
                                                } else {
                                                    mViewBinding.tvOverlimitJockeyResult.gone()
                                                    FavouriteActionDialogFragment.newInstance(
                                                        FavAction.JOCKEY_ADD_SEARCH_PAGE.value,
                                                        itemId = item.joccode ?: "",
                                                        name = item.jon ?: "",
                                                        url = (item.url ?: "") + "?CNAME=" + (item.param
                                                            ?: "")
                                                    ).show(childFragmentManager, null)
                                                }
                                            } ?: run {
                                                mViewBinding.progressIndicator.gone()
                                                mViewBinding.viewUi.gone()
                                                requireActivity().blockUi(false)
                                            }
                                        }
                                    }
                                }
                        } ?: run {
                        mViewBinding.progressIndicator.gone()
                        mViewBinding.viewUi.gone()
                        requireActivity().blockUi(false)
                    }
                }
            }
        }

    }

    private fun viewDetail(item: FavouriteItemUiModel) {
        requireActivity().blockUi(false)
        ResultChangeFavouriteDialogFragment.newInstance(
            FavAction.JOCKEY_VIEW_DETAIL.value,
            itemId = item.joccode ?: "",
            name = item.jon ?: "",
            url = (item.url ?: "") + "?CNAME=" + (item.param ?: "")
        ).show(childFragmentManager, null)
    }

    override fun onDestroyView() {
        requireActivity().blockUi(false)
        super.onDestroyView()
    }
}