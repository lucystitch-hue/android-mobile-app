package com.imt.test.ui.profile.umaca

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.Utils
import com.imt.test.common.util.setAllEnabled
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentUmacaInfoBinding
import com.imt.test.ui.models.UmacaUiModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@AndroidEntryPoint
class UmacaInfoFragment : BaseFragment<UmacaInfoViewModel, FragmentUmacaInfoBinding>() {
    private val TAG = "UmacaInfoFragment"
    private lateinit var umacaAdapter: UmacaAdapter
    override val mViewModel: UmacaInfoViewModel by hiltNavGraphViewModels(R.id.umacaInfoFragment)

    override fun createViewBinding(inflater: LayoutInflater): FragmentUmacaInfoBinding {
        return FragmentUmacaInfoBinding.inflate(layoutInflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewBinding.rvUmacaInfo.layoutManager = object : LinearLayoutManager(requireContext()) {
            override fun canScrollVertically(): Boolean {
                return false
            }
        }
        umacaAdapter = UmacaAdapter(::activateCallback, ::deactivateCallback).apply {
            mViewBinding.rvUmacaInfo.adapter = this
        }

        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            mViewModel.getUmaca(Utils.getUserId(mContext))?.let {
                withContext(Dispatchers.Main) { umacaAdapter.submitList(listOf(it)) }
            } ?: run {
                withContext(Dispatchers.Main) { umacaAdapter.submitList(emptyList()) } }
        }

    }

    private fun activateCallback(item: UmacaUiModel) {
        generalCallback(1, item)

    }

    private fun deactivateCallback(item: UmacaUiModel) {
        generalCallback(0, item)
    }

    private fun generalCallback(flag: Int, item: UmacaUiModel) {
        mViewModel.updateUmacaFlag(flag).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.progressIndicatorUmacaInfo.visibility = View.VISIBLE
                    mViewBinding.root.setAllEnabled(false)
                    isLoading = true
                    requireActivity().window.setFlags(
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                    )
                }

                Status.ERROR -> {
                    mViewBinding.progressIndicatorUmacaInfo.visibility = View.GONE
                    mViewBinding.root.setAllEnabled(true)
                    isLoading = false
                    requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                    it.message?.let { msg ->
                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                    }
                }

                Status.SUCCESS -> {
                    it.data?.let { response ->
                        when (response.success) {
                            true -> {
                                updateUmacaList(item, flag == 1)
                            }

                            false -> {
                                mViewBinding.progressIndicatorUmacaInfo.visibility = View.GONE
                                mViewBinding.root.setAllEnabled(true)
                                isLoading = false
                                requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                response.message?.let { msg ->
                                    Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun updateUmacaList(item: UmacaUiModel, newValue: Boolean) {
        mViewModel.saveUmaca(Utils.getUserId(mContext), item.copy(isSelected = newValue))
        viewLifecycleOwner.lifecycleScope.launch {
            delay(8000L)
            mViewBinding.progressIndicatorUmacaInfo.visibility = View.GONE
            mViewBinding.root.setAllEnabled(true)
            isLoading = false
            requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
            umacaAdapter.submitList(listOf(item.copy(isSelected = newValue)))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
    }
}