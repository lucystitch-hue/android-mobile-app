package com.imt.test.ui.profile.change_email

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.imt.test.databinding.FragmentRequestChangeEmailFailedBinding

class RequestChangeEmailFailedFragment : Fragment() {
    private lateinit var mViewBinding: FragmentRequestChangeEmailFailedBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mViewBinding = FragmentRequestChangeEmailFailedBinding.inflate(layoutInflater)
        return mViewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewBinding.btStartOverRequestFailed.setOnClickListener {
            findNavController().popBackStack()
        }
    }
}