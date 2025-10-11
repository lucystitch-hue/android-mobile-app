package com.imt.test.ui.profile

import android.annotation.SuppressLint
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.imt.test.BuildConfig.VERSION_NAME
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.ui.BiometricPromptUtils
import com.imt.test.common.util.*
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentProfileBinding
import com.imt.test.ui.models.RegistLinkNumberParam
import com.imt.test.ui.profile.register_member.isRegister
import com.imt.test.ui.profile.sign_out.SignOutDialogFragment
import com.imt.test.ui.userGuide.UnderAgeDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/*
* Oct 18, 2023: Check whether user is under 20 before using umaca
* */

@AndroidEntryPoint
class ProfileFragment : BaseFragment<ProfileViewModel, FragmentProfileBinding>() {
    private val TAG = "ProfileFragment"
    override val mViewModel: ProfileViewModel by hiltNavGraphViewModels(R.id.profileFragment)
    private lateinit var sharedPreferences: SharedPreferences
    override fun createViewBinding(inflater: LayoutInflater): FragmentProfileBinding {
        return FragmentProfileBinding.inflate(inflater)
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPreferences = requireContext().getSharedPreferences(
            getString(R.string.sharepref_notification), AppCompatActivity.MODE_PRIVATE
        )
        mViewBinding.tvVersionApp.text = getString(R.string.current_version_is) + " " + VERSION_NAME
        mViewBinding.rlNumberLink.setOnClickListener {
            BiometricPromptUtils.checkBiometricAuthentication(activity = requireActivity(), processSuccess = {
                if (Utils.isUserUnderage(requireContext())) UnderAgeDialogFragment().show(
                    childFragmentManager, null
                )
                else {
                    val currentIpatUser = Utils.getIpatList(requireContext())
                    if (currentIpatUser != null) {
                        findNavController().navigateSafely(ProfileFragmentDirections.moveProfilefragmentToNumberLinkFragment())
                    } else {
                        val params = RegistLinkNumberParam(
                            type = isRegister, flag = "1", indexUser = 1
                        )
                        findNavController().navigateSafely(
                            ProfileFragmentDirections.showRegisterMemberFragment(
                                params
                            )
                        )
                    }
                }
            })
        }

        mViewBinding.rlInformationMember.setOnClickListener {
            BiometricPromptUtils.checkBiometricAuthentication(activity = requireActivity(), processSuccess = {
                findNavController().navigateSafely(
                    ProfileFragmentDirections.showInformationMemberFragment()
                )
            })
        }

        mViewBinding.rlSettings.setOnClickListener {
            BiometricPromptUtils.checkBiometricAuthentication(activity = requireActivity(), processSuccess = {
                findNavController().navigateSafely(ProfileFragmentDirections.actionProfileFragmentToSettingsFragment())
            })

        }

//        mViewBinding.rlTESTNetTitle.setOnClickListener {
//            findNavController().navigateSafely(
//                ProfileFragmentDirections.moveToClubTestNet()
//            )
//        }

        mViewBinding.rlSignOut.setOnClickListener {
            BiometricPromptUtils.checkBiometricAuthentication(activity = requireActivity(), processSuccess = {
                SignOutDialogFragment().show(childFragmentManager, "null")
            })
        }
        mViewBinding.rlWithdrawal.setOnClickListener {
//            AppWithdrawalDialog().show(childFragmentManager, "null")
            BiometricPromptUtils.checkBiometricAuthentication(activity = requireActivity(), processSuccess = {
                findNavController().navigateSafely(ProfileFragmentDirections.moveToAppWithdrawal())
            })

        }

        mViewBinding.rlNotification.setOnClickListener {
            findNavController().navigateSafely(ProfileFragmentDirections.goToNoti())
        }
        mViewBinding.rlChangeEmail.setOnClickListener {
            BiometricPromptUtils.checkBiometricAuthentication(activity = requireActivity(), processSuccess = {
                requireActivity().blockUi(true)
                val userId = Utils.getUserId(mContext)
                mViewModel.checkChangeEmail(userId).observe(viewLifecycleOwner) {
                    when (it.status) {
                        Status.LOADING -> mViewBinding.progressIndicatorProfile.visibility = View.VISIBLE
                        Status.ERROR -> {
                            requireActivity().blockUi(false)
                            mViewBinding.progressIndicatorProfile.visibility = View.GONE
                            Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                        }

                        Status.SUCCESS -> {
                            mViewBinding.progressIndicatorProfile.visibility = View.GONE
                            it.data?.let { response ->
                                when (response.success) {
                                    true -> {
                                        findNavController().navigateSafely(ProfileFragmentDirections.moveToChangeEmail())
                                        requireActivity().blockUi(false)
                                    }

                                    false -> {
                                        OncePerDayDialog().show(childFragmentManager, null)
                                    }
                                }
                            }
                        }
                    }
                }
            })
        }
        mViewBinding.rlChangePassword.setOnClickListener {
            BiometricPromptUtils.checkBiometricAuthentication(activity = requireActivity(), processSuccess = {
                val userId = Utils.getUserId(mContext)
                requireActivity().blockUi(true)
                mViewModel.checkChangePassword(userId).observe(viewLifecycleOwner) {
                    when (it.status) {
                        Status.LOADING -> mViewBinding.progressIndicatorProfile.visibility = View.VISIBLE
                        Status.ERROR -> {
                            requireActivity().blockUi(false)
                            mViewBinding.progressIndicatorProfile.visibility = View.GONE
                            Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                        }

                        Status.SUCCESS -> {
                            mViewBinding.progressIndicatorProfile.visibility = View.GONE
                            it.data?.let { response ->
                                when (response.success) {
                                    true -> {
                                        findNavController().navigateSafely(
                                            ProfileFragmentDirections.actionProfileFragmentToSendOtpFragment(
                                                actionType = ActionType.CHANGE_CURRENT_PASSWORD
                                            )
                                        )
                                        requireActivity().blockUi(false)
                                    }

                                    false -> {
                                        OncePerDayDialog().show(childFragmentManager, null)
                                    }
                                }
                            }
                        }
                    }
                }
            })
        }

        mViewBinding.rlPrivacyPolicy.setOnClickListener {
            findNavController().navigateSafely(
                ProfileFragmentDirections.actionProfileFragmentToWebViewFragment(
                    Constants.TEST_PRIVACY
                )
            )
        }
        mViewBinding.rlUsagePolicy.setOnClickListener {
            findNavController().navigateSafely(
                ProfileFragmentDirections.actionProfileFragmentToWebViewFragment(
                    Constants.TEST_TERMS
                )
            )
        }

        mViewBinding.rlQuestionnaires.setOnClickListener {
            findNavController().navigateSafely(ProfileFragmentDirections.actionProfileFragmentToQuestionnairesFragment())
        }

        mViewBinding.rlInquiriesOrImprovementRequests.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.FAQ)))
        }

        mViewBinding.rlInquiry.setOnClickListener {
            findNavController().navigateSafely(ProfileFragmentDirections.actionProfileFragmentToInquiriesOrImprovementRequestsFragment())
        }
        mViewBinding.rlContact.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.TEST_CONTACT)))
        }

        mViewBinding.rlBiometric.setOnClickListener {
            BiometricPromptUtils.checkBiometricAuthentication(activity = requireActivity(), processSuccess = {
                findNavController().navigateSafely(ProfileFragmentDirections.actionProfileFragmentToBiometricSettingFragment())
            })
        }
        mViewBinding.rlUmaca.setOnClickListener {
            BiometricPromptUtils.checkBiometricAuthentication(activity = requireActivity(), processSuccess = {
                if (Utils.isUserUnderage(mContext)) UnderAgeDialogFragment().show(childFragmentManager, "null")
                else viewLifecycleOwner.lifecycleScope.launch {
                    mViewModel.getUmaca(Utils.getUserId(mContext))?.let {
                        findNavController().navigateSafely(ProfileFragmentDirections.actionProfileFragmentToUmacaInfoFragment())
                    } ?: run {
                        findNavController().navigateSafely(
                            ProfileFragmentDirections.actionProfileFragmentToUmacaRegisterFragment(
                                UmacaAction.REGISTER
                            )
                        )
                    }
                }
            })
        }

        mViewBinding.rlPriorityDisplaySettings.setOnClickListener {
            BiometricPromptUtils.checkBiometricAuthentication(
                activity = requireActivity(),
                processSuccess = {
                    findNavController().navigateSafely(ProfileFragmentDirections.actionProfileFragmentToPrioritySettingsFragment())
                }
            )
        }
    }
}