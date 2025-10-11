package com.imt.test.ui.ticketMemorial.resultScanQrCode

import android.app.AlertDialog
import android.app.Dialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.VISIBLE
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.hilt.navigation.fragment.hiltNavGraphViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.imt.test.R
import com.imt.test.common.ui.BaseFragment
import com.imt.test.common.util.Utils
import com.imt.test.common.util.navigateSafely
import com.imt.test.data.network.common.Status
import com.imt.test.databinding.FragmentProgressDialogBinding
import com.imt.test.databinding.FragmentResultScanQrCodeBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class ResultScanQrCodeFragment :
    BaseFragment<ResultScanQrCodeViewModel, FragmentResultScanQrCodeBinding>() {
    override val mViewModel: ResultScanQrCodeViewModel by hiltNavGraphViewModels(R.id.resultScanQrCodeFragment)

    private lateinit var qrCode1: String
    private lateinit var qrCode2: String
    private var isOverSize: Boolean = false
    private lateinit var idTicketFirst: String

//    //Instead of onActivityResult() method use this one
//    private var qrCodeFirstActivityResultLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
//        ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
//        if (result.resultCode == Activity.RESULT_OK) {
//            val intent = result.data
//            val resultString = intent?.getStringExtra(BettingTicketMemorialFragment.RESULT)
//            qrCode1 = resultString.toString()
//            //scan right qr code
//            val newBundle = Bundle()
//            newBundle.putInt(isLeftQrCode, ScanQrCodeActivity.TYPE_RIGHT)
//            val newIntent = Intent(mContext, ScanQrCodeActivity::class.java)
//            newIntent.putExtras(newBundle)
//            qrCodeSecondActivityResultLauncher.launch(newIntent)
//        }
//    }
//    private var qrCodeSecondActivityResultLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
//        ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
//        if (result.resultCode == Activity.RESULT_OK) {
//            val intent = result.data
//            val resultString = intent?.getStringExtra(BettingTicketMemorialFragment.RESULT)
//            qrCode2 = resultString.toString()
//            val finalQrCode = qrCode1 + qrCode2
//            regist(finalQrCode)
//        }
//    }

    override fun createViewBinding(inflater: LayoutInflater): FragmentResultScanQrCodeBinding {
        return FragmentResultScanQrCodeBinding.inflate(inflater)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        mViewBinding.imageView3.setImageBitmap(decodedByte)

        val progressDialog = ProgressDialog()

        if (mViewModel.showLoading) {
            progressDialog.isCancelable = false
            progressDialog.show(childFragmentManager, "null")

            viewLifecycleOwner.lifecycleScope.launch {
                delay(8000L)
                mViewBinding.textView7.visibility = VISIBLE
                mViewBinding.btnSeeBettingTicket.backgroundTintList = ColorStateList.valueOf(
                    resources.getColor(R.color.dark_orange, null)
                )
                mViewModel.showLoading = false
                try {
                    progressDialog.dismiss()
                } catch (ex: Exception) {
                    Log.e("ResultScanQrCodeFragment", ex.stackTraceToString())
                }
            }
        } else {
            mViewBinding.textView7.visibility = VISIBLE
            mViewBinding.btnSeeBettingTicket.backgroundTintList = ColorStateList.valueOf(
                resources.getColor(R.color.dark_orange, null)
            )
        }
        mViewBinding.btnRegisterNewBettingTicket.setOnClickListener {
            isListOver100()
        }
        mViewBinding.btnSeeBettingTicket.setOnClickListener {
            findNavController().navigateSafely(
                ResultScanQrCodeFragmentDirections.moveToListBettingTicket()
            )
        }
    }

    private fun regist(qrCode: String) {
        val userId = Utils.getUserId(mContext)
        mViewModel.registBakenImage(userId = userId, qrCode).observe(viewLifecycleOwner) { data ->
            when (data.status) {
                Status.LOADING -> {
                }

                Status.SUCCESS -> {
                    if (data.data != null) {
                        try {
                            if (data.data.memorialId.isNullOrEmpty() || data.data.image.isNullOrEmpty()) {
                                showInvalidDialog()
                            } else {
                                registImageOver100()
                            }
                        } catch (_: Exception) {
                        }
                    } else {
                        showInvalidDialog()
                    }
                }

                Status.ERROR -> {
                    showInvalidDialog()
                }
            }
        }
        val bundle = Bundle()
        bundle.clear()
    }

    private fun showInvalidDialog() {
//        val bundle = Bundle()
//        bundle.putInt(isLeftQrCode, ScanQrCodeActivity.TYPE_ERROR)
//        val intent = Intent(mContext, ScanQrCodeActivity::class.java)
//        intent.putExtras(bundle)
//        qrCodeFirstActivityResultLauncher.launch(intent)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.clear()
    }

    private fun isListOver100() {
        val userId = Utils.getUserId(mContext)
        mViewModel.fetchListBettingTickets(userId = userId).observe(viewLifecycleOwner) { data ->
            when (data.status) {
                Status.LOADING -> {
                }

                Status.SUCCESS -> {
                    data.data?.let { it1 ->
                        isOverSize = if (it1.size >= 100) {
                            showDialogOverSize100()
                            idTicketFirst = it1[0].memorialId
                            true
                        } else {
                            onClickScanQr()
                            false
                        }
                    }
                }

                Status.ERROR -> {
                }
            }
        }
    }

    private fun showDialogOverSize100() {
//        val errorDialog = OverSizeErrorDialog()
//        errorDialog.isCancelable = false
//        errorDialog.show(childFragmentManager, "null")
    }

    fun onClickScanQr() {
//        val bundle = Bundle()
//        bundle.putInt(isLeftQrCode, ScanQrCodeActivity.TYPE_LEFT)
//        val intent = Intent(mContext, ScanQrCodeActivity::class.java)
//        intent.putExtras(bundle)
//        qrCodeFirstActivityResultLauncher.launch(intent)
    }

    private fun registImageOver100() {
        if (isOverSize) {
            val userId = Utils.getUserId(mContext)
            mViewModel.removeItem(userId = userId, idTicketFirst).observe(viewLifecycleOwner) { data ->
                when (data.status) {
                    Status.LOADING -> {
                    }

                    Status.SUCCESS -> {
                        if (data.data != null) {
                            try {

                            } catch (_: Exception) {
                            }
                        }
                    }

                    Status.ERROR -> {
                    }
                }
            }
        }
    }
}

class ProgressDialog : DialogFragment() {
    private lateinit var binding: FragmentProgressDialogBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentProgressDialogBinding.inflate(layoutInflater)

        val builder = AlertDialog.Builder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        return dialog
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.clear()
    }
}