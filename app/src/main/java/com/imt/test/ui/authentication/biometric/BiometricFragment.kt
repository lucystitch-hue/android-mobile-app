package com.imt.test.ui.authentication.biometric

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.biometric.BiometricManager
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.imt.test.R
import com.imt.test.common.ui.BiometricPromptUtils
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.databinding.FragmentBiometricBinding
import com.imt.test.ui.MainActivity

class BiometricFragment : Fragment() {
    private lateinit var mViewBinding: FragmentBiometricBinding

    //    private var cryptographyManager = CryptographyManager()
    private val args: BiometricFragmentArgs by navArgs()
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mViewBinding = FragmentBiometricBinding.inflate(layoutInflater)
        return mViewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        if (requireActivity().packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)) {
//            mViewBinding.ivBiometric.setImageResource(R.drawable.ic_touch_id)
//            mViewBinding.tvTitleBiometric.text = getString(R.string.title_biometric)
//            mViewBinding.tvContentBiometric.text = getString(R.string.content_biometric)
//        } else if (requireActivity().packageManager.hasSystemFeature(PackageManager.FEATURE_FACE)) {
//            mViewBinding.ivBiometric.setImageResource(R.drawable.ic_face_id)
//            mViewBinding.tvTitleBiometric.text = getString(R.string.title_biometric_face)
//            mViewBinding.tvContentBiometric.text = getString(R.string.content_biometric_face)
//        }
        mViewBinding.tvRefuseBiometric.setOnClickListener {
            SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.SHOW_BIOMETRIC_FRAGMENT, false)
            startActivity(Intent(activity, MainActivity::class.java).apply {
                this.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            })
            requireActivity().finish()
            requireActivity().overridePendingTransition(0, 0)
        }
        mViewBinding.btAcceptBiometric.setOnClickListener {
            showBiometricPromptForEncryption()
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {}
        })
    }

    private fun showBiometricPromptForEncryption() {
//        val canAuthenticate =
//            BiometricManager.from(requireContext()).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
//        if (canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS) {
//            cryptographyManager = CryptographyManager()
//            val cipher = cryptographyManager.getInitializedCipherForEncryption(Constants.SECRET_KEY_NAME)
//            val biometricPrompt =
//                BiometricPromptUtils.createBiometricPrompt(requireActivity(), ::encryptAndStore, ::cancelOrFail)
//            val promptInfo = BiometricPromptUtils.createPromptInfo(requireActivity())
//            biometricPrompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
//        } else Toast.makeText(
//            requireContext(), getString(R.string.biometric_unavailable), Toast.LENGTH_SHORT
//        ).show()
        val canAuthenticate =
            BiometricManager.from(requireContext()).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
        if (canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS) {
            val biometricPrompt =
                BiometricPromptUtils.createBiometricPrompt(requireActivity(), ::encryptAndStore, ::cancelOrFail)
            val promptInfo = BiometricPromptUtils.createPromptInfo(requireActivity())
            biometricPrompt.authenticate(promptInfo)
        } else Toast.makeText(
            requireContext(), getString(R.string.biometric_unavailable), Toast.LENGTH_SHORT
        ).show()
    }

//    private fun encryptAndStore(authResult: BiometricPrompt.AuthenticationResult) {
//        authResult.cryptoObject?.cipher?.apply {
//            val authMap = mapOf(
//                "email" to args.loginInfo.email, "password" to args.loginInfo.password
//            )
//            val loginInfo = LoginInfo(email = args.loginInfo.email, password = args.loginInfo.password)
//            val encryptedData = cryptographyManager.encryptData(Gson().toJson(loginInfo), this)
//            cryptographyManager.persistCiphertextWrapperToSharedPrefs(
//                encryptedData,
//                requireContext(),
//                Constants.SHARED_PREFS_FILENAME,
//                Context.MODE_PRIVATE,
//                Constants.CIPHERTEXT_WRAPPER
//            )
//            SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.SHOW_BIOMETRIC_FRAGMENT, false)
//            SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.BIOMETRIC_ACTIVATED, true)
//            startActivity(Intent(activity, MainActivity::class.java))
//            requireActivity().finish()
//            requireActivity().overridePendingTransition(0, 0)
//        }
//    }

    private fun cancelOrFail() {
        SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.SHOW_BIOMETRIC_FRAGMENT, false)
        SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.BIOMETRIC_ACTIVATED, false)
    }

    private fun encryptAndStore() {
//        val loginInfo = LoginInfo(email = args.loginInfo.email, password = args.loginInfo.password)
//        EncryptedSharedPrefUtil.saveInfo(requireContext(), Gson().toJson(loginInfo))
        SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.SHOW_BIOMETRIC_FRAGMENT, false)
        SharedPrefUtils.saveData(requireContext(), SharedPrefUtils.BIOMETRIC_ACTIVATED, true)
        startActivity(Intent(activity, MainActivity::class.java).apply {
            this.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        })
        requireActivity().finish()
        requireActivity().overridePendingTransition(0, 0)
    }
}