package com.imt.test.common.util

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

object EncryptedSharedPrefUtil {
    private const val FILE_NAME = "encrypted_shared_pref"
    private const val INFO = "info"
    private val masterKey = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

    private fun getEncryptedSharePref(context: Context) = EncryptedSharedPreferences.create(
        FILE_NAME,
        masterKey,
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveInfo(context: Context, info: String) {
        getEncryptedSharePref(context).edit().putString(INFO, info).apply()
    }

    fun getInfo(context: Context): String? {
        return getEncryptedSharePref(context).getString(INFO, "")
    }

    fun clearInfo(context: Context) {
        getEncryptedSharePref(context).edit().clear().apply()
    }

}