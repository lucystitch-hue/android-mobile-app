package com.imt.test.common.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding

abstract class BaseFragment<VM: BaseViewModel, LAYOUT: ViewBinding>: Fragment() {
    lateinit var mContext: Context
    lateinit var mViewBinding: LAYOUT

    abstract val mViewModel: VM
    var isLoading = false

    abstract fun createViewBinding(inflater: LayoutInflater): LAYOUT

    override fun onAttach(context: Context) {
        super.onAttach(context)
        this.mContext = context
    }
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        mViewBinding = createViewBinding(inflater)
        return mViewBinding.root
    }

}