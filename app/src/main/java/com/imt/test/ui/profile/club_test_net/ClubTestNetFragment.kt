package com.imt.test.ui.profile.club_test_net

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.databinding.FragmentClubTestNetBinding

class ClubTestNetFragment :
    BaseFragment<ClubTestNetViewModel, FragmentClubTestNetBinding>() {

    override val mViewModel: ClubTestNetViewModel by hiltNavGraphViewModels(R.id.profileFragment)

    private var validate: Boolean = false

    override fun createViewBinding(inflater: LayoutInflater): FragmentClubTestNetBinding {
        return FragmentClubTestNetBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mViewBinding.root.setOnClickListener {
            val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
        mViewBinding.btnRegister.setOnClickListener { validateInput() }
    }

    private fun validateInput(){
        val registerNumber = mViewBinding.edtRegisterNumber.text
        val clubTestNetNumber = mViewBinding.edtClubTestNet.text
        if(mViewBinding.edtRegisterNumber.text.isNullOrEmpty()
            || mViewBinding.edtClubTestNet.text.isNullOrEmpty()){
            mViewBinding.tvError.visibility = View.VISIBLE
            mViewBinding.tvError.setText(R.string.text_error_blank_input)
            validate = false
        }else if(registerNumber.toString().length < 8
            || clubTestNetNumber.toString().length !in 4..8
        ){
            mViewBinding.tvError.visibility = View.VISIBLE
            mViewBinding.tvError.setText(R.string.text_error_invalid_input)
            validate = false
        }else{
            validate = true
            mViewBinding.tvError.visibility = View.GONE
        }
    }
}
