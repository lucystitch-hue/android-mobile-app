package com.imt.test.ui.favourite.list

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.core.content.res.ResourcesCompat
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.extension.gone
import com.imt.test.common.extension.show
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.ui.SwipeControllerActions
import com.imt.test.common.util.FavAction
import com.imt.test.common.util.SearchType
import com.imt.test.common.util.Utils
import com.imt.test.common.util.blockUi
import com.imt.test.common.util.navigateSafely
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentFavouriteListBinding
import com.imt.test.ui.favourite.FavouriteActionDialogFragment
import com.imt.test.ui.favourite.MultipleDeletionDialogFragment
import com.imt.test.ui.favourite.MultipleDeletionResultDialogFragment
import com.imt.test.ui.favourite.REQUEST_KEY
import com.imt.test.ui.favourite.ResultChangeFavouriteDialogFragment
import com.imt.test.ui.favourite.SwipeControllerFav
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FavouriteListFragment : BaseFragment<FavouriteListViewModel, FragmentFavouriteListBinding>() {
    override val mViewModel: FavouriteListViewModel by hiltNavGraphViewModels(R.id.favouriteListFragment)
    private val args: FavouriteListFragmentArgs by navArgs()
    private lateinit var adapter: FavouriteItemAdapter
    private lateinit var itemTouchHelper: ItemTouchHelper
    private lateinit var swipeController: SwipeControllerFav
    private var prevIdx: Int = -1
    var isExpanded = false
    private val TAG = "FavouriteListFragment"

    override fun createViewBinding(inflater: LayoutInflater): FragmentFavouriteListBinding {
        return FragmentFavouriteListBinding.inflate(inflater)
    }


    @SuppressLint("NotifyDataSetChanged")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mViewModel.dataList.observe(viewLifecycleOwner) {
            adapter.setList(it.toMutableList())
            mViewBinding.textView91.text.toString().replaceBefore('/', adapter.currentList.size.toString()).apply {
                mViewBinding.textView91.text = this
            }
        }

        mViewModel.countSelected.observe(viewLifecycleOwner) {
            if (it == 0) {
                mViewBinding.btDeleteSelected.apply {
                    text = getString(R.string.text_delete_selected_items_none)
                    icon = null
                }
            } else {
                mViewBinding.btDeleteSelected.icon =
                    ResourcesCompat.getDrawable(resources, R.drawable.ic_checkbox_unchecked_fav, null)
                if (mViewBinding.materialButtonToggleGroup.checkedButtonId == mViewBinding.btHorse.id)
                    mViewBinding.btDeleteSelected.text = getString(R.string.text_delete_selected_items_horse)
                else if (mViewBinding.materialButtonToggleGroup.checkedButtonId == mViewBinding.btJockey.id)
                    mViewBinding.btDeleteSelected.text = getString(R.string.text_delete_selected_items_jockey)
            }
            if (adapter.currentList.isEmpty()) mViewBinding.btSelectAll.text = getString(R.string.text_select_all_items)
            else mViewBinding.btSelectAll.text =
                if (it == adapter.currentList.size) getString(R.string.text_clear_selected_items) else getString(R.string.text_select_all_items)
        }

        setUpRecyclerView()

        mViewBinding.btMultipleDelete.setOnClickListener {
            if (::swipeController.isInitialized) swipeController.unDraw()
            isExpanded = true
            it.visibility = View.GONE
            itemTouchHelper.attachToRecyclerView(null)
            mViewBinding.btSelectAll.visibility = View.VISIBLE
            mViewBinding.btDeleteSelected.visibility = View.VISIBLE
            adapter.setList(adapter.currentList.map { elem -> elem.copy(isSelected = false) }.toMutableList())
            mViewBinding.btDeleteSelected.setOnClickListener {
                val size = adapter.currentList.filter { elem -> elem.isSelected == true }.size
                if (size == 0) resetExpansion()
                else {
                    requireActivity().blockUi(true)
                    mViewBinding.viewUi.visibility = View.VISIBLE
                    mViewBinding.materialButtonToggleGroup.checkedButtonId.apply {
                        if (this == mViewBinding.btHorse.id) MultipleDeletionDialogFragment.newInstance(
                            amount = adapter.currentList.filter { elem -> elem.isSelected == true }.size,
                            faveTypeAction = FavAction.HORSE_DELETE_FAV_PAGE.value
                        ).show(childFragmentManager, null)
                        else if (this == mViewBinding.btJockey.id) MultipleDeletionDialogFragment.newInstance(
                            amount = adapter.currentList.filter { elem -> elem.isSelected == true }.size,
                            faveTypeAction = FavAction.JOCKEY_DELETE_FAV_PAGE.value
                        ).show(childFragmentManager, null)
                    }
                    viewLifecycleOwner.lifecycleScope.launch {
                        delay(Constants.DELAY_RESUME)
                        requireActivity().blockUi(false)
                        mViewBinding.viewUi.visibility = View.GONE
                    }
                }
            }

            mViewBinding.btSelectAll.setOnClickListener {
                if (adapter.currentList.find { elem -> elem.isSelected == false } != null) {
                    adapter.setList(adapter.currentList.map { elem -> elem.copy(isSelected = true) }.toMutableList())
                } else {
                    adapter.setList(adapter.currentList.map { elem -> elem.copy(isSelected = false) }.toMutableList())
                }
            }
        }

        mViewBinding.btTop10.setOnClickListener {
            findNavController().navigateSafely(FavouriteListFragmentDirections.actionFavouriteListFragmentToTopTenFragment())
        }

        mViewModel.lastBtnStateValue.apply {
            if (this == 0) {
                mViewBinding.btTop10.isEnabled = false
                mViewBinding.btTop10.backgroundTintList = ColorStateList.valueOf(
                    resources.getColor(R.color.button_disable, null)
                )
            } else if (this == 1) {
                mViewBinding.btTop10.isEnabled = true
                mViewBinding.btTop10.backgroundTintList = ColorStateList.valueOf(
                    resources.getColor(R.color.bg_type_blue, null)
                )
            }
        }

        mViewBinding.materialButtonToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) when (checkedId) {
                mViewBinding.btHorse.id -> {
                    swipeController.unDraw()
                    mViewBinding.tvTittleFav.text = getString(R.string.button_fav_add_horse_success)
                    mViewBinding.btDeleteSelected.text = getString(R.string.text_delete_selected_items_horse)
                    mViewModel.getUrgentNotice().observe(viewLifecycleOwner) {
                        when (it.status) {
                            Status.LOADING -> {
                                mViewBinding.progressIndicatorFav.show()
                                requireActivity().blockUi(true)
                                mViewBinding.viewUi.show()
                            }

                            Status.ERROR -> {
                                requireActivity().blockUi(false)
                                mViewBinding.progressIndicatorFav.hide()
                                mViewBinding.viewUi.gone()
                                it.message?.let { msg ->
                                    Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                }
                                mViewModel.setData(emptyList())
                            }

                            Status.SUCCESS -> {
                                it.data?.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0018" }?.sys01value?.let { max ->
                                    mViewModel.getHorseList(Utils.getUserId(mContext))
                                        .observe(viewLifecycleOwner) { it1 ->
                                            when (it1.status) {
                                                Status.LOADING -> {}
                                                Status.ERROR -> {
                                                    requireActivity().blockUi(false)
                                                    mViewBinding.progressIndicatorFav.hide()
                                                    mViewBinding.viewUi.gone()
                                                    it1.message?.let { msg ->
                                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                                    }
                                                }

                                                Status.SUCCESS -> it1.data?.let { result ->
                                                    "${result.size}/$max".apply { mViewBinding.textView91.text = this }
                                                    mViewModel.setData(result)
                                                    requireActivity().blockUi(false)
                                                    mViewBinding.progressIndicatorFav.hide()
                                                    mViewBinding.viewUi.gone()
                                                } ?: run {
                                                    requireActivity().blockUi(false)
                                                    mViewBinding.progressIndicatorFav.hide()
                                                    mViewBinding.viewUi.gone()
                                                }
                                            }
                                        }
                                } ?: run {
                                    requireActivity().blockUi(false)
                                    mViewBinding.progressIndicatorFav.hide()
                                    mViewBinding.viewUi.gone()
                                }
                                it.data?.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0020" }?.sys01value?.let { value ->
                                    if (value == "0") {
                                        mViewModel.lastBtnStateValue = 0
                                        mViewBinding.btTop10.isEnabled = false
                                        mViewBinding.btTop10.backgroundTintList = ColorStateList.valueOf(
                                            resources.getColor(R.color.button_disable, null)
                                        )
                                    } else if (value == "1") {
                                        mViewBinding.btTop10.isEnabled = true
                                        mViewModel.lastBtnStateValue = 1
                                        mViewBinding.btTop10.backgroundTintList = ColorStateList.valueOf(
                                            resources.getColor(R.color.bg_type_blue, null)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    mViewBinding.btTop10.visibility = View.VISIBLE
                    mViewBinding.btFavSearch.setOnClickListener {
                        findNavController().navigateSafely(
                            FavouriteListFragmentDirections.actionFavouriteListFragmentToFavouriteSearchFragment(
                                SearchType.HORSE_SEARCH
                            )
                        )
                    }
                    prevIdx = 0
                    resetExpansion(false)
                }

                mViewBinding.btJockey.id -> {
                    swipeController.unDraw()
                    mViewBinding.tvTittleFav.text = getString(R.string.button_fav_add_jockey_success)
                    mViewBinding.btDeleteSelected.text = getString(R.string.text_delete_selected_items_jockey)
                    mViewBinding.btTop10.visibility = View.GONE
                    mViewModel.getUrgentNotice().observe(viewLifecycleOwner) {
                        when (it.status) {
                            Status.LOADING -> {
                                mViewBinding.progressIndicatorFav.show()
                                requireActivity().blockUi(true)
                                mViewBinding.viewUi.show()
                            }

                            Status.ERROR -> {
                                requireActivity().blockUi(false)
                                mViewBinding.progressIndicatorFav.hide()
                                mViewBinding.viewUi.gone()
                                it.message?.let { msg ->
                                    Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                }
                                mViewModel.setData(emptyList())
                            }

                            Status.SUCCESS -> {
                                it.data?.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0019" }?.sys01value?.let { max ->
                                    mViewModel.getJockeyList(Utils.getUserId(mContext))
                                        .observe(viewLifecycleOwner) { it1 ->
                                            when (it1.status) {
                                                Status.LOADING -> {}
                                                Status.ERROR -> {
                                                    requireActivity().blockUi(false)
                                                    mViewBinding.progressIndicatorFav.hide()
                                                    mViewBinding.viewUi.gone()
                                                    it1.message?.let { msg ->
                                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                                    }
                                                }

                                                Status.SUCCESS -> it1.data?.let { result ->
                                                    "${result.size}/$max".apply { mViewBinding.textView91.text = this }
                                                    mViewModel.setData(result)
                                                    requireActivity().blockUi(false)
                                                    mViewBinding.progressIndicatorFav.hide()
                                                    mViewBinding.viewUi.gone()
                                                } ?: run {
                                                    requireActivity().blockUi(false)
                                                    mViewBinding.progressIndicatorFav.hide()
                                                    mViewBinding.viewUi.gone()
                                                }
                                            }
                                        }
                                } ?: run {
                                    requireActivity().blockUi(false)
                                    mViewBinding.progressIndicatorFav.hide()
                                    mViewBinding.viewUi.gone()
                                }
                            }
                        }
                    }
                    mViewBinding.btFavSearch.setOnClickListener {
                        findNavController().navigateSafely(
                            FavouriteListFragmentDirections.actionFavouriteListFragmentToFavouriteSearchJockeyFragment()
                        )
                    }
                    prevIdx = 1
                    resetExpansion(false)
                }
            }
        }

        childFragmentManager.setFragmentResultListener(REQUEST_KEY, viewLifecycleOwner) { _, bundle ->
            val typeAction = bundle.getInt(FavouriteActionDialogFragment.ACTION_TYPE, -1)
            val itemId = bundle.getString(FavouriteActionDialogFragment.ITEM_ID, "")
            val name = bundle.getString(FavouriteActionDialogFragment.NAME, "")
            when (typeAction) {
                FavAction.HORSE_DELETE_FAV_PAGE.value -> {
                    isLoading = true
                    requireActivity().blockUi(true)
                    mViewBinding.progressIndicatorFav.show()
                    mViewModel.deleteFavHorse(userId = Utils.getUserId(mContext), horseId = itemId)
                        .observe(viewLifecycleOwner) {
                            when (it.status) {
                                Status.LOADING -> {}
                                Status.ERROR -> {
                                    isLoading = false
                                    mViewBinding.progressIndicatorFav.hide()
                                    requireActivity().blockUi(false)
                                    it.message?.let { msg ->
                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }

                                Status.SUCCESS -> {
                                    it.data?.let { result ->
                                        Utils.unSubscribeFromTopic("61$itemId", TAG)
                                        Utils.unSubscribeFromTopic("62$itemId", TAG)
                                        Utils.unSubscribeFromTopic("63$itemId", TAG)
                                        viewLifecycleOwner.lifecycleScope.launch {
                                            delay(Constants.DELAY_SYNC)
                                            isLoading = false
                                            mViewBinding.progressIndicatorFav.hide()
                                            requireActivity().blockUi(false)
                                            mViewModel.setData(result)
                                            viewLifecycleOwner.lifecycle.withResumed {
                                                FavouriteActionDialogFragment.newInstance(
                                                    FavAction.HORSE_DELETE_FAV_PAGE_SUCCESS.value, name = name
                                                ).show(childFragmentManager, null)
                                            }
                                            resetButtonText()
                                        }
                                    } ?: run {
                                        isLoading = false
                                        mViewBinding.progressIndicatorFav.hide()
                                        requireActivity().blockUi(false)
                                    }
                                }
                            }
                        }
                }

                FavAction.JOCKEY_DELETE_FAV_PAGE.value -> {
                    isLoading = true
                    requireActivity().blockUi(true)
                    mViewBinding.progressIndicatorFav.show()
                    mViewModel.deleteFavJockey(userId = Utils.getUserId(mContext), jockeyId = itemId)
                        .observe(viewLifecycleOwner) {
                            when (it.status) {
                                Status.LOADING -> {}
                                Status.ERROR -> {
                                    isLoading = false
                                    mViewBinding.progressIndicatorFav.hide()
                                    requireActivity().blockUi(false)
                                    it.message?.let { msg ->
                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }

                                Status.SUCCESS -> {
                                    it.data?.let { result ->
                                        Utils.unSubscribeFromTopic("64${itemId.padStart(10, '0')}", TAG)
                                        viewLifecycleOwner.lifecycleScope.launch {
                                            delay(Constants.DELAY_SYNC)
                                            isLoading = false
                                            mViewBinding.progressIndicatorFav.hide()
                                            requireActivity().blockUi(false)
                                            mViewModel.setData(result)
                                            viewLifecycleOwner.lifecycle.withResumed {
                                                FavouriteActionDialogFragment.newInstance(
                                                    FavAction.JOCKEY_DELETE_FAV_PAGE_SUCCESS.value, name = name
                                                ).show(childFragmentManager, null)
                                            }
                                            resetButtonText()
                                        }
                                    } ?: run {
                                        isLoading = false
                                        mViewBinding.progressIndicatorFav.hide()
                                        requireActivity().blockUi(false)
                                    }
                                }
                            }
                        }
                }
            }

            val idx = bundle.getInt(ResultChangeFavouriteDialogFragment.INDEX, -1)
            if (idx == 0) mViewBinding.materialButtonToggleGroup.check(mViewBinding.btHorse.id)
            else if (idx == 1) mViewBinding.materialButtonToggleGroup.check(mViewBinding.btJockey.id)

            val shouldDeleteMultiple = bundle.getBoolean(MultipleDeletionDialogFragment.MULTIPLE_DELETE, false)
            val amount = bundle.getInt(MultipleDeletionDialogFragment.AMOUNT_TO_BE_DELETED, 0)
            if (shouldDeleteMultiple) {
                adapter.currentList.filter { elem -> elem.isSelected == true }.apply {
                    if (this.isEmpty()) {
                        resetExpansion()
                        requireActivity().blockUi(false)
                    } else {
                        isLoading = true
                        requireActivity().blockUi(true)
                        mViewBinding.progressIndicatorFav.show()
                        if (mViewBinding.materialButtonToggleGroup.checkedButtonId == mViewBinding.btHorse.id) {
                            val ids = this.joinToString(separator = "_") { elem -> elem.blr ?: "" }
                            mViewModel.deleteMultipleFavHorses(userId = Utils.getUserId(mContext), horseIds = ids)
                                .observe(viewLifecycleOwner) {
                                    when (it.status) {
                                        Status.LOADING -> {}
                                        Status.ERROR -> {
                                            isLoading = false
                                            requireActivity().blockUi(false)
                                            mViewBinding.progressIndicatorFav.hide()
                                            it.message?.let { msg ->
                                                Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                            }
                                        }

                                        Status.SUCCESS -> {
                                            it.data?.let { result ->
                                                viewLifecycleOwner.lifecycleScope.launch {
                                                    delay(Constants.DELAY_TICKET_DELETION)
                                                    resetExpansion()
                                                    isLoading = false
                                                    mViewBinding.progressIndicatorFav.hide()
                                                    mViewModel.setData(result)
                                                    requireActivity().blockUi(false)
                                                    viewLifecycleOwner.lifecycle.withResumed {
                                                        MultipleDeletionResultDialogFragment.newInstance(
                                                            amount = amount,
                                                            faveTypeAction = FavAction.HORSE_DELETE_FAV_PAGE.value
                                                        ).show(childFragmentManager, null)
                                                    }
                                                    resetButtonText()
                                                }
                                                this.forEach { elem ->
                                                    Utils.unSubscribeFromTopic("61${elem.blr ?: ""}", TAG)
                                                    Utils.unSubscribeFromTopic("62${elem.blr ?: ""}", TAG)
                                                    Utils.unSubscribeFromTopic("63${elem.blr ?: ""}", TAG)
                                                }
                                            } ?: run {
                                                resetExpansion()
                                                isLoading = false
                                                requireActivity().blockUi(false)
                                                mViewBinding.progressIndicatorFav.hide()
                                                it.message?.let { msg ->
                                                    Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    }
                                }
                        } else if (mViewBinding.materialButtonToggleGroup.checkedButtonId == mViewBinding.btJockey.id) {
                            val ids = this.joinToString(separator = "_") { elem -> elem.joccode ?: "" }
                            mViewModel.deleteMultipleFavJockeys(userId = Utils.getUserId(mContext), jockeyIds = ids)
                                .observe(viewLifecycleOwner) {
                                    when (it.status) {
                                        Status.LOADING -> {}
                                        Status.ERROR -> {
                                            isLoading = false
                                            requireActivity().blockUi(false)
                                            mViewBinding.progressIndicatorFav.hide()
                                            it.message?.let { msg ->
                                                Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                            }
                                        }

                                        Status.SUCCESS -> {
                                            it.data?.let { result ->
                                                viewLifecycleOwner.lifecycleScope.launch {
                                                    delay(Constants.DELAY_TICKET_DELETION)
                                                    resetExpansion()
                                                    isLoading = false
                                                    mViewBinding.progressIndicatorFav.hide()
                                                    mViewModel.setData(result)
                                                    requireActivity().blockUi(false)
                                                    viewLifecycleOwner.lifecycle.withResumed {
                                                        MultipleDeletionResultDialogFragment.newInstance(
                                                            amount = amount,
                                                            faveTypeAction = FavAction.JOCKEY_DELETE_FAV_PAGE.value
                                                        ).show(childFragmentManager, null)
                                                    }
                                                    resetButtonText()
                                                }
                                                this.forEach { elem ->
                                                    Utils.unSubscribeFromTopic(
                                                        "64${
                                                            (elem.joccode ?: "").padStart(
                                                                10,
                                                                '0'
                                                            )
                                                        }", TAG
                                                    )
                                                }
                                            } ?: run {
                                                resetExpansion()
                                                isLoading = false
                                                requireActivity().blockUi(false)
                                                mViewBinding.progressIndicatorFav.hide()
                                                it.message?.let { msg ->
                                                    Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    }
                                }
                        }
                    }
                }
            }
        }
    }

    private fun revertSwipe(index: Int) {
        itemTouchHelper.attachToRecyclerView(null)
        adapter.notifyItemChanged(index)
        itemTouchHelper.attachToRecyclerView(mViewBinding.recyclerView)
    }

    private fun setUpRecyclerView() {
        adapter = FavouriteItemAdapter(
            isHorse = { mViewBinding.materialButtonToggleGroup.checkedButtonId == mViewBinding.btHorse.id },
            selectionCountChange = {
                adapter.currentList.filter { elem -> elem.isSelected == true }.size.apply {
                    mViewModel.setCountSelected(this)
                }
            }
        )
        mViewBinding.recyclerView.adapter = adapter
        mViewBinding.recyclerView.itemAnimator = null
        mViewBinding.recyclerView.addItemDecoration(object : RecyclerView.ItemDecoration() {
            private var mDivider = ResourcesCompat.getDrawable(resources, R.drawable.divider_race, null).also {
                it?.setTint(Color.parseColor("#e6e6e6"))
            }

            override fun onDrawOver(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
                val dividerLeft = parent.getPaddingLeft()
                val dividerRight = parent.width - parent.getPaddingRight()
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

        (mViewBinding.recyclerView.itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false


        swipeController =
            SwipeControllerFav(::revertSwipe, mViewBinding.recyclerView, object : SwipeControllerActions() {
                override fun onRightClicked(position: Int) {
                    requireActivity().blockUi(true)
                    mViewBinding.viewUi.visibility = View.VISIBLE
                    if (mViewBinding.materialButtonToggleGroup.checkedButtonId == mViewBinding.btHorse.id) FavouriteActionDialogFragment.newInstance(
                        FavAction.HORSE_DELETE_FAV_PAGE.value,
                        itemId = adapter.currentList[position].blr ?: "",
                        name = adapter.currentList[position].bna ?: ""
                    ).show(childFragmentManager, null)
                    else if (mViewBinding.materialButtonToggleGroup.checkedButtonId == mViewBinding.btJockey.id) FavouriteActionDialogFragment.newInstance(
                        FavAction.JOCKEY_DELETE_FAV_PAGE.value,
                        itemId = adapter.currentList[position].joccode ?: "",
                        name = adapter.currentList[position].jon ?: ""
                    ).show(childFragmentManager, null)
                    viewLifecycleOwner.lifecycleScope.launch {
                        delay(Constants.DELAY_TOUCH)
                        mViewBinding.viewUi.visibility = View.GONE
                    }
                }
            })

        itemTouchHelper = ItemTouchHelper(swipeController)
        itemTouchHelper.attachToRecyclerView(mViewBinding.recyclerView)

        mViewBinding.recyclerView.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
                super.onDraw(c, parent, state)
                swipeController.onDraw(c)
            }
        })


    }

    fun resetExpansion(hideCheckbox: Boolean = true) {
        isExpanded = false
        mViewBinding.btSelectAll.visibility = View.GONE
        mViewBinding.btDeleteSelected.visibility = View.GONE
        mViewBinding.btMultipleDelete.visibility = View.VISIBLE
        itemTouchHelper.attachToRecyclerView(mViewBinding.recyclerView)
        if (hideCheckbox) adapter.setList(adapter.currentList.map { it.copy(isSelected = null) }.toMutableList())
        resetButtonText()
    }

    override fun onDestroyView() {
        requireActivity().blockUi(false)
        super.onDestroyView()
    }

    private fun resetButtonText() {
        adapter.currentList.filter { elem -> elem.isSelected == true }.size.apply {
            mViewModel.setCountSelected(this)
        }
    }

    override fun onResume() {
        super.onResume()
        if (prevIdx == -1) {
            when (args.type) {
                SearchType.HORSE_SEARCH -> mViewBinding.materialButtonToggleGroup.check(mViewBinding.btHorse.id)
                SearchType.JOCKEY_SEARCH -> mViewBinding.materialButtonToggleGroup.check(mViewBinding.btJockey.id)
            }
        } else {
            when (prevIdx) {
                0 -> mViewBinding.materialButtonToggleGroup.check(mViewBinding.btHorse.id)
                1 -> mViewBinding.materialButtonToggleGroup.check(mViewBinding.btJockey.id)
            }
        }
    }
}