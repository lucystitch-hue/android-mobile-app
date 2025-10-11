package com.imt.test.ui.userGuide

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.imt.test.MainNavDirections
import com.imt.test.common.Constants
import com.imt.test.common.util.Utils
import com.imt.test.common.util.navigateSafely
import com.imt.test.databinding.FragmentDialogLinkNumberBinding
import com.imt.test.ui.MainActivity
import com.imt.test.ui.models.RegistLinkNumberParam
import com.imt.test.ui.profile.register_member.isRegister

class LinkNumberDialog : DialogFragment() {
    private lateinit var binding: FragmentDialogLinkNumberBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogLinkNumberBinding.inflate(layoutInflater)

        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//        dialog.window?.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)

        binding.btnNotNow.setOnClickListener {
            onClickDismiss()
        }
        binding.btnRegisterVotingOnline.setOnClickListener {
            onClickRegisterVotingOnline()
        }


        binding.btnInputNum.setOnClickListener {
            onClickInputNum()
        }

        return dialog
    }

    private fun onClickDismiss() {
        dialog?.dismiss()
    }

    private fun onClickRegisterVotingOnline() {
        dialog?.dismiss()
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Constants.SOKUPAT)))
    }

    private fun onClickInputNum() {
        dialog?.dismiss()
        val currentIpatUser = Utils.getIpatList(requireContext())
        if (currentIpatUser == null) {
            val params = RegistLinkNumberParam(
                type = isRegister,
                flag = "1",
                indexUser = 1
            )
            Utils.showSystemUI(requireActivity() as MainActivity)
            findNavController().navigateSafely(MainNavDirections.actionGlobalRegisterMemberFragment(params))
        } else {
            Utils.showSystemUI(requireActivity() as MainActivity)
            findNavController().navigateSafely(MainNavDirections.actionGlobalNumberLinkFragment())
        }
    }
}