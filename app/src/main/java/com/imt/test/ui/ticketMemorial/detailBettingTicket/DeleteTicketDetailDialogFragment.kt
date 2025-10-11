package com.imt.test.ui.ticketMemorial.detailBettingTicket

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.imt.test.databinding.FragmentDialogDeleteTicketBinding

class DeleteTicketDetailDialogFragment : DialogFragment() {
    private lateinit var binding: FragmentDialogDeleteTicketBinding

    companion object {
        fun newInstance(): DeleteTicketDetailDialogFragment {
            val frag = DeleteTicketDetailDialogFragment()
            frag.isCancelable = false
            return frag
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogDeleteTicketBinding.inflate(layoutInflater)
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        binding.btDeleteLater.setOnClickListener { dismiss() }

        binding.btDeleteTicket.setOnClickListener {
            setFragmentResult(
                DetailBettingTicketFragment.REQUEST_KEY,
                bundleOf(
                    DetailBettingTicketFragment.SHOULD_DELETE to true
                )
            )
            dismiss()
        }
        return dialog
    }
}