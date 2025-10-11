package com.imt.test.ui.ticketMemorial.scanQRCode

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.View
import android.view.WindowManager
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.imt.test.R
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.databinding.FragmentDialogOverSizeErrorBinding
import com.imt.test.databinding.FragmentDialogScanQrErrorBinding
import com.imt.test.databinding.FragmentDialogScanQrGuideBinding

class ScanQrCodeErrorDialogFragment : DialogFragment() {
    private lateinit var binding: FragmentDialogScanQrErrorBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogScanQrErrorBinding.inflate(layoutInflater)
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        binding.btnClose.setOnClickListener { onClickDismiss() }
        isCancelable = false
        return dialog
    }

    private fun onClickDismiss() {
        dialog?.dismiss()
        findNavController().popBackStack()
    }
}

class ScanQrCodeGuideDialogFragment : DialogFragment() {
    private lateinit var binding: FragmentDialogScanQrGuideBinding
    private var isSelected: Boolean = false

    companion object {
        const val REQUEST_KEY = "scan_qr_request_key"
        const val POPUP_DONE = " pop_up_done"
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogScanQrGuideBinding.inflate(layoutInflater)

        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        binding.tvTitle.text = getString(R.string.title_scan_qr_guide_1)
        binding.tvDescription.text = getString(R.string.content_scan_left_qr_guide)
        binding.imageView.setImageResource(R.drawable.img_qr_guide_left)
        binding.tvNext.text = getString(R.string.next)

        binding.tvNext.setOnClickListener {
            when (binding.tvNext.text) {
                getString(R.string.next) -> {
                    binding.tvTitle.text = getString(R.string.title_scan_qr_guide_2)
                    binding.tvDescription.text = getString(R.string.content_scan_right_qr_guide)
                    binding.imageView.setImageResource(R.drawable.img_qr_guide_right)
                    binding.tvNext.text = getString(R.string.shoot)
                    binding.checkBoxShowAgain.visibility = View.VISIBLE
                }

                getString(R.string.shoot) -> {
                    SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.SKIP_SCAN_QR_GUIDE_DIALOG, isSelected)
                    requireActivity().supportFragmentManager.setFragmentResult(
                        REQUEST_KEY,
                        bundleOf(POPUP_DONE to true)
                    )
                    dismiss()
                }
            }
        }
        binding.checkBoxShowAgain.setOnCheckedChangeListener { _, it ->
            isSelected = it
        }
        isCancelable = false
        return dialog
    }
}

class OverSizeErrorDialog : DialogFragment() {
    private lateinit var binding: FragmentDialogOverSizeErrorBinding

    companion object {
        private const val MAX_SIZE = "max_size"

        fun newInstance(maxValue: Int): OverSizeErrorDialog {
            val frag = OverSizeErrorDialog()
            val args = Bundle()
            args.putInt(MAX_SIZE, maxValue)
            frag.arguments = args
            frag.isCancelable = false
            return frag
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogOverSizeErrorBinding.inflate(layoutInflater)
        val maxValue = arguments?.getInt(MAX_SIZE) ?: 0
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        setTextContent(maxValue)
        binding.btnClose.setOnClickListener { this.dismiss() }
        isCancelable = false
        return dialog
    }

    private fun setTextContent(value: Int) {
        val ss =
            SpannableString("Currently, the maximum number of ${value} registrations has been reached, so new registrations cannot be made. Please increase the available space by deleting ticket images.")
        val idx = ss.indexOf("$value")
        ss.setSpan(
            ForegroundColorSpan(requireContext().getColor(R.color.bg_type_red)),
            idx,
            idx + "$value".length + 1,
            Spannable.SPAN_INCLUSIVE_INCLUSIVE
        )
        binding.tvDescription.text = ss
    }
}