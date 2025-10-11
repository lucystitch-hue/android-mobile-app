/*
* Date: March 7, 2024
* Description: Remove Encryption
* */
package com.imt.test.ui.profile.ipat

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.INVISIBLE
import android.view.View.VISIBLE
import android.view.WindowManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.Utils
import com.imt.test.common.util.blockUi
import com.imt.test.common.util.navigateSafely
import com.imt.test.common.util.setAllEnabled
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentNumberLinkBinding
import com.imt.test.ui.MainActivity
import com.imt.test.ui.live.LiveFragment
import com.imt.test.ui.models.RegistLinkNumberParam
import com.imt.test.ui.models.UserInfoSkipLoginModel
import com.imt.test.ui.profile.register_member.isRegister
import com.imt.test.ui.profile.register_member.isUpdate
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class NumberLinkFragment : BaseFragment<NumberLinkViewModel, FragmentNumberLinkBinding>() {
    override val mViewModel: NumberLinkViewModel by hiltNavGraphViewModels(R.id.numberLinkFragment)
    override fun createViewBinding(inflater: LayoutInflater): FragmentNumberLinkBinding {
        return FragmentNumberLinkBinding.inflate(inflater)
    }

    private lateinit var firstUser: UserInfoSkipLoginModel
    private lateinit var secondUser: UserInfoSkipLoginModel

    //    private val progressDialog = IpatProgressDialog()
    private val TAG = "NumberLinkFragment"
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        findNavController().clearBackStack(R.id.profileFragment)
        implementListUserSkipLogin()
        mViewBinding.btnLinkAnother.setOnClickListener {
            var flag = false
            var indexUser = 2
            if (firstUser.siteUserId.isEmpty()) {
                indexUser = 1
            }else{
                flag = firstUser.flag == "1"
            }
            val params = RegistLinkNumberParam(
                type = isRegister, flag = if(flag) "0" else "1", indexUser = indexUser
            )
            findNavController().navigateSafely(
                NumberLinkFragmentDirections.showRegisterMemberFragment(params)
            )
        }

        mViewBinding.firstUser.btnDisconnect.setOnClickListener {
//            viewLifecycleOwner.lifecycleScope.launch {
////                progressDialog.show(childFragmentManager, "null")
//                mViewBinding.progressIndicatorLink.visibility = VISIBLE
//                mViewBinding.root.setAllEnabled(false)
//                requireActivity().window.setFlags(
//                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
//                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
//                )
//                isLoading = true
//                delay(Constants.DELAY_SYNC)
//                if (mViewBinding.firstUser.tvSiteUserId.text != "Member Number: ") {
//                    if (mViewBinding.firstUser.btnPrimaryCare.isVisible)
//                        activeUser(1, isActive = false, isUpdate = true)
//                    else
//                        activeUser(1, isActive = true, isUpdate = true)
//                }
//            }
            if (mViewBinding.firstUser.btnPrimaryCare.isVisible) updateList("1", firstUser.copy(flag = "0"))
            else updateList("1", firstUser.copy(flag = "1"))
        }
        mViewBinding.firstUser.btnPrimaryCare.setOnClickListener {
//            viewLifecycleOwner.lifecycleScope.launch {
////                progressDialog.show(childFragmentManager, "null")
//                mViewBinding.progressIndicatorLink.visibility = VISIBLE
//                mViewBinding.root.setAllEnabled(false)
//                isLoading = true
//                requireActivity().window.setFlags(
//                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
//                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
//                )
//                delay(Constants.DELAY_SYNC)
//                activeUser(1, isActive = true, isUpdate = true)
//            }
            updateList("1", secondUser.copy(flag = "1"))
        }
        mViewBinding.secondUser.btnDisconnect.setOnClickListener {
//            viewLifecycleOwner.lifecycleScope.launch {
////                progressDialog.show(childFragmentManager, "null")
//                mViewBinding.progressIndicatorLink.visibility = VISIBLE
//                mViewBinding.root.setAllEnabled(false)
//                isLoading = true
//                requireActivity().window.setFlags(
//                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
//                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
//                )
//                delay(Constants.DELAY_SYNC)
//                if (mViewBinding.secondUser.btnPrimaryCare.isVisible)
//                    activeUser(2, isActive = false, isUpdate = true)
//                else
//                    activeUser(2, isActive = true, isUpdate = true)
//            }
            if (mViewBinding.secondUser.btnPrimaryCare.isVisible) updateList("2", secondUser.copy(flag = "0"))
            else updateList("2", secondUser.copy(flag = "1"))
        }
        mViewBinding.secondUser.btnPrimaryCare.setOnClickListener {
//            viewLifecycleOwner.lifecycleScope.launch {
////                progressDialog.show(childFragmentManager, "null")
//                mViewBinding.progressIndicatorLink.visibility = VISIBLE
//                mViewBinding.root.setAllEnabled(false)
//                isLoading = true
//                requireActivity().window.setFlags(
//                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
//                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
//                )
//                delay(Constants.DELAY_SYNC)
//                activeUser(2, isActive = true, isUpdate = true)
//            }
            updateList("2", secondUser.copy(flag = "1"))
        }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun activeUser(indexUser: Int, isActive: Boolean, isUpdate: Boolean) {
        val userId = Utils.getUserInfoLoggedIn(mContext)?.userId
        when (indexUser) {
            1 -> {
                if (isActive) {
                    mViewBinding.firstUser.clIpat.setBackgroundResource(R.drawable.background_green_card)
                    mViewBinding.firstUser.btnPrimaryCare.visibility = VISIBLE
                    mViewBinding.secondUser.btnDisconnect.visibility = INVISIBLE
                    mViewBinding.firstUser.btnPrimaryCare.apply {
                        isEnabled = true
                        text = getString(R.string.link_number_button_select)
                    }
                    mViewBinding.firstUser.btnDisconnect.apply {
                        isEnabled = true
                        text = getString(R.string.link_number_button_primary)
                        setTextColor(ContextCompat.getColor(mContext, R.color.black))
                        background = resources.getDrawable(R.drawable.background_button_disable, null)
                    }
                    ContextCompat.getColor(mContext, R.color.white).apply {
                        mViewBinding.firstUser.tvSiteUserId.setTextColor(this)
//                        mViewBinding.firstUser.tvNumberPARS.setTextColor(this)
//                        mViewBinding.firstUser.tvPinCode.setTextColor(this)
                    }
//                    mViewBinding.firstUser.imvChangeInformation
//                        .setImageDrawable(resources.getDrawable(R.drawable.ic_chevron_white_right))
                    val userInfo = UserInfoSkipLoginModel(
                        siteUserId = firstUser.siteUserId,
                        parsNo = firstUser.parsNo,
                        pinCode = firstUser.pinCode,
                        flag = "1"
                    )
                    if (isUpdate) updateUser(userId.toString(), "1", userInfo)
                } else {
                    mViewBinding.firstUser.clIpat.setBackgroundResource(R.drawable.background_card)
                    mViewBinding.secondUser.btnDisconnect.visibility = VISIBLE
                    mViewBinding.firstUser.btnPrimaryCare.visibility = GONE
                    ContextCompat.getColor(mContext, R.color.text_button_selector).apply {
                        mViewBinding.firstUser.tvSiteUserId.setTextColor(this)
//                        mViewBinding.firstUser.tvNumberPARS.setTextColor(this)
//                        mViewBinding.firstUser.tvPinCode.setTextColor(this)
                    }
                    mViewBinding.firstUser.btnDisconnect.apply {
                        isEnabled = true
                        text = getString(R.string.link_number_button_secondary)
                        setTextColor(ContextCompat.getColor(mContext, R.color.white))
                        background = resources.getDrawable(R.drawable.background_button_enable, null)
                    }
//                    mViewBinding.firstUser.imvChangeInformation
//                        .setImageDrawable(resources.getDrawable(R.drawable.ic_chevron_right))
                    val userInfo = UserInfoSkipLoginModel(
                        siteUserId = firstUser.siteUserId,
                        parsNo = firstUser.parsNo,
                        pinCode = firstUser.pinCode,
                        flag = "0"
                    )
                    if (isUpdate) updateUser(userId.toString(), "1", userInfo)
                }
            }

            2 -> {
                if (isActive) {
                    mViewBinding.secondUser.clIpat.setBackgroundResource(R.drawable.background_green_card)
                    mViewBinding.secondUser.btnPrimaryCare.visibility = VISIBLE
                    mViewBinding.firstUser.btnDisconnect.visibility = INVISIBLE
                    mViewBinding.secondUser.btnPrimaryCare.apply {
                        isEnabled = true
                        text = getString(R.string.link_number_button_select)
                    }
                    mViewBinding.secondUser.btnDisconnect.apply {
                        isEnabled = true
                        text = getString(R.string.link_number_button_primary)
                        setTextColor(ContextCompat.getColor(mContext, R.color.black))
                        background = resources.getDrawable(R.drawable.background_button_disable, null)
                    }
                    ContextCompat.getColor(mContext, R.color.white).apply {
                        mViewBinding.secondUser.tvSiteUserId.setTextColor(this)
//                        mViewBinding.secondUser.tvNumberPARS.setTextColor(this)
//                        mViewBinding.secondUser.tvPinCode.setTextColor(this)
                    }
//                    mViewBinding.secondUser.imvChangeInformation
//                        .setImageDrawable(resources.getDrawable(R.drawable.ic_chevron_white_right))
                    val userInfo = UserInfoSkipLoginModel(
                        siteUserId = secondUser.siteUserId,
                        parsNo = secondUser.parsNo,
                        pinCode = secondUser.pinCode,
                        flag = "1"
                    )
                    if (isUpdate) updateUser(userId.toString(), "2", userInfo)
                } else {
                    mViewBinding.secondUser.clIpat.setBackgroundResource(R.drawable.background_card)
                    mViewBinding.secondUser.btnPrimaryCare.visibility = GONE
                    mViewBinding.firstUser.btnDisconnect.visibility = VISIBLE
                    ContextCompat.getColor(mContext, R.color.text_button_selector).apply {
                        mViewBinding.secondUser.tvSiteUserId.setTextColor(this)
//                        mViewBinding.secondUser.tvNumberPARS.setTextColor(this)
//                        mViewBinding.secondUser.tvPinCode.setTextColor(this)
                    }
                    mViewBinding.secondUser.btnDisconnect.apply {
                        isEnabled = true
                        text = getString(R.string.link_number_button_secondary)
                        setTextColor(ContextCompat.getColor(mContext, R.color.white))
                        background = resources.getDrawable(R.drawable.background_button_enable, null)
                    }
//                    mViewBinding.secondUser.imvChangeInformation
//                        .setImageDrawable(resources.getDrawable(R.drawable.ic_chevron_right))
                    val userInfo = UserInfoSkipLoginModel(
                        siteUserId = secondUser.siteUserId,
                        parsNo = secondUser.parsNo,
                        pinCode = secondUser.pinCode,
                        flag = "0"
                    )
                    if (isUpdate) updateUser(userId.toString(), "2", userInfo)
                }
            }
        }
        mViewBinding.progressIndicatorLink.visibility = GONE
        mViewBinding.root.setAllEnabled(true)
        isLoading = false
        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
    }

    private fun implementListUserSkipLogin() {
//        progressDialog.show(childFragmentManager, "null")
        val userId = Utils.getUserInfoLoggedIn(mContext)?.userId
        mViewModel.getIpatList(mContext, userId.toString()).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.progressIndicatorLink.visibility = VISIBLE
                    mViewBinding.root.setAllEnabled(false)
                    isLoading = true
                    requireActivity().window.setFlags(
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                    )
                }

                Status.SUCCESS -> {
                    it.data?.let { baseResponseUiModel ->
                        when (baseResponseUiModel.success) {
                            true -> {
                                firstUser = UserInfoSkipLoginModel(
                                    siteUserId = baseResponseUiModel.data?.iPatId1 ?: "",
                                    parsNo = baseResponseUiModel.data?.iPatPars1 ?: "",
                                    pinCode = baseResponseUiModel.data?.iPatPass1 ?: "",
                                    flag = baseResponseUiModel.data?.ysnFlg1 ?: "",
                                )
                                secondUser = UserInfoSkipLoginModel(
                                    siteUserId = baseResponseUiModel.data?.iPatId2 ?: "",
                                    parsNo = baseResponseUiModel.data?.iPatPars2 ?: "",
                                    pinCode = baseResponseUiModel.data?.iPatPass2 ?: "",
                                    flag = baseResponseUiModel.data?.ysnFlg2 ?: "",
                                )
                                insertData(firstUser, secondUser)
                            }

                            false -> {
                                baseResponseUiModel.message?.let { msg ->
                                    Toast.makeText(
                                        mContext, msg, Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }
                }

                Status.ERROR -> {
                    mViewBinding.progressIndicatorLink.visibility = GONE
                    mViewBinding.root.setAllEnabled(true)
                    isLoading = false
                    requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                    Toast.makeText(mContext, it.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun insertData(
        firstUser: UserInfoSkipLoginModel,
        secondUser: UserInfoSkipLoginModel,
    ) {
//        progressDialog.dismiss()
//        progressDialog.onDestroy()
        activeUser(1, firstUser.flag == "1", false)
        activeUser(2, secondUser.flag == "1", false)
        if (firstUser.siteUserId.isEmpty() && secondUser.siteUserId.isEmpty()) {
            Handler(Looper.getMainLooper()).postDelayed({
//                if (isAdded) findNavController().popBackStack(R.id.profileFragment, false)
                if (isAdded) findNavController().popBackStack()
            }, 1000)
        }
        firstUser.siteUserId.apply {
            if (this.isNotEmpty()) mViewBinding.firstUser.root.visibility = VISIBLE
            else mViewBinding.firstUser.root.visibility = GONE
        }
        secondUser.siteUserId.apply {
            if (this.isNotEmpty()) mViewBinding.secondUser.root.visibility = VISIBLE
            else mViewBinding.secondUser.root.visibility = GONE
        }
        if (secondUser.siteUserId.isEmpty() || firstUser.siteUserId.isEmpty()) {
            mViewBinding.btnLinkAnother.visibility = VISIBLE
//            if(firstUser.siteUserId.isEmpty()){
//                mViewBinding.firstUser.root.visibility = GONE
//            }else if(secondUser.siteUserId.isEmpty()){
//                mViewBinding.secondUser.root.visibility = GONE
//            }
        } else {
            mViewBinding.btnLinkAnother.visibility = GONE
        }
        mViewBinding.firstUser.tvSiteUserId.text = "Member No: ${firstUser.siteUserId}"
//        mViewBinding.firstUser.tvNumberPARS.text = "P-ARS No: ${firstUser.parsNo}"
        mViewBinding.firstUser.ivChevron.setOnClickListener {
            val params = RegistLinkNumberParam(
                type = isUpdate, flag = firstUser.flag, indexUser = 1
            )
            findNavController().navigateSafely(
                NumberLinkFragmentDirections.showRegisterMemberFragment(params)
            )
        }
        mViewBinding.secondUser.tvSiteUserId.text = "Member No: ${secondUser.siteUserId}"
//        mViewBinding.secondUser.tvNumberPARS.text = "P-ARS No: ${secondUser.parsNo}"
        mViewBinding.secondUser.ivChevron.setOnClickListener {
            val params = RegistLinkNumberParam(
                type = isUpdate, flag = secondUser.flag, indexUser = 2
            )
            findNavController().navigateSafely(
                NumberLinkFragmentDirections.showRegisterMemberFragment(params)
            )
        }
        mViewBinding.firstUser.btnPrimaryCare.isEnabled = firstUser.flag != "1"
        mViewBinding.secondUser.btnPrimaryCare.isEnabled = secondUser.flag != "1"
    }

    private fun updateUser(userId: String, index: String, ipat: UserInfoSkipLoginModel) {
//        progressDialog.show(childFragmentManager,"null")
        mViewModel.updateIpatList(mContext, userId, index, ipat).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.progressIndicatorLink.visibility = VISIBLE
                    mViewBinding.root.setAllEnabled(false)
                    isLoading = true
                    requireActivity().window.setFlags(
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                    )
                }

                Status.SUCCESS -> {
                    mViewBinding.progressIndicatorLink.visibility = GONE
                    mViewBinding.root.setAllEnabled(true)
                    isLoading = false
                    requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                    it.data?.let { baseResponseUiModel ->
                        when (baseResponseUiModel.success) {
                            true -> {
//                                Handler(Looper.getMainLooper()).postDelayed({
//                                    progressDialog.dismiss()
//                                    progressDialog.onDestroy()
//                                }, 8000)
                                firstUser = UserInfoSkipLoginModel(
                                    siteUserId = baseResponseUiModel.data?.iPatId1 ?: "",
                                    parsNo = baseResponseUiModel.data?.iPatPars1 ?: "",
                                    pinCode = baseResponseUiModel.data?.iPatPass1 ?: "",
                                    flag = baseResponseUiModel.data?.ysnFlg1 ?: "",
                                )
                                secondUser = UserInfoSkipLoginModel(
                                    siteUserId = baseResponseUiModel.data?.iPatId2 ?: "",
                                    parsNo = baseResponseUiModel.data?.iPatPars2 ?: "",
                                    pinCode = baseResponseUiModel.data?.iPatPass2 ?: "",
                                    flag = baseResponseUiModel.data?.ysnFlg2 ?: "",
                                )
                                insertData(firstUser, secondUser)
                            }

                            false -> baseResponseUiModel.message?.let { msg ->
                                Toast.makeText(
                                    mContext, msg, Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }

                Status.ERROR -> {
                    mViewBinding.progressIndicatorLink.visibility = GONE
                    mViewBinding.root.setAllEnabled(true)
                    isLoading = false
                    requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                    Toast.makeText(mContext, it.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
        parentFragmentManager.fragments.firstOrNull()?.let {
            if (it is LiveFragment) (requireActivity() as MainActivity).requestedOrientation =
                ActivityInfo.SCREEN_ORIENTATION_SENSOR
        }
    }

    private fun updateList(index: String, ipat: UserInfoSkipLoginModel) {
        mViewBinding.progressIndicatorLink.visibility = VISIBLE
        mViewBinding.root.setAllEnabled(false)
        isLoading = true
        requireActivity().blockUi(true)
        mViewModel.updateList(context = mContext, userId = Utils.getUserId(mContext), index = index, ipat = ipat)
            .observe(viewLifecycleOwner) {
                when (it.status) {
                    Status.LOADING -> Unit

                    Status.ERROR -> {
                        mViewBinding.progressIndicatorLink.visibility = GONE
                        mViewBinding.root.setAllEnabled(true)
                        isLoading = false
                        requireActivity().blockUi(false)
                        Toast.makeText(mContext, it.message, Toast.LENGTH_SHORT).show()
                        try {
                            mViewBinding.firstUser.btnPrimaryCare.isEnabled = firstUser.flag != "1"
                            mViewBinding.secondUser.btnPrimaryCare.isEnabled = secondUser.flag != "1"
                        } catch (_: Exception) {
                        }
                    }

                    Status.SUCCESS -> {
                        it.data?.let { response ->
                            when (response.success) {
                                false -> {
                                    mViewBinding.progressIndicatorLink.visibility = GONE
                                    mViewBinding.root.setAllEnabled(true)
                                    isLoading = false
                                    requireActivity().blockUi(false)
                                    response.message?.let { msg ->
                                        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                    }
                                    try {
                                        mViewBinding.firstUser.btnPrimaryCare.isEnabled = firstUser.flag != "1"
                                        mViewBinding.secondUser.btnPrimaryCare.isEnabled = secondUser.flag != "1"
                                    } catch (_: Exception) {
                                    }
                                }

                                true -> {
                                    viewLifecycleOwner.lifecycleScope.launch {
                                        delay(Constants.DELAY_SYNC)
                                        firstUser = UserInfoSkipLoginModel(
                                            siteUserId = response.data?.iPatId1 ?: "",
                                            parsNo = response.data?.iPatPars1 ?: "",
                                            pinCode = response.data?.iPatPass1 ?: "",
                                            flag = response.data?.ysnFlg1 ?: "",
                                        )
                                        secondUser = UserInfoSkipLoginModel(
                                            siteUserId = response.data?.iPatId2 ?: "",
                                            parsNo = response.data?.iPatPars2 ?: "",
                                            pinCode = response.data?.iPatPass2 ?: "",
                                            flag = response.data?.ysnFlg2 ?: "",
                                        )
                                        mViewBinding.progressIndicatorLink.visibility = GONE
                                        mViewBinding.root.setAllEnabled(true)
                                        isLoading = false
                                        requireActivity().blockUi(false)
                                        insertData(firstUser, secondUser)
                                    }
                                }
                            }
                        } ?: run {
                            mViewBinding.progressIndicatorLink.visibility = GONE
                            mViewBinding.root.setAllEnabled(true)
                            isLoading = false
                            requireActivity().blockUi(false)
                            try {
                                mViewBinding.firstUser.btnPrimaryCare.isEnabled = firstUser.flag != "1"
                                mViewBinding.secondUser.btnPrimaryCare.isEnabled = secondUser.flag != "1"
                            } catch (_: Exception) {
                            }
                        }
                    }
                }
            }
    }
}