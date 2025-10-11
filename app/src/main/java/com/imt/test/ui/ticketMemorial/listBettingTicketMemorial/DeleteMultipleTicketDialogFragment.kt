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

class DeleteMultipleTicketDialogFragment : DialogFragment() {
    private lateinit var binding: FragmentDialogDeleteTicketBinding

    companion object {
        fun newInstance(amount: Int): DeleteMultipleTicketDialogFragment {
            val frag = DeleteMultipleTicketDialogFragment()
            val args = Bundle()
            args.putInt(ListBettingTicketMemorialFragment.AMOUNT, amount)
            frag.arguments = args
            frag.isCancelable = false
            return frag
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogDeleteTicketBinding.inflate(layoutInflater)
        val amountToDelete = arguments?.getInt(ListBettingTicketMemorialFragment.AMOUNT) ?: 0
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        binding.btDeleteLater.setOnClickListener { dismiss() }

        binding.btDeleteTicket.setOnClickListener {
            setFragmentResult(
                ListBettingTicketMemorialFragment.REQUEST_KEY, bundleOf(
                    ListBettingTicketMemorialFragment.MULTIPLE_DELETE to true
                )
            )
            dismiss()
        }

//        val amountFullwidth =
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//                Transliterator.getInstance("Halfwidth-Fullwidth").transliterate(amountToDelete.toString())
//            } else amountToDelete.toString()
        "Selected ${amountToDelete} items\nOnce deleted, everything cannot be restored.\nAre you sure you want to delete?".apply {
            binding.tvTrash.text = this
        }
        return dialog
    }
}