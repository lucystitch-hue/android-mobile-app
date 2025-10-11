package com.imt.test.ui.userGuide

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.imt.test.databinding.FragmentDialogTicketNotOnSaleBinding

class TicketNotOnSaleDialog : DialogFragment() {
    private lateinit var binding: FragmentDialogTicketNotOnSaleBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogTicketNotOnSaleBinding.inflate(layoutInflater)

        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        isCancelable = false
        binding.btClose20.setOnClickListener {
            dismiss()
        }

        return dialog
    }
}