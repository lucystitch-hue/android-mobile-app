package com.imt.test.ui.profile.biometric_setting

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.imt.test.common.Constants
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.Utils
import com.imt.test.databinding.FragmentDialogBiometricBinding
import com.imt.test.databinding.FragmentDialogDeactivateBiometricBinding
import com.imt.test.ui.authentication.AuthActivity

class BiometricSettingDialogFragment : DialogFragment() {
    private lateinit var binding: FragmentDialogBiometricBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogBiometricBinding.inflate(layoutInflater)
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        binding.btCloseBiometric.setOnClickListener {
            dialog.dismiss()
        }
        isCancelable = false
        return dialog
    }
}

class BiometricDeactivateDialogFragment(private val callback: () -> Unit) : DialogFragment() {
    private lateinit var binding: FragmentDialogDeactivateBiometricBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = FragmentDialogDeactivateBiometricBinding.inflate(layoutInflater)
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setView(binding.root)
        val dialog = builder.create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        binding.btCloseBiometric.setOnClickListener {
            callback.invoke()
            dialog.dismiss()
        }

        binding.btDeactivateBiometric.setOnClickListener {
            SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.BIOMETRIC_ACTIVATED, false)
            SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.IS_LOGGED_IN, false)
            SharedPrefUtils.saveData(
                requireContext(),
                SharedPrefUtils.ENHANCED_SECURITY + Utils.getUserId(requireContext()),
                false
            )
            val intent = Intent(requireContext(), AuthActivity::class.java)
            intent.putExtra(Constants.BACK_FROM_MAIN, true)
            startActivity(intent)
            requireActivity().finishAffinity()

        }

        binding.btDeactivateBiometric
        isCancelable = false
        return dialog
    }
}