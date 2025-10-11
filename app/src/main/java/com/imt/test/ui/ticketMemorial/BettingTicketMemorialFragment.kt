package com.imt.test.ui.ticketMemorial

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.navigation.fragment.findNavController
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.Utils
import com.imt.test.common.util.navigateSafely
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentBettingTicketMemorialBinding
import com.imt.test.ui.ticketMemorial.scanQRCode.OverSizeErrorDialog
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class BettingTicketMemorialFragment :
    BaseFragment<BettingTicketMemorialViewModel, FragmentBettingTicketMemorialBinding>() {
    override val mViewModel: BettingTicketMemorialViewModel by hiltNavGraphViewModels(R.id.bettingTicketMemorialFragment)

    /*
    private lateinit var qrCode1: String
    private lateinit var qrCode2: String
    private var isOverSize: Boolean = false
    private lateinit var idTicketFirst: String
     */
    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) {
                // Permission is granted. Continue the action or workflow in your
                // app.
                isListOver100()
            } else {
                // Explain to the user that the feature is unavailable because the
                // feature requires a permission that the user has denied. At the
                // same time, respect the user's decision. Don't link to system
                // settings in an effort to convince the user to change their
                // decision.
                Toast.makeText(
                    requireContext(),
                    "Camera permission is required",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    companion object {
        const val RESULT = "RESULT"
    }

    override fun createViewBinding(inflater: LayoutInflater): FragmentBettingTicketMemorialBinding {
        return FragmentBettingTicketMemorialBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mViewBinding.btnSeeBettingTicket.setOnClickListener {
            findNavController().navigateSafely(BettingTicketMemorialFragmentDirections.actionBettingTicketMemorialFragmentToListBettingTicketMemorialFragment())
        }
        mViewBinding.btnRegisterBettingTicket.setOnClickListener {
            requestPermissionLauncher.launch(android.Manifest.permission.CAMERA)
//            isListOver100()
//            mViewBinding.lnImageScanQrCode.isClickable = false
        }
    }

//    //Instead of onActivityResult() method use this one
//    private var qrCodeFirstActivityResultLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
//        ActivityResultContracts.StartActivityForResult()
//    ) { result: ActivityResult ->
//        if (result.resultCode == Activity.RESULT_OK) {
//            val intent = result.data
//            val resultString = intent?.getStringExtra(RESULT)
//            qrCode1 = resultString.toString()
//            //scan right qr code
//            val newBundle = Bundle()
//            newBundle.putInt(isLeftQrCode, TYPE_RIGHT)
//            val newIntent = Intent(mContext, ScanQrCodeActivity::class.java)
//            newIntent.putExtras(newBundle)
//            qrCodeSecondActivityResultLauncher.launch(newIntent)
//        }
//    }
//    private var qrCodeSecondActivityResultLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
//        ActivityResultContracts.StartActivityForResult()
//    ) { result: ActivityResult ->
//        if (result.resultCode == Activity.RESULT_OK) {
//            val intent = result.data
//            val resultString = intent?.getStringExtra(RESULT)
//            qrCode2 = resultString.toString()
//            val finalQrCode = qrCode1 + qrCode2
//            if (qrCode1 == qrCode2) {
//                showInvalidDialog()
//            } else {
//                regist(finalQrCode)
//            }
//        }
//    }

    private fun isListOver100() {
        val userId = Utils.getUserId(mContext)
        mViewModel.getUrgentNotice().observe(viewLifecycleOwner) { data ->
            when (data.status) {
                Status.LOADING -> {
                    mViewBinding.progressBar.show()
                    mViewBinding.btnRegisterBettingTicket.isClickable = false
                }

                Status.SUCCESS -> {
                    data.data?.let { baseResponseUiModel ->
                        val maxValue =
                            baseResponseUiModel.aysy01?.firstOrNull { elem -> elem?.sys01keycode == "0002" }?.sys01value?.toIntOrNull()
                        maxValue?.let { maxVal ->
                            mViewModel.fetchListBettingTickets(userId = userId).observe(viewLifecycleOwner) { data ->
                                when (data.status) {
                                    Status.LOADING -> {}
                                    Status.SUCCESS -> {
                                        mViewBinding.progressBar.hide()
                                        mViewBinding.btnRegisterBettingTicket.isClickable = true
                                        data.data?.let { it1 ->
                                            if (it1.size >= maxVal) {
                                                OverSizeErrorDialog.newInstance(maxValue)
                                                    .show(childFragmentManager, null)
                                            } else {
                                                findNavController().navigateSafely(
                                                    BettingTicketMemorialFragmentDirections.actionBettingTicketMemorialFragmentToScanQrLeftFragment()
                                                )
                                            }
                                        }
                                    }

                                    Status.ERROR -> {
                                        mViewBinding.progressBar.hide()
                                        mViewBinding.btnRegisterBettingTicket.isClickable = true
                                        data.message?.let { msg ->
                                            Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }
                        } ?: run {
                            mViewBinding.progressBar.hide()
                            mViewBinding.btnRegisterBettingTicket.isClickable = true
                        }

                    } ?: run {
                        mViewBinding.progressBar.hide()
                        mViewBinding.btnRegisterBettingTicket.isClickable = true
                    }
                }

                Status.ERROR -> {
                    mViewBinding.progressBar.hide()
                    mViewBinding.btnRegisterBettingTicket.isClickable = true
                    data.message?.let { msg ->
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        //            .apply {
//            if(isOverSize){
//                showDialogOverSize100()
//            }else{
//                onClickScanQr()
//            }
//        }
    }

//    private fun regist(qrCode: String) {
//        val userId = try {
//            Gson().fromJson(
//                SharedPrefUtils.getStringData(requireContext(), SharedPrefUtils.USER_INFO_LOGGED_IN),
//                UserInfoDataUiModel::class.java
//            ).userId
//        } catch (ex: Exception) {
//            Log.e("BettingTicketMemorialFragment", ex.toString())
//            ""
//        }
//        mViewModel.registBakenImage(userId = userId ?: "", qrCode).observe(viewLifecycleOwner) { data ->
//            when (data.status) {
//                Status.LOADING -> {
//                }
//
//                Status.SUCCESS -> {
//                    if (data.data != null) {
//                        try {
//                            if (data.data.memorialId.isNullOrEmpty() || data.data.image.isNullOrEmpty()) {
//                                showInvalidDialog()
//                            } else {
//                                if (findNavController().currentDestination == findNavController().findDestination(R.id.bettingTicketMemorialFragment)) {
//                                    findNavController().navigateSafely(BettingTicketMemorialFragmentDirections.showResultScanQrCode())
//                                }
//                            }
//                        } catch (_: Exception) {
//                        }
//                    } else {
//                        showInvalidDialog()
//                    }
//                }
//
//                Status.ERROR -> {
//                    showInvalidDialog()
//                }
//            }
//        }
//        val bundle = Bundle()
//        bundle.clear()
//    }

//    private fun showInvalidDialog() {
//        val bundle = Bundle()
//        bundle.putInt(isLeftQrCode, TYPE_ERROR)
//        val intent = Intent(mContext, ScanQrCodeActivity::class.java)
//        intent.putExtras(bundle)
//        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
//        qrCodeFirstActivityResultLauncher.launch(intent)
//        Handler(Looper.getMainLooper()).postDelayed({
//            mViewBinding.lnImageScanQrCode.isClickable = true
//        }, 1000)
////        val builder = AlertDialog.Builder(mContext)
////        builder.setMessage(str)
////            .setPositiveButton(
////                R.string.done
////            ) { dialog, _ ->
////                dialog.cancel()
////            }
////        // Create the AlertDialog object and return it
////        builder.create()
////        builder.show()
//    }

    private fun showDialogOverSize100() {
        val errorDialog = OverSizeErrorDialog()
        errorDialog.show(childFragmentManager, "null")
//        Handler(Looper.getMainLooper()).postDelayed({
//            mViewBinding.lnImageScanQrCode.isClickable = true
//        }, 1000)
    }

//    private fun onClickScanQr() {
//        val bundle = Bundle()
//        bundle.putInt(isLeftQrCode, TYPE_LEFT)
//        val intent = Intent(mContext, ScanQrCodeActivity::class.java)
//        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
//        intent.putExtras(bundle)
//        qrCodeFirstActivityResultLauncher.launch(intent)
//        Handler(Looper.getMainLooper()).postDelayed({
//            mViewBinding.lnImageScanQrCode.isClickable = true
//        }, 2000)
//    }

//    fun onDismissOver100Dialog() {
//        val userId = try {
//            Gson().fromJson(
//                SharedPrefUtils.getStringData(requireContext(), SharedPrefUtils.USER_INFO_LOGGED_IN),
//                UserInfoDataUiModel::class.java
//            ).userId
//        } catch (ex: Exception) {
//            Log.e("BettingTicketMemorialFragment", ex.toString())
//            ""
//        }
//        if (idTicketFirst.isNotEmpty() && isOverSize) {
//            mViewModel.removeItem(userId = userId ?: "", idTicketFirst).observe(viewLifecycleOwner) { data ->
//                when (data.status) {
//                    Status.LOADING -> {
//                    }
//
//                    Status.SUCCESS -> {
//                        if (data.data != null) {
//                            try {
//
//                            } catch (_: Exception) {
//                            }
//                        }
//                    }
//
//                    Status.ERROR -> {
//                    }
//                }
//            }
//        }
//    }
}