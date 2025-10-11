package com.imt.test.ui.skip_login

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.imt.test.BuildConfig
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.util.Utils
import com.imt.test.databinding.FragmentDialogSkipLoginBinding
import com.imt.test.ui.models.UmacaUiModel
import com.imt.test.ui.models.UserInfoModel
import com.imt.test.ui.userGuide.TicketNotOnSaleDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL
import java.nio.charset.Charset

class SkipLoginDialogFragment : DialogFragment() {
    private lateinit var binding: FragmentDialogSkipLoginBinding
    private lateinit var mContext: Context
    private var mCallback: SkipLoginInterface? = null

    companion object {
        private const val IPAT_NO = "ipat_no"
        private const val IPAT_PASS = "ipat_pass"
        private const val IPAT_PARS = "ipat_pars"
        private const val UMACA_NO = "umaca_no"
        private const val UMACA_DOB = "umaca_dob"
        private const val UMACA_PASS = "umaca_pass"


        fun newInstance(
            ipatNo: String, ipatPass: String, ipatPars: String,
            umacaNo: String, umacaDob: String, umacaPass: String
        ): SkipLoginDialogFragment {
            val frag = SkipLoginDialogFragment()
            val args = Bundle()
            args.putString(IPAT_NO, ipatNo)
            args.putString(IPAT_PARS, ipatPars)
            args.putString(IPAT_PASS, ipatPass)
            args.putString(UMACA_NO, umacaNo)
            args.putString(UMACA_DOB, umacaDob)
            args.putString(UMACA_PASS, umacaPass)
            frag.arguments = args
            return frag
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mContext = context
        try {
            mCallback = activity as SkipLoginInterface
        } catch (e: ClassCastException) {
            Log.d("SkipLoginDialogFragment", "Activity doesn't implement the SkipLoginDialogFragment interface")
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogSkipLoginBinding.inflate(layoutInflater)
        val ipatNo = arguments?.getString(IPAT_NO) ?: ""
        val ipatPass = arguments?.getString(IPAT_PASS) ?: ""
        val ipatPars = arguments?.getString(IPAT_PARS) ?: ""
        val umacaNo = arguments?.getString(UMACA_NO) ?: ""
        val umacaDob = arguments?.getString(UMACA_DOB) ?: ""
        val umacaPass = arguments?.getString(UMACA_PASS) ?: ""
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setGravity(Gravity.BOTTOM)
        setUpIpatButton(ipatNo, ipatPass, ipatPars)
        setUpUmacaButton(umacaNo, umacaDob, umacaPass)
        binding.viewPadding.setOnClickListener {
            dismiss()
        }
        return dialog
    }

    private fun setUpIpatButton(ipatNo: String, ipatPass: String, ipatPars: String) {
        val userInfo = UserInfoModel(
            siteUserId = ipatNo,
            parsNo = ipatPars,
            pinCode = ipatPass,
            cjnCode = null
        )
        binding.btIpat.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_SKIP_LOGIN_ONLINE_VOTING_BTN)
            requireActivity().apply {
                lifecycleScope.launch {
                    try {
                        val supervisorJob = SupervisorJob()
                        when (ipatNo.startsWith("20")) {
                            // DIRECT
                            true -> {
                                val htmlJob = async(supervisorJob + Dispatchers.IO) {
                                    URL(Constants.DIRECT_TEST).readText(
                                        Charset.forName(
                                            "euc-jp"
                                        )
                                    )
                                }
                                val htmlText = htmlJob.await()
                                val uhIdx = htmlText.indexOf("NAME=uh VALUE=\"")
                                // NOT VOTING TIME
                                if (uhIdx == -1) {
                                    mContext.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW, Uri.parse(Constants.DIRECT_TEST)
                                        )
                                    )
                                }
                                // VOTING TIME
                                else {
                                    processUh(htmlText, uhIdx, Constants.SKIP_LOGIN_DIRECT, userInfo)
                                }
                            }
                            // IPAT or N-IPAT
                            else -> {
                                val htmlJob = async(supervisorJob + Dispatchers.IO) {
                                    URL(Constants.IPAT).readText(
                                        Charset.forName("euc-jp")
                                    )
                                }
                                val htmlText = htmlJob.await()
                                val uhIdx = htmlText.indexOf("NAME=uh VALUE=\"")
                                // NOT VOTING TIME
                                if (uhIdx == -1) {
                                    val htmlLocalJob = async(supervisorJob + Dispatchers.IO) {
                                        URL(Constants.LOCAL_IPAT).readText(Charset.forName("euc-jp"))
                                    }
                                    val htmlTextLocal = htmlLocalJob.await()
                                    val uhIdxLocal = htmlTextLocal.indexOf("NAME=uh VALUE=\"")
                                    if (uhIdxLocal == -1) {
                                        // NOT VOTING TIME (LOCAL)
//                                        mContext.startActivity(
//                                            Intent(
//                                                Intent.ACTION_VIEW, Uri.parse(Constants.IPAT)
//                                            )
//                                        )
                                        TicketNotOnSaleDialog().show(supportFragmentManager, null)
                                    }
                                    // VOTING TIME (LOCAL)
                                    else processUh(
                                        htmlTextLocal, uhIdxLocal, Constants.SKIP_LOGIN_LOCAL_IPAT, userInfo
                                    )
                                }
                                // VOTING TIME
                                else {
//                                    processUh(
//                                        htmlText, uhIdx, Constants.SKIP_LOGIN_IPAT, userInfo
//                                    )
                                    mCallback?.onSelected(Constants.SKIP_LOGIN_WEBVIEW)
                                }
                            }
                        }
                    } catch (ex: Exception) {
                        Toast.makeText(
                            mContext, getString(R.string.connection_error), Toast.LENGTH_SHORT
                        ).show()
                        Log.e("SkipLoginDialogFragment", ex.stackTraceToString())
                    }
                }
            }
            dismiss()
        }
    }

    private fun setUpUmacaButton(umacaNo: String, umacaDob: String, umacaPass: String) {
        val umacaInfo = UmacaUiModel(
            accountNo = umacaNo,
            birthday = umacaDob,
            pin = umacaPass,
            isSelected = true
        )
        binding.btUmaca.setOnClickListener {
            Utils.logEventAF(mContext, Constants.AF_SKIP_LOGIN_UMACA_BTN)
            requireActivity().apply {
                lifecycleScope.launch {
                    try {
                        val htmlJob = async(SupervisorJob() + Dispatchers.IO) {
                            URL(Constants.UMACA_LOGIN).readText(
                                Charset.forName(
                                    "euc-jp"
                                )
                            )
                        }
                        htmlJob.await().apply {
                            val idx = this.indexOf("NAME=uh VALUE=\"")
                            if (idx != -1) processUhUmaca(umacaInfo, this, idx)
                            else mContext.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.UMACA_LOGIN)))
                        }
                    } catch (ex: Exception) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                mContext,
                                getString(R.string.connection_error),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        Log.e("SkipLoginDialogFragment", ex.stackTraceToString())
                    }
                }
            }
            dismiss()
        }
    }

    private fun processUh(htmlText: String, uhIdx: Int, url: String, userInfo: UserInfoModel) {
        var idx = uhIdx + "NAME=uh VALUE=\"".length
        val uh = StringBuilder()
        while (htmlText[idx] != '\"') {
            uh.append(htmlText[idx])
            idx++
        }
        Log.i("Skip Login", "uh = $uh")
        val g = "730"
        val i = userInfo.siteUserId
        val p = userInfo.pinCode
        val r = userInfo.parsNo
        val lf = "1"
        // uh + g + ipr + p + r + lf
        "$url$uh&$g&$i$p$r&$i&$p&$r&$lf".apply {
            Log.d("SkipLoginDialogFragment", this)
            mContext.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(this)))
        }
    }

    private fun processUhUmaca(umacaUiModel: UmacaUiModel, htmlText: String, uhIdx: Int) {
        var idx = uhIdx + "NAME=uh VALUE=\"".length
        val uh = StringBuilder()
        while (htmlText[idx] != '\"') {
            uh.append(htmlText[idx])
            idx++
        }
        val g = "780"
        val uu = "${umacaUiModel.accountNo}${umacaUiModel.birthday}${umacaUiModel.pin}"
        val ulf = "1"
        "${BuildConfig.UMACA_SKIP_LOGIN}?$uh&$g&$uu&$ulf".apply {
            Log.d("SkipLoginDialogFragment", this)
            mContext.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(this)))
        }
    }
}