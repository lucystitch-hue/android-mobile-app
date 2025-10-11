package com.imt.test.ui.version_upgrade

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.imt.test.databinding.FragmentDialogVersionUpgradeBinding

class VersionUpgradeDialogFragment : DialogFragment() {
    private lateinit var binding: FragmentDialogVersionUpgradeBinding

    companion object {
        const val FORCE_UPGRADE = "forcedUpgrade"
        private var callback: (() -> Unit)? = null
        fun newInstance(forcedUpgrade: Boolean, callback: (() -> Unit)): VersionUpgradeDialogFragment {
            val frag = VersionUpgradeDialogFragment()
            val args = Bundle()
            args.putBoolean(FORCE_UPGRADE, forcedUpgrade)
            frag.arguments = args
            frag.isCancelable = false
            this.callback = callback
            return frag
        }
    }


    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val forcedUpgrade = arguments?.getBoolean(FORCE_UPGRADE) ?: false
        binding = FragmentDialogVersionUpgradeBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(requireContext()).apply {
            setView(binding.root)
        }.create().apply {
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        setUpButtons(forcedUpgrade)
        return dialog
    }

    private fun setUpButtons(forcedUpgrade: Boolean) {
        binding.btNavToStore.setOnClickListener {
            requireContext().startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=jp.go.test.TEST_officialApp_android&hl=ja")
                )
            )
        }
        if (forcedUpgrade) {
            binding.btLater.visibility = View.GONE
        } else {
            binding.btLater.apply {
                visibility = View.VISIBLE
                setOnClickListener {
                    dismiss()
                    callback?.invoke()
                }
            }
        }
    }
}