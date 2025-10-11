package com.imt.test.ui.ticketMemorial.listBettingTicketMemorial

import android.graphics.Canvas
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.ui.SwipeController
import com.imt.test.common.ui.SwipeControllerActions
import com.imt.test.common.util.Utils
import com.imt.test.common.util.blockUi
import com.imt.test.common.util.navigateSafely
import com.imt.test.common.util.setAllEnabled
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentListBettingTicketMemorialBinding
import com.imt.test.ui.models.BettingTicketModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ListBettingTicketMemorialFragment :
    BaseFragment<ListBettingTicketMemorialViewModel, FragmentListBettingTicketMemorialBinding>() {
    override val mViewModel: ListBettingTicketMemorialViewModel by activityViewModels<ListBettingTicketMemorialViewModel>()

    private lateinit var adapter: ListBettingTicketAdapter
    private lateinit var swipeController: SwipeController
    private var yearArray = arrayListOf<String>()
    private lateinit var itemTouchHelper: ItemTouchHelper
    var isExpanded = false
    private var initialMax = -1

    companion object {
        const val REQUEST_KEY = "request_key"
        const val SHOULD_DELETE = "should_delete"
        const val POSITION = "position"
        const val MULTIPLE_DELETE = "multiple_delete"
        const val AMOUNT = "amount"
    }

    override fun createViewBinding(inflater: LayoutInflater): FragmentListBettingTicketMemorialBinding {
        return FragmentListBettingTicketMemorialBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mViewBinding.btMultipleDelete.setOnClickListener {}
        if (initialMax != -1) "/$initialMax".apply { mViewBinding.tvNumTicket.text = this }

        mViewModel.countSelected.observe(viewLifecycleOwner) {
            if (adapter.currentList.isEmpty()) mViewBinding.btSelectAll.text = getString(R.string.text_select_all_items)
            else mViewBinding.btSelectAll.text =
                if (it == adapter.currentList.size) getString(R.string.text_clear_selected_items) else getString(R.string.text_select_all_items)
        }

        getMaxValue()

        this.adapter = ListBettingTicketAdapter(navigateCallback = { item ->
            findNavController().navigateSafely(
                ListBettingTicketMemorialFragmentDirections.showDetail(
                    ticket = item, ticketList = adapter.currentList.toTypedArray()
                )
            )
        }, updateItemCallback = { item ->
            mViewModel.updateTicketListItem(item)
        },
            selectionCountChange = {
                resetButtonText()
            })

        initialBettingTicketMemorialList()
        implementSpinnerYear(emptyList())

        mViewModel.currentListLiveData.observe(viewLifecycleOwner) {
            swipeController.unDraw()
            if (!isExpanded) adapter.setList(it.toMutableList())
            else adapter.setList(it.map { elem ->
                elem.copy(isSelected = elem.isSelected ?: false)
            }.toMutableList())
            mViewBinding.tvNumTicket.apply {
                text = text.toString().replaceBefore("/", it.size.toString())
            }
            resetButtonText()
        }
        val spacingInPixels = resources.getDimensionPixelSize(R.dimen.padding_20dp) // Get spacing from resources
        mViewBinding.rcvListBettingTicket.addItemDecoration(SpacesItemTicketDecoration(spacingInPixels))
        mViewBinding.rcvListBettingTicket.itemAnimator = null

        setFragmentResultListener(REQUEST_KEY) { _, bundle ->
            val shouldPerformDeletion = bundle.getBoolean(SHOULD_DELETE)
            val position = bundle.getInt(POSITION, -1)
            val shouldPerformDeleteMultiple = bundle.getBoolean(MULTIPLE_DELETE)
            Log.i("ListBettingTicketMemorialFragment", "$shouldPerformDeletion $position")
            if (shouldPerformDeletion && position != -1) {
                performDeletion(position)
            } else if (shouldPerformDeleteMultiple) {
                performMultipleDeletion()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        requireActivity().blockUi(false)
    }

    override fun onDestroy() {
        super.onDestroy()
        mViewModel.currentList = emptyList()
    }


    private fun initialBettingTicketMemorialList() {
        val lstGrandPrize = arrayOf("All", "GⅠ", "GⅡ", "GⅢ", "Others")
        val filterGrandPrizeAdapter = ArrayAdapter(mContext, R.layout.spinner_item, lstGrandPrize)
        filterGrandPrizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        mViewBinding.spnGrandPrize.isSaveEnabled = false
        mViewBinding.spnGrandPrize.adapter = filterGrandPrizeAdapter
        mViewBinding.spnGrandPrize.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                mViewModel.changeSelectedGrade(mViewBinding.spnGrandPrize.selectedItem.toString())
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        //recycler view race list, hardcode userId
        mViewBinding.rcvListBettingTicket.adapter = adapter
        enableSwipeToDeleteAndUndo()
    }

    private fun implementSpinnerYear(list: List<BettingTicketModel>) {
        yearArray.clear()
        yearArray.add("All")
        if (list.isNotEmpty()) {
            list.map { item -> item.date }.map { date -> date.substring(0, 4) }.distinct().sorted().forEach { year ->
                yearArray.add(year + " Year")
            }
        }
        mViewBinding.spnFilterTicket.onItemSelectedListener
        val filterAdapter = ArrayAdapter(mContext, R.layout.spinner_item, yearArray)
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        mViewBinding.spnFilterTicket.adapter = filterAdapter
        mViewBinding.spnFilterTicket.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                mViewModel.changeSelectedDate(mViewBinding.spnFilterTicket.selectedItem.toString())
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }
    }

    private fun enableSwipeToDeleteAndUndo() {
        swipeController =
            SwipeController(::revertSwipe, mViewBinding.rcvListBettingTicket, object : SwipeControllerActions() {
                override fun onRightClicked(position: Int) {
                    DeleteTicketDialogFragment.newInstance(position).show(parentFragmentManager, null)
                }
            })

        itemTouchHelper = ItemTouchHelper(swipeController)
        itemTouchHelper.attachToRecyclerView(mViewBinding.rcvListBettingTicket)

        mViewBinding.rcvListBettingTicket.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
                super.onDraw(c, parent, state)
                swipeController.onDraw(c)
            }
        })
    }

    private fun revertSwipe(index: Int) {
        itemTouchHelper.attachToRecyclerView(null)
        swipeController.unDraw()
        adapter.notifyItemChanged(index)
        itemTouchHelper.attachToRecyclerView(mViewBinding.rcvListBettingTicket)
    }

    private fun performDeletion(position: Int) {
        requireActivity().blockUi(true)
        mViewBinding.root.setAllEnabled(false)
        val userId = Utils.getUserId(mContext)
        isLoading = true
        mViewModel.removeItem(
            userId = userId, adapter.currentList[position].memorialId
        ).observe(viewLifecycleOwner) { data ->
            when (data.status) {
                Status.LOADING -> mViewBinding.progressIndicatorTicketList.show()

                Status.SUCCESS -> {
                    data.data?.let {
                        if (it.status == "OK") {
                            viewLifecycleOwner.lifecycleScope.launch {
                                delay(Constants.DELAY_SYNC)
                                requireActivity().blockUi(false)
                                mViewBinding.root.setAllEnabled(true)
                                mViewBinding.progressIndicatorTicketList.hide()
                                isLoading = false
                                mViewModel.currentList.toMutableList().apply {
                                    removeIf { elem -> elem.memorialId == adapter.currentList[position].memorialId }
                                    adapter.setList(this)
                                    mViewModel.currentList = this
                                    val newVal = mViewBinding.tvNumTicket.text.toString()
                                        .replaceBefore("/", this.size.toString())
                                    mViewBinding.tvNumTicket.text = newVal
                                    yearArray.removeIf { elem -> elem != "All" }
                                    if (this.isNotEmpty()) {
                                        this.map { item -> item.date }.map { date -> date.substring(0, 4) }.distinct()
                                            .sorted().forEach { year ->
                                                yearArray.add(year + " Year")
                                            }
                                    }
                                    mViewBinding.spnFilterTicket.setSelection(0)
                                    mViewBinding.spnGrandPrize.setSelection(0)
                                    resetButtonText()
                                }
                            }
                        } else {
                            mViewBinding.progressIndicatorTicketList.hide()
                            requireActivity().blockUi(false)
                            mViewBinding.root.setAllEnabled(true)
                            isLoading = false
                        }
                    } ?: run {
                        mViewBinding.progressIndicatorTicketList.hide()
                        requireActivity().blockUi(false)
                        mViewBinding.root.setAllEnabled(true)
                        isLoading = false
                    }
                }

                Status.ERROR -> data.message?.let {
                    mViewBinding.progressIndicatorTicketList.hide()
                    Toast.makeText(mContext, it, Toast.LENGTH_SHORT).show()
                    requireActivity().blockUi(false)
                    mViewBinding.root.setAllEnabled(true)
                    isLoading = false
                }
            }
        }
    }

    private fun setUpButtons() {
        mViewBinding.btMultipleDelete.setOnClickListener {
            swipeController.unDraw()
            it.visibility = View.GONE
            mViewBinding.btSelectAll.visibility = View.VISIBLE
            mViewBinding.btDeleteSelected.visibility = View.VISIBLE
            adapter.setList(adapter.currentList.map { elem -> elem.copy(isSelected = false) }.toMutableList())
            itemTouchHelper.attachToRecyclerView(null)
            isExpanded = true
        }

        mViewBinding.btSelectAll.setOnClickListener {
            if (adapter.currentList.find { elem -> elem.isSelected == false } != null) {
                adapter.setList(adapter.currentList.map { elem ->
                    val updatedElem = elem.copy(isSelected = true)
                    mViewModel.updateTicketListItem(updatedElem)
                    updatedElem
                }.toMutableList())
            } else {
                adapter.setList(adapter.currentList.map { elem ->
                    val updatedElem = elem.copy(isSelected = false)
                    mViewModel.updateTicketListItem(updatedElem)
                    updatedElem
                }.toMutableList())
            }
        }

        mViewBinding.btDeleteSelected.setOnClickListener {
            val selectedList = mViewModel.currentList.filter { elem -> elem.isSelected == true }
            if (selectedList.isEmpty()) {
                mViewBinding.btMultipleDelete.visibility = View.VISIBLE
                mViewBinding.btDeleteSelected.visibility = View.GONE
                mViewBinding.btSelectAll.visibility = View.GONE
                adapter.setList(adapter.currentList.map { elem -> elem.copy(isSelected = null) }.toMutableList())
                itemTouchHelper.attachToRecyclerView(mViewBinding.rcvListBettingTicket)
                isExpanded = false
            } else DeleteMultipleTicketDialogFragment.newInstance(amount = selectedList.size)
                .show(parentFragmentManager, null)
        }
    }

    private fun performMultipleDeletion() {
        requireActivity().blockUi(true)
        mViewBinding.root.setAllEnabled(false)
        isLoading = true
        val ticketList = mViewModel.currentList.filter { elem -> elem.isSelected == true }
            .joinToString(separator = "_") { elem -> elem.memorialId }
        mViewModel.deleteMultipleTickets(Utils.getUserId(mContext), ticketList).observe(viewLifecycleOwner) { data ->
            when (data.status) {
                Status.LOADING -> mViewBinding.progressIndicatorTicketList.show()

                Status.SUCCESS -> {
                    viewLifecycleOwner.lifecycleScope.launch {
                        delay(Constants.DELAY_TICKET_DELETION)
                        requireActivity().blockUi(false)
                        mViewBinding.root.setAllEnabled(true)
                        isLoading = false
                        mViewBinding.progressIndicatorTicketList.hide()
                        mViewBinding.btMultipleDelete.visibility = View.VISIBLE
                        mViewBinding.btSelectAll.visibility = View.GONE
                        mViewBinding.btDeleteSelected.visibility = View.GONE
                        itemTouchHelper.attachToRecyclerView(mViewBinding.rcvListBettingTicket)
                        isExpanded = false
                        data.data?.let {
                            it.sortedByDescending { a -> a.date }.apply {
                                adapter.setList(this.toMutableList())
                                mViewModel.currentList = this
                                yearArray.removeIf { elem -> elem != "All" }
                                if (this.isNotEmpty()) {
                                    this.map { item -> item.date }.map { date -> date.substring(0, 4) }.distinct()
                                        .sorted().forEach { year ->
                                            yearArray.add(year + " Year")
                                        }
                                }
                                val newVal =
                                    mViewBinding.tvNumTicket.text.toString().replaceBefore("/", this.size.toString())
                                mViewBinding.tvNumTicket.text = newVal
                                mViewBinding.spnFilterTicket.setSelection(0)
                                mViewBinding.spnGrandPrize.setSelection(0)
                            }
                            resetButtonText()
                        }
                    }
                }

                Status.ERROR -> {
                    mViewBinding.progressIndicatorTicketList.hide()
                    data.message?.let {
                        Toast.makeText(mContext, it, Toast.LENGTH_SHORT).show()
                    }
                    requireActivity().blockUi(false)
                    mViewBinding.root.setAllEnabled(true)
                    isLoading = false
                }
            }
        }
    }

    fun resetExpansion() {
        isExpanded = false
        mViewBinding.btMultipleDelete.visibility = View.VISIBLE
        mViewBinding.btSelectAll.visibility = View.GONE
        mViewBinding.btDeleteSelected.visibility = View.GONE
        itemTouchHelper.attachToRecyclerView(mViewBinding.rcvListBettingTicket)
        adapter.setList(adapter.currentList.map { it.copy(isSelected = null) }.toMutableList())
        mViewModel.currentList = mViewModel.currentList.map { it.copy(isSelected = null) }
    }

    private fun getMaxValue() {
        mViewModel.getUrgentNotice().observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> mViewBinding.progressIndicatorTicketList.show()
                Status.ERROR -> {
                    mViewBinding.progressIndicatorTicketList.hide()
                    it.message?.let { msg ->
                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                    }
                }

                Status.SUCCESS -> {
                    it.data?.let { baseResponseUiModel ->
                        val maxVal =
                            baseResponseUiModel.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0002" }?.sys01value?.toIntOrNull()
                                ?: "100"
                        if (initialMax == -1) "/$maxVal".apply { mViewBinding.tvNumTicket.text = this }
                        initialMax = maxVal.toString().toIntOrNull() ?: -1
                        mViewModel.fetchListBettingTickets(Utils.getUserId(mContext))
                            .observe(viewLifecycleOwner) { data ->
                                when (data.status) {
                                    Status.LOADING -> mViewBinding.progressIndicatorTicketList.show()

                                    Status.SUCCESS -> {
                                        mViewBinding.progressIndicatorTicketList.hide()
                                        setUpButtons()

                                        data.data?.let { list ->
                                            list.sortedByDescending { a -> a.date }.apply {
                                                adapter.setList(this.toMutableList())
                                                mViewModel.currentList = this
                                                if (this.isNotEmpty()) {
                                                    this.map { item -> item.date }.map { date -> date.substring(0, 4) }
                                                        .distinct().sorted()
                                                        .forEach { year ->
                                                            yearArray.add(year + " Year")
                                                        }
                                                }
                                                val newVal =
                                                    mViewBinding.tvNumTicket.text.toString()
                                                        .replaceBefore("/", this.size.toString())
                                                mViewBinding.tvNumTicket.text = newVal
                                            }
                                        }
                                    }

                                    Status.ERROR -> {
                                        setUpButtons()
                                        mViewBinding.progressIndicatorTicketList.hide()
                                        data.message?.let { msg ->
                                            Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }

                    } ?: run {
                        mViewBinding.progressIndicatorTicketList.hide()
                    }
                }
            }
        }
    }

    private fun resetButtonText() {
        adapter.currentList.filter { elem -> elem.isSelected == true }.size.apply {
            mViewModel.setCountSelected(this)
        }
        mViewModel.currentList.filter { elem -> elem.isSelected == true }.size.apply {
            if (this == 0) {
                mViewBinding.btDeleteSelected.apply {
                    text = getString(R.string.text_delete_selected_items_none)
                    icon = null
                }
            } else {
                mViewBinding.btDeleteSelected.apply {
                    text = getString(R.string.text_delete_selected_tickets)
                    icon = ResourcesCompat.getDrawable(resources, R.drawable.ic_trash, null)
                }
            }
        }
    }
}