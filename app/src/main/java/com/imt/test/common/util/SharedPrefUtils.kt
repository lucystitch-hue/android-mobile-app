package com.imt.test.common.util

import android.content.Context

object SharedPrefUtils {
    private const val PREF_APP = "pref_app"
    const val USER_INFO = "user_info"
    const val FCM_TOKEN = "fcm_token"
    const val FCM_OLD_TOKEN_USER = "fcm_old_token_user"
    const val LOGGED_EMAIL = "logged_email"
    const val EXPIRE_AT = "expire_at"
    const val IS_LOGGED_IN = "is_logged_in"
    const val USER_INFO_LOGGED_IN = "user_info_logged_in"
    const val NUM_NOTI = "NUM_NOTI"
    const val SKIP_TERMS_OF_USE = "skip_terms_of_use"
    const val SKIP_USER_GUIDE = "skip_user_guide"
    const val SKIP_LINK_NUMBER_DIALOG = "skip_link_dialog"
    const val SKIP_SCAN_QR_GUIDE_DIALOG = "skip_scan_qr_guide_dialog"
    const val IS_OVER_SIZE = "is_over_size"
    const val BIOMETRIC_ACTIVATED = "biometric_activated"
    const val SHOW_BIOMETRIC_FRAGMENT = "show_biometric_fragment"
    const val USER_ID_CHANGING_EMAIL = "user_id_changing_email"
    const val EMAIL_CHANGING_EMAIL = "email_changing_email"
    const val UMACA_INFO = "umaca_info"
    const val LATEST_LOGIN = "latest_login"
    const val PRIORITY_SETTINGS = "priority_settings"
    const val ENHANCED_SECURITY = "enhanced_security"

    /**
     * Gets boolean data.
     *
     * @param context the context
     * @param key     the key
     * @return the boolean data
     */
    fun getBooleanData(context: Context, key: String?): Boolean {
        return context.getSharedPreferences(PREF_APP, Context.MODE_PRIVATE).getBoolean(key, false)
    }

    fun getBooleanDataTrueDefault(context: Context, key: String?): Boolean {
        return context.getSharedPreferences(PREF_APP, Context.MODE_PRIVATE).getBoolean(key, true)
    }

    /**
     * Gets int data.
     *
     * @param context the context
     * @param key     the key
     * @return the int data
     */
    fun getIntData(context: Context, key: String?): Int {
        return context.getSharedPreferences(PREF_APP, Context.MODE_PRIVATE).getInt(key, 0)
    }

    /**
     * Gets string data.
     *
     * @param context the context
     * @param key     the key
     * @return the string data
     */
    // Get Data
    fun getStringData(context: Context, key: String?): String? {
        return context.getSharedPreferences(PREF_APP, Context.MODE_PRIVATE).getString(key, null)
    }

    /**
     * Save data.
     *
     * @param context the context
     * @param key     the key
     * @param val     the val
     */
    // Save Data
    fun saveData(context: Context, key: String?, `val`: String?) {
        context.getSharedPreferences(PREF_APP, Context.MODE_PRIVATE).edit().putString(key, `val`).apply()
    }

    /**
     * Save data.
     *
     * @param context the context
     * @param key     the key
     * @param val     the val
     */
    fun saveData(context: Context, key: String?, `val`: Int) {
        context.getSharedPreferences(PREF_APP, Context.MODE_PRIVATE).edit().putInt(key, `val`).apply()
    }

    /**
     * Save data.
     *
     * @param context the context
     * @param key     the key
     * @param val     the val
     */
    fun saveData(context: Context, key: String?, `val`: Boolean) {
        context.getSharedPreferences(PREF_APP, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(key, `val`)
            .apply()
    }

    /**
     * Clear all data
     */
    fun clearAllData(context: Context) {
        context.getSharedPreferences(PREF_APP, Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun clearData(context: Context, key: String?) {
        context.getSharedPreferences(PREF_APP, Context.MODE_PRIVATE).edit().remove(key).apply()
    }
}