package com.imt.test.ui.ticketMemorial.listBettingTicketMemorial

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.imt.test.databinding.FragmentDialogDeleteTicketBinding


class DeleteTicketDialogFragment : DialogFragment() {
    private lateinit var binding: FragmentDialogDeleteTicketBinding

    companion object {
        fun newInstance(posToDelete: Int?): DeleteTicketDialogFragment {
            val frag = DeleteTicketDialogFragment()
            val args = Bundle()
            args.putInt(ListBettingTicketMemorialFragment.POSITION, posToDelete ?: -1)
            frag.arguments = args
            frag.isCancelable = false
            return frag
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogDeleteTicketBinding.inflate(layoutInflater)
        val posToDelete = arguments?.getInt(ListBettingTicketMemorialFragment.POSITION) ?: -1
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        binding.btDeleteLater.setOnClickListener { dismiss() }

        binding.btDeleteTicket.setOnClickListener {
            setFragmentResult(
                ListBettingTicketMemorialFragment.REQUEST_KEY,
                bundleOf(
                    ListBettingTicketMemorialFragment.POSITION to posToDelete,
                    ListBettingTicketMemorialFragment.SHOULD_DELETE to true
                )
            )
            dismiss()
        }
        return dialog
    }
}