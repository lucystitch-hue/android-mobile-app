package com.imt.test.common.ui

import android.content.Context
import android.util.Log
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.imt.test.R
import com.imt.test.common.util.SharedPrefUtils
import com.imt.test.common.util.Utils

object BiometricPromptUtils {
    private const val TAG = "BiometricPromptUtils"
    fun createBiometricPrompt(
        activity: FragmentActivity,
//        processSuccess: (BiometricPrompt.AuthenticationResult) -> Unit,
        processSuccess: (() -> Unit)?,
        cancel: (() -> Unit)?
    ): BiometricPrompt {
        val executor = ContextCompat.getMainExecutor(activity)

        val callback = object : BiometricPrompt.AuthenticationCallback() {

            override fun onAuthenticationError(errCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errCode, errString)
                Log.d(TAG, "errCode is $errCode and errString is: $errString")
                cancel?.invoke()
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                Log.d(TAG, "User biometric rejected.")
            }

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                Log.d(TAG, "Authentication was successful")
//                processSuccess(result)
                processSuccess?.invoke()
            }
        }
        return BiometricPrompt(activity, executor, callback)
    }

    fun createPromptInfo(activity: FragmentActivity): BiometricPrompt.PromptInfo =
        BiometricPrompt.PromptInfo.Builder().apply {
            setAllowedAuthenticators(BIOMETRIC_WEAK)
            setTitle(activity.getString(R.string.app_name))
            setDescription(activity.getString(R.string.prompt_info_description))
            setConfirmationRequired(false)
            setNegativeButtonText(activity.getString(R.string.do_not_use))
        }.build()

    fun checkBiometricAuthentication(
        activity: FragmentActivity,
        processSuccess: (() -> Unit) = {},
        cancel: (() -> Unit) = {}
    ) {
        if (isBiometricAuthenticationEnabled(activity.applicationContext)
            && isEnhancedSecurityEnabled(activity.applicationContext)) {
            createBiometricPrompt(activity, processSuccess, cancel)
                .authenticate(createPromptInfo(activity))
        } else {
            processSuccess()
        }
    }

    fun isEnhancedSecurityEnabled(context: Context): Boolean {
        val userId = Utils.getUserId(context)
        return SharedPrefUtils.getBooleanData(
            context,
            SharedPrefUtils.ENHANCED_SECURITY + userId
        )
    }

    fun isBiometricAuthenticationEnabled(context: Context): Boolean {
        return SharedPrefUtils.getBooleanData(context, SharedPrefUtils.BIOMETRIC_ACTIVATED) &&
                BiometricManager.from(context)
                    .canAuthenticate(BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
    }


}