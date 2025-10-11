/*
* Date: March 7, 2024
* Description: Remove Encryption
* */
package com.imt.test.ui.profile.change_infomation_user

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import com.google.gson.Gson
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.*
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentChangeInformationUserBinding
import com.imt.test.ui.models.UserInfoDataUiModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChangeInformationUserFragment :
    BaseFragment<ChangeInformationUserViewModel, FragmentChangeInformationUserBinding>() {
    override val mViewModel: ChangeInformationUserViewModel by hiltNavGraphViewModels(R.id.changeInformationUserFragment)

    override fun createViewBinding(inflater: LayoutInflater): FragmentChangeInformationUserBinding {
        return FragmentChangeInformationUserBinding.inflate(inflater)
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewBinding.btnChange.setOnClickListener {
            findNavController().navigateSafely(
                ChangeInformationUserFragmentDirections.showInputChangeInformationUser(
                    mViewModel.userInfo.value
                )
            )
        }

        val userInfo = try {
            Gson().fromJson(
                SharedPrefUtils.getStringData(requireContext(), SharedPrefUtils.USER_INFO_LOGGED_IN),
                UserInfoDataUiModel::class.java
            )
        } catch (_: Exception) {
            null
        }
        userInfo?.let {
            mViewModel.setUserInfo(it)
        }

//        checkTokenStatus()

        mViewModel.userInfo.observe(viewLifecycleOwner) {
            it.birthday?.let { birthday ->
                Utils.convertToJpnDate(birthday).apply {
                    if (this.isNotEmpty()) mViewBinding.tvInfoDoB.text = this
                    else mViewBinding.tvInfoDoB.text = birthday
                }
            }
            it.postCode?.let { postalCode -> mViewBinding.tvInfoPostalCode.text = postalCode }
            it.sex?.let { sex ->
                if (sex.toIntOrNull() == null) mViewBinding.tvInfoGender.text = sex
                else try {
                    mViewBinding.tvInfoGender.text = genderList[sex.toInt()]
                } catch (_: Exception) {
                    mViewBinding.tvInfoGender.text = genderList[0]
                }
            }
            it.job?.let { job ->
                if (job.toIntOrNull() == null) mViewBinding.tvInfoJob.text = job
                else try {
                    mViewBinding.tvInfoJob.text = jobList[job.toInt()]
                } catch (_: Exception) {
                    mViewBinding.tvInfoJob.text = jobList[0]
                }
            }
            it.racingStartYear?.let { year ->
                if (year.toIntOrNull() == null) mViewBinding.tvInfoYearInterest.text = year
                else mViewBinding.tvInfoYearInterest.text = "$year"
            }
        }

        mViewModel.getUserInfoLoggedIn(userInfo?.userId.toString()).observe(viewLifecycleOwner) { resource ->
            when (resource.status) {
                Status.LOADING -> {}
                Status.SUCCESS -> resource.data?.let { response ->
                    when (response.success) {
                        false -> response.message?.let {
                            Toast.makeText(requireContext(), response.message, Toast.LENGTH_SHORT).show()
                        }

                        true -> {
                            response.data?.run {
//                                val oldUserInfo = Gson().fromJson(
//                                    SharedPrefUtils.getStringData(
//                                        requireContext(),
//                                        SharedPrefUtils.USER_INFO_LOGGED_IN
//                                    ),
//                                    UserInfoDataUiModel::class.java
//                                )
//                                val newUserInfo = oldUserInfo.copy(
//                                    birthday = this.birthday,
//                                    sex = this.sex,
//                                    job = this.job,
//                                    postCode = this.postCode,
//                                    racingStartYear = this.racingStartYear
//                                )
                                SharedPrefUtils.saveData(
                                    requireContext(),
                                    SharedPrefUtils.USER_INFO_LOGGED_IN,
                                    Gson().toJson(this)
                                )
                                mViewModel.setUserInfo(this)
                            }
                        }
                    }
                }

                Status.ERROR -> {
                    Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                }
            }

        }
    }

//    private fun checkTokenStatus() {
//        if (SharedPrefUtils.getBooleanData(requireContext(), SharedPrefUtils.IS_LOGGED_IN)) {
//            SharedPrefUtils.getStringData(requireContext(), SharedPrefUtils.EXPIRE_AT)?.let {
//                val time = Gson().fromJson(it, LocalDateTime::class.java)
//                if (LocalDateTime.now().isAfter(time)) {
//                    SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.IS_LOGGED_IN, false)
//                    MaterialAlertDialogBuilder(requireContext()).setMessage("Token expired, please login again")
//                        .setOnDismissListener {
//                            val intent = Intent(requireContext(), AuthActivity::class.java)
//                            startActivity(intent)
//                            requireActivity().finish()
//                        }.show()
//                }
//            }
//        }
//    }
}