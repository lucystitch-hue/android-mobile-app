package com.imt.test.ui.favourite.top_ten

import android.graphics.Canvas
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.core.content.res.ResourcesCompat
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.recyclerview.widget.RecyclerView
import com.imt.test.R
import com.imt.test.common.extension.gone
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.Utils
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentTopTenBinding
import dagger.hilt.android.AndroidEntryPoint
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@AndroidEntryPoint
class TopTenFragment : BaseFragment<TopTenViewModel, FragmentTopTenBinding>() {
    override val mViewModel: TopTenViewModel by hiltNavGraphViewModels(R.id.topTenFragment)
    private lateinit var adapter: TopTenItemAdapter
    private var isWeekly = false

    override fun createViewBinding(inflater: LayoutInflater): FragmentTopTenBinding {
        return FragmentTopTenBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = TopTenItemAdapter()
        mViewBinding.recyclerView2.adapter = adapter
        mViewBinding.recyclerView2.itemAnimator = null
        mViewBinding.recyclerView2.addItemDecoration(object : RecyclerView.ItemDecoration() {
            private var mDivider = ResourcesCompat.getDrawable(resources, R.drawable.divider_race, null).also {
                it?.setTint(Color.parseColor("#e6e6e6"))
            }

            override fun onDrawOver(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
                val dividerLeft = resources.getDimension(R.dimen.margin_screen_horizontal).toInt()
                val dividerRight = parent.width - resources.getDimension(R.dimen.margin_screen_horizontal).toInt()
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



        mViewBinding.materialButtonToggleGroup2.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    mViewBinding.btCumulative.id -> {
                        isWeekly = false
                        mViewModel.getTopTenList().observe(viewLifecycleOwner) {
                            when (it.status) {
                                Status.LOADING -> {
                                    adapter.submitList(emptyList())
                                    mViewBinding.progressIndicatorTopten.show()
                                }

                                Status.ERROR -> {
                                    mViewBinding.progressIndicatorTopten.gone()
                                    it.message?.let { msg ->
                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }

                                Status.SUCCESS -> {
                                    it.data?.let { list ->
                                        if (list.isEmpty()) {
                                            mViewBinding.progressIndicatorTopten.gone()
                                            adapter.submitList(list)
                                        } else {
                                            mViewModel.getHorseList(Utils.getUserId(mContext))
                                                .observe(viewLifecycleOwner) { it1 ->
                                                    when (it1.status) {
                                                        Status.LOADING -> {}
                                                        Status.ERROR -> {
                                                            adapter.submitList(list)
                                                            mViewBinding.progressIndicatorTopten.gone()
                                                            it1.message?.let { msg ->
                                                                Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                                            }
                                                        }

                                                        Status.SUCCESS -> {
                                                            mViewBinding.progressIndicatorTopten.gone()
                                                            it1.data?.let { list2 ->
                                                                if (list2.isEmpty()) adapter.submitList(list)
                                                                else {
                                                                    val idList = list2.map { elem -> elem.blr }
                                                                    val newList = list.map { item ->
                                                                        if (item.blr in idList) item.copy(isSelected = true)
                                                                        else item
                                                                    }
                                                                    adapter.submitList(newList)
                                                                }
                                                            } ?: run {
                                                                adapter.submitList(list)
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

                    mViewBinding.btWeekly.id -> {
                        isWeekly = true
                        mViewModel.getTopTenListWeekly().observe(viewLifecycleOwner) {
                            when (it.status) {
                                Status.LOADING -> {
                                    adapter.submitList(emptyList())
                                    mViewBinding.progressIndicatorTopten.show()
                                }

                                Status.ERROR -> {
                                    mViewBinding.progressIndicatorTopten.gone()
                                    it.message?.let { msg ->
                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }

                                Status.SUCCESS -> {
                                    it.data?.let { list ->
                                        if (list.isEmpty()) {
                                            mViewBinding.progressIndicatorTopten.gone()
                                            adapter.submitList(list)
                                        } else {
                                            mViewModel.getHorseList(Utils.getUserId(mContext))
                                                .observe(viewLifecycleOwner) { it1 ->
                                                    when (it1.status) {
                                                        Status.LOADING -> {}
                                                        Status.ERROR -> {
                                                            adapter.submitList(list)
                                                            mViewBinding.progressIndicatorTopten.gone()
                                                            it1.message?.let { msg ->
                                                                Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                                            }
                                                        }

                                                        Status.SUCCESS -> {
                                                            mViewBinding.progressIndicatorTopten.gone()
                                                            it1.data?.let { list2 ->
                                                                if (list2.isEmpty()) adapter.submitList(list)
                                                                else {
                                                                    val idList = list2.map { elem -> elem.blr }
                                                                    val newList = list.map { item ->
                                                                        if (item.blr in idList) item.copy(isSelected = true)
                                                                        else item
                                                                    }
                                                                    adapter.submitList(newList)
                                                                }
                                                            } ?: run {
                                                                adapter.submitList(list)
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
            }
        }

        mViewModel.getRegisDate().observe(viewLifecycleOwner){ it ->
            when(it.status){
                Status.LOADING -> {}
                Status.ERROR -> {
                    buildString {
                        append(LocalDate.now().format(DateTimeFormatter.ofPattern("MM/dd")))
                        append(getString(R.string.text_as_of))
                        mViewBinding.tvTopTenDate.text = this
                    }
                }
                Status.SUCCESS ->{
                    if(it.data?.data?.regisDate.isNullOrEmpty()){
                        buildString {
                            append(LocalDate.now().format(DateTimeFormatter.ofPattern("MM/dd")))
                            append(getString(R.string.text_as_of))
                            mViewBinding.tvTopTenDate.text = this
                        }
                    }else{
                        buildString {
                            append(Utils.convertToTopTenDate(it.data?.data?.regisDate))
                            append(getString(R.string.text_as_of))
                            mViewBinding.tvTopTenDate.text = this
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if(isWeekly){
            mViewBinding.materialButtonToggleGroup2.check(mViewBinding.btWeekly.id)
        } else{
            mViewBinding.materialButtonToggleGroup2.check(mViewBinding.btCumulative.id)
        }
    }
}