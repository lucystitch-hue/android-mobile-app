/*
* Date: March 7, 2024
* Description: Remove Encryption
* */
package com.imt.test.ui.profile.register_member

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.Utils
import com.imt.test.common.util.removeStyling
import com.imt.test.common.util.setAllEnabled
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentProgressDialogBinding
import com.imt.test.databinding.FragmentRegisterMemberBinding
import com.imt.test.ui.MainActivity
import com.imt.test.ui.live.LiveFragment
import com.imt.test.ui.models.UserInfoSkipLoginModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val isRegister = 0
const val isUpdate = 1

@AndroidEntryPoint
class RegisterMemberFragment : BaseFragment<RegisterMemberViewModel, FragmentRegisterMemberBinding>() {
    override val mViewModel: RegisterMemberViewModel by hiltNavGraphViewModels(R.id.registerMemberFragment)
    private val TAG = "RegisterMemberFragment"

    private val params by navArgs<RegisterMemberFragmentArgs>()
    private var validate: Boolean = false

    //    private val progressDialog = IpatProgressDialog()
    private var registerSuccess = false
    private var updateSuccess = false

    override fun createViewBinding(inflater: LayoutInflater): FragmentRegisterMemberBinding {
        return FragmentRegisterMemberBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mViewBinding.edtIdNum.setTransformationMethod(PasswordTransformationMethod.getInstance())
        mViewBinding.edtParsNum.removeStyling()
        mViewBinding.edtIdNum.removeStyling()
        mViewBinding.edtRegisterNumber.removeStyling()

        mViewBinding.root.setOnClickListener {
            val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }

        when (params.param.type) {
            isRegister -> {
                mViewBinding.tvTitle.text = resources.getText(R.string.register_member_title)
                mViewBinding.btnRegister.text = resources.getText(R.string.register)
                mViewBinding.btnDelete.visibility = GONE
                mViewBinding.btnRegister.setOnClickListener {
                    onClickRegister()
                }
                mViewBinding.tvUnknownSubNo.visibility = VISIBLE
                mViewBinding.tvUnknownSubNo.setOnClickListener {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.IPAT_MEMBER_INFO)))
                }
            }

            isUpdate -> {
                mViewBinding.tvTitle.text = resources.getText(R.string.update_member_title)
                mViewBinding.btnRegister.text = resources.getText(R.string.change)
                mViewBinding.btnDelete.visibility = VISIBLE
                insertHint()
                mViewBinding.btnRegister.setOnClickListener {
                    onUpdate()
                }
                mViewBinding.btnDelete.setOnClickListener {
                    onDelete()
                }
                mViewBinding.tvUnknownSubNo.visibility = GONE
            }
        }

    }

    private fun onUpdate() {
//        progressDialog.show(childFragmentManager, "null")
//        progressDialog.isCancelable = false
        validateInput()
        val userLoggedIn = Utils.getUserInfoLoggedIn(requireContext())
        val userInfo = UserInfoSkipLoginModel(
            siteUserId = mViewBinding.edtRegisterNumber.text.toString(),
            parsNo = mViewBinding.edtParsNum.text.toString(),
            pinCode = mViewBinding.edtIdNum.text.toString(),
            flag = params.param.flag
        )
        if (validate) {
            userLoggedIn?.userId?.let { it1 ->
                mViewModel.updateIpatList(
                    userId = it1, index = params.param.indexUser.toString(), userInfo
                ).observe(viewLifecycleOwner) {
                    when (it.status) {
                        Status.LOADING -> {
                            mViewBinding.progressIndicatorRegisterMember.visibility = VISIBLE
                            mViewBinding.root.setAllEnabled(false)
                            isLoading = true
                            requireActivity().window.setFlags(
                                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                            )
                        }

                        Status.SUCCESS -> {
                            it.data?.let { baseResponseUiModel ->
                                when (baseResponseUiModel.success) {
                                    true -> {
                                        Handler(Looper.getMainLooper()).postDelayed({
                                            updateSuccess = true
//                                            progressDialog.dismiss()
//                                            progressDialog.onDestroy()
                                            mViewBinding.progressIndicatorRegisterMember.visibility = GONE
                                            mViewBinding.root.setAllEnabled(true)
                                            isLoading = false
                                            if (isAdded) {
                                                requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                                findNavController().popBackStack(
                                                    R.id.numberLinkFragment, false
                                                )
                                            }
                                        }, 8000)
                                    }

                                    false -> {
                                        mViewBinding.progressIndicatorRegisterMember.visibility = GONE
                                        mViewBinding.root.setAllEnabled(true)
                                        isLoading = false
                                        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                        baseResponseUiModel.message?.let {
                                            Toast.makeText(
                                                requireContext(), baseResponseUiModel.message, Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            }
                        }

                        Status.ERROR -> {
                            mViewBinding.progressIndicatorRegisterMember.visibility = GONE
                            mViewBinding.root.setAllEnabled(true)
                            isLoading = false
                            requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                            Toast.makeText(mContext, it.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
//        else progressDialog.dismiss()
        validate = false
    }

    private fun onDelete() {
//        progressDialog.show(childFragmentManager, "null")
//        progressDialog.isCancelable = false
        val userId = Utils.getUserId(mContext)
        val userInfo = UserInfoSkipLoginModel(
            siteUserId = "", parsNo = "", pinCode = "", flag = "0"
        )
        mViewModel.updateIpatList(
            userId = userId, index = params.param.indexUser.toString(), userInfo
        ).observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                    mViewBinding.progressIndicatorRegisterMember.visibility = VISIBLE
                    mViewBinding.root.setAllEnabled(false)
                    isLoading = true
                    requireActivity().window.setFlags(
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                    )
                }

                Status.SUCCESS -> {
                    it.data?.let { baseResponseUiModel ->
                        when (baseResponseUiModel.success) {
                            true -> {
                                Handler(Looper.getMainLooper()).postDelayed({
//                                    progressDialog.dismiss()
//                                    progressDialog.onDestroy()
                                    mViewBinding.progressIndicatorRegisterMember.visibility = GONE
                                    mViewBinding.root.setAllEnabled(true)
                                    isLoading = false
                                    updateSuccess = true
                                    if (isAdded) {
                                        findNavController().popBackStack(R.id.numberLinkFragment, false)
                                        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                    }
                                }, 8000)
                            }

                            false -> {
                                mViewBinding.progressIndicatorRegisterMember.visibility = GONE
                                mViewBinding.root.setAllEnabled(true)
                                isLoading = false
                                requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                baseResponseUiModel.message?.let {
                                    Toast.makeText(requireContext(), baseResponseUiModel.message, Toast.LENGTH_SHORT)
                                        .show()
                                }
                            }
                        }
                    }
                }

                Status.ERROR -> {
                    mViewBinding.progressIndicatorRegisterMember.visibility = GONE
                    mViewBinding.root.setAllEnabled(true)
                    isLoading = false
                    Toast.makeText(mContext, it.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
        validate = false
    }

    private fun insertHint() {
        val listIpat = Utils.getUserInfoLoggedIn(mContext)
        if (params.param.indexUser == 1) {
            mViewBinding.edtIdNum.setText(listIpat?.iPatId1.toString())
            mViewBinding.edtRegisterNumber.setText(listIpat?.iPatId1.toString())
            mViewBinding.edtParsNum.setText(listIpat?.iPatPars1.toString())
        } else {
            mViewBinding.edtIdNum.setText(listIpat?.iPatId2.toString())
            mViewBinding.edtRegisterNumber.setText(listIpat?.iPatId2.toString())
            mViewBinding.edtParsNum.setText(listIpat?.iPatPars2.toString())
        }
    }

    private fun onClickRegister() {
        validateInput()
//        progressDialog.show(childFragmentManager, "null")
//        progressDialog.isCancelable = false
        val userLoggedIn = Utils.getUserInfoLoggedIn(requireContext())
        val userInfo = UserInfoSkipLoginModel(
            siteUserId = mViewBinding.edtRegisterNumber.text.toString(),
            parsNo = mViewBinding.edtParsNum.text.toString(),
            pinCode = mViewBinding.edtIdNum.text.toString(),
            flag = params.param.flag
        )
        if (validate) {
            userLoggedIn?.userId?.let { it1 ->
                mViewModel.updateIpatList(
                    userId = it1, index = params.param.indexUser.toString(), userInfo
                ).observe(viewLifecycleOwner) {
                    when (it.status) {
                        Status.LOADING -> {
                            mViewBinding.progressIndicatorRegisterMember.visibility = VISIBLE
                            mViewBinding.root.setAllEnabled(false)
                            isLoading = true
                            requireActivity().window.setFlags(
                                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                            )
                        }

                        Status.SUCCESS -> {
                            it.data?.let { baseResponseUiModel ->
                                when (baseResponseUiModel.success) {
                                    true -> {
                                        Handler(Looper.getMainLooper()).postDelayed({
//                                            progressDialog.dismiss()
                                            mViewBinding.progressIndicatorRegisterMember.visibility = GONE
                                            mViewBinding.root.setAllEnabled(true)
                                            registerSuccess = true
                                            if (params.param.indexUser == 1) {
                                                if (isAdded) {
                                                    findNavController().navigate(
                                                        RegisterMemberFragmentDirections.showNumberLinkFragment()
                                                    )
                                                    findNavController().clearBackStack(R.id.profileFragment)
                                                    requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                                    isLoading = false
                                                }
                                            } else {
                                                if (isAdded) {
                                                    requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                                    findNavController().popBackStack(
                                                        R.id.numberLinkFragment, false
                                                    )
                                                    isLoading = false
                                                }
                                            }
                                        }, 15000)
                                    }

                                    false -> {
                                        mViewBinding.progressIndicatorRegisterMember.visibility = GONE
                                        mViewBinding.root.setAllEnabled(true)
                                        isLoading = false
                                        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                                        baseResponseUiModel.message?.let {
                                            Toast.makeText(
                                                requireContext(), baseResponseUiModel.message, Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            }
                        }

                        Status.ERROR -> {
//                            progressDialog.dismiss()
                            mViewBinding.progressIndicatorRegisterMember.visibility = GONE
                            mViewBinding.root.setAllEnabled(true)
                            isLoading = false
                            requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                            Toast.makeText(mContext, it.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
//        else progressDialog.dismiss()
        validate = false
    }

    private fun validateInput() {
        val registerNumber = mViewBinding.edtRegisterNumber.text
        val idNumber = mViewBinding.edtIdNum.text
        val parsNumber = mViewBinding.edtParsNum.text
        if (mViewBinding.edtRegisterNumber.text.isNullOrEmpty() || mViewBinding.edtIdNum.text.isNullOrEmpty() || mViewBinding.edtParsNum.text.isNullOrEmpty()) {
//            mViewBinding.edtRegisterNumber.error = ""
//            mViewBinding.edtRegisterNumber.setBackgroundResource(R.drawable.bg_error_white_circle)
            mViewBinding.tvError.visibility = VISIBLE
            mViewBinding.tvError.setText(R.string.text_error_blank_input)
            validate = false
        } else if (registerNumber.toString().length < 8 || idNumber.toString().length < 4 || parsNumber.toString().length < 4) {
//            mViewBinding.edtRegisterNumber.error = ""
//            mViewBinding.edtRegisterNumber.setBackgroundResource(R.drawable.bg_error_white_circle)
            mViewBinding.tvError.visibility = VISIBLE
            mViewBinding.tvError.setText(R.string.text_error_invalid_input)
            validate = false
        } else {
            validate = true
            mViewBinding.tvError.visibility = GONE
            mViewBinding.edtRegisterNumber.setBackgroundResource(R.drawable.bg_textbox)
        }
    }

//    override fun onDestroyView() {
//        try {
//            val fragment =
//                requireActivity().supportFragmentManager.fragments.first()?.childFragmentManager?.fragments?.last()
//            if (fragment is GeckoViewFragment || fragment is LiveFragment) {
//                (requireActivity() as MainActivity).requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
//            }
//        } catch (ex: Exception) {
//            Log.e(TAG, ex.toString())
//        }
//        super.onDestroyView()
//    }

    override fun onResume() {
        super.onResume()
        when (params.param.type) {
            // register
            0 -> {
                if (registerSuccess) viewLifecycleOwner.lifecycleScope.launch {
                    delay(Constants.DELAY_RESUME)
                    findNavController().navigate(
                        RegisterMemberFragmentDirections.showNumberLinkFragment()
                    )
                    findNavController().clearBackStack(R.id.profileFragment)
                }
            }
            // update/delete
            1 -> {
                if (updateSuccess) viewLifecycleOwner.lifecycleScope.launch {
                    delay(Constants.DELAY_RESUME)
                    findNavController().popBackStack(R.id.numberLinkFragment, false)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
        parentFragmentManager.fragments.firstOrNull()?.let {
            if (it is LiveFragment)
                (requireActivity() as MainActivity).requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
        }
    }

}

class IpatProgressDialog : DialogFragment() {
    private lateinit var binding: FragmentProgressDialogBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentProgressDialogBinding.inflate(layoutInflater)

        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)

        return dialog
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.clear()
    }
}