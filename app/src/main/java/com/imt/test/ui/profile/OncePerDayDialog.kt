package com.imt.test.ui.profile

import android.app.Dialog
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.imt.test.common.util.blockUi
import com.imt.test.databinding.FragmentDialogOncePerDayBinding

class OncePerDayDialog : DialogFragment() {
    private lateinit var binding: FragmentDialogOncePerDayBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogOncePerDayBinding.inflate(layoutInflater)

        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        binding.btCloseOnce.setOnClickListener {
            dismiss()
        }
        isCancelable = false

        return dialog
    }

    override fun onDismiss(dialog: DialogInterface) {
        requireActivity().blockUi(false)
        super.onDismiss(dialog)
    }
}