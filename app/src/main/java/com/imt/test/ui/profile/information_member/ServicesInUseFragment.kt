package com.imt.test.ui.profile.information_member

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.navigateSafely
import com.imt.test.databinding.FragmentServicesInUseBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ServicesInUseFragment : BaseFragment<RegisterViewModel, FragmentServicesInUseBinding>() {

    override val mViewModel: RegisterViewModel by activityViewModels<RegisterViewModel>()
    private lateinit var adapter: ServicesInUseAdapter


    override fun createViewBinding(inflater: LayoutInflater): FragmentServicesInUseBinding {
        return FragmentServicesInUseBinding.inflate(inflater)
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = ServicesInUseAdapter(mViewModel.getServiceList(), mViewModel::setService)
        mViewBinding.rcvServicesInUse.adapter = adapter

        mViewBinding.btnNext.setOnClickListener {
            findNavController().navigateSafely(ServicesInUseFragmentDirections.showTriggerForRegistrationFragment())
        }
        mViewBinding.tvSkip.setOnClickListener {
//            if (requireActivity() is AuthActivity) {
//                getUserInfo()
//            } else {
//                findNavController().popBackStack(R.id.profileFragment, false)
//            }
            findNavController().navigateSafely(ServicesInUseFragmentDirections.actionServicesInUseFragmentToConfirmRegistrationInformationFragment())
        }
    }

//    private fun getUserInfo() {
//        mViewModel.getUserInfo("aaa").observe(viewLifecycleOwner) { data ->
//            when (data.status) {
//                Status.LOADING -> {}
//                Status.SUCCESS -> {
//                    data.data?.let {
//                        val sharedPreferences = mContext.getSharedPreferences(
//                            getString(R.string.sharepref_user_info),
//                            AppCompatActivity.MODE_PRIVATE
//                        )
//                        val editor = sharedPreferences.edit()
//                        val gson = Gson()
//                        val json = gson.toJson(
//                            listOf(
//                                UserInfoModel(
//                                    siteUserId = it[0].siteUserId,
//                                    parsNo = it[0].parsNo,
//                                    pinCode = it[0].pinCode,
//                                    cjnCode = it[0].cjnCode
//                                )
//                            )
//                        )
//                        editor.putString(getString(R.string.key_user_info), json)
//                        editor.commit()
//                    }
//                }
//
//                Status.ERROR -> {
//                    Toast.makeText(mContext, "ERROR: ${data.message}", Toast.LENGTH_SHORT).show()
//                }
//            }
//        }.apply {
//            startActivity(Intent(activity, MainActivity::class.java))
//            getAndSendFCMToken()
//        }
//    }

//    private fun getAndSendFCMToken() {
////        FirebaseMessaging.getInstance().token
////            .addOnCompleteListener(OnCompleteListener { task ->
////                if (!task.isSuccessful) {
////                    Log.w("FCM", "Fetching FCM registration token failed", task.exception)
////                    return@OnCompleteListener
////                }
////                val token = task.result
////                val tknNum = "2"
////                mViewModel.pushToken("01234567890123456789012345678901", tknNum, token).observe(viewLifecycleOwner) {
////                    try {
////                        it.data?.let { it1 ->
////                            Log.d("FCM", "Send token success:" + it1.success)
////                        }
////                    } catch (_: Exception) {
////                    }
////                }
////            })
//        Utils.getAndSendFCMToken(mContext, viewLifecycleOwner, mViewModel::pushToken, mViewModel::dropToken)
//    }

}