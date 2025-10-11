/*
* Date: March 7, 2024
* Description: Remove Encryption
* */
package com.imt.test.common.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import com.appsflyer.AppsFlyerLib
import com.appsflyer.attribution.AppsFlyerRequestListener
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.imt.test.BuildConfig
import com.imt.test.common.Constants
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.IpatListDomainModel
import com.imt.test.domain.models.UserInfoDomainModel
import com.imt.test.ui.MainActivity
import com.imt.test.ui.models.FcmResponseModel
import com.imt.test.ui.models.IpatListUiModel
import com.imt.test.ui.models.LoginInfo
import com.imt.test.ui.models.UmacaUiModel
import com.imt.test.ui.models.UserInfoDataUiModel
import com.imt.test.ui.models.UserInfoModel
import okhttp3.OkHttpClient
import java.lang.reflect.Type
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.regex.Pattern
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager


object Utils {
    fun isNetworkConnected(context: Context?): Boolean {
        if (context == null) return false
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
            if (capabilities != null) {
                if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                    return true
                } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                    return true
                } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
                    return true
                }
            }
        } else {
            @Suppress("DEPRECATION")
            try {
                val activeNetworkInfo = connectivityManager.activeNetworkInfo
                if (activeNetworkInfo != null && activeNetworkInfo.isConnected) {
                    Log.i("update_status", "Network is available : true")
                    return true
                }
            } catch (e: Exception) {
                Log.i("update_status", "" + e.message)
            }
        }
        Log.i("update_status", "Network is available : FALSE ")
        return false
    }

    fun convertIsoToLocalDate(isoDate: String): String {
        return try {
            val unFormattedDate =
                LocalDate.parse(isoDate, DateTimeFormatter.ISO_DATE_TIME)
            return unFormattedDate.format(DateTimeFormatter.ofPattern("yyyy/M/d"))
        } catch (ex: Exception) {
            ""
        }
    }

    fun convertIsoToFormattedDate(date: String): String {
        return try {
            val unFormattedDate =
                LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyyMMdd"))
            return unFormattedDate.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
        } catch (ex: Exception) {
            ""
        }
    }

    fun convertIsoToFormattedRegDate(date: LocalDateTime): String {
        return try {
            return date.format(DateTimeFormatter.ofPattern("yyyy/M/d H:mm"))
        } catch (ex: Exception) {
            ""
        }
    }

    fun convertToJapDate(date: String): String {
        return try {
            val unFormattedDate =
                LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyyMMdd"))
            val formattedDate = unFormattedDate.format(DateTimeFormatter.ofPattern("M/d"))
            val dayOfWeek = unFormattedDate.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.ENGLISH)
            "$formattedDate($dayOfWeek)"
        } catch (ex: Exception) {
            ""
        }
    }

    fun convertToJpnDate(date: String?): String {
        return try {
            val unFormattedDate =
                LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyyMMdd"))
            unFormattedDate.format(DateTimeFormatter.ofPattern("yyyy/M/d"))
        } catch (ex: Exception) {
            ""
        }
    }

    fun convertToNotificationDate(date: String): String {
        return try {
            val unFormattedDate =
                LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyyMMddHHmm"))
            unFormattedDate.format(DateTimeFormatter.ofPattern("yy/M/d"))
        } catch (ex: Exception) {
            ""
        }
    }

    fun converToNotificationDateTime(date: String): LocalDateTime? {
        return try {
            return LocalDateTime.parse(date, DateTimeFormatter.ofPattern("yyyyMMddHHmm"))
        } catch (ex: Exception) {
            null
        }
    }

    fun getUserInfo(context: Context): UserInfoModel? {
        val arrayItems: List<UserInfoModel>
        val serializedObject: String? = SharedPrefUtils.getStringData(context, SharedPrefUtils.USER_INFO)
        if (serializedObject != null) {
            val gson = Gson()
            val type: Type = TypeToken.getParameterized(List::class.java, UserInfoModel::class.java).type
            arrayItems = gson.fromJson(serializedObject, type)
            return arrayItems[0]
        }
        return null
    }

    fun saveUserInfo(context: Context, user: UserInfoDomainModel) {
        val gson = Gson()
        val json = gson.toJson(
            listOf(
                UserInfoModel(
                    siteUserId = user.siteUserId,
                    parsNo = user.parsNo,
                    pinCode = user.pinCode,
                    cjnCode = user.cjnCode
                )
            )
        )
        SharedPrefUtils.saveData(context, SharedPrefUtils.USER_INFO, json)
    }

    fun convertToTopTenDate(date: String?): String {
        return try {
            val unFormattedDate =
                LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyyMMddHHmm"))
            unFormattedDate.format(DateTimeFormatter.ofPattern("MM/dd"))
        } catch (ex: Exception) {
            ""
        }
    }

    fun saveUserInfoLoggedIn(context: Context, user: UserInfoDataUiModel) {
//        val gson = Gson()
//        val json = gson.toJson(
//            listOf(
//                UserInfoDataUiModel(
//                    userId = user.userId,
//                    birthday = user.birthday,
//                    sex = user.sex,
//                    job = user.job,
//                    postCode = user.postCode,
//                    racingStartYear = user.racingStartYear,
//                    serviceType = user.serviceType,
//                    regisReason = user.regisReason,
//                    dayOff = user.dayOff,
//                    iPatId1 = user.iPatId1,
//                    iPatPars1 = user.iPatPars1,
//                    iPatPass1 = user.iPatPass1,
//                    ysnFlg1 = user.ysnFlg1,
//                    iPatId2 = user.iPatId2,
//                    iPatPars2 = user.iPatPars2,
//                    iPatPass2 = user.iPatPass2,
//                    ysnFlg2 = user.ysnFlg2
//                )
//            )
//        )
//        SharedPrefUtils.saveData(context, SharedPrefUtils.USER_INFO_LOGGED_IN, json)
        SharedPrefUtils.saveData(context, SharedPrefUtils.USER_INFO_LOGGED_IN, Gson().toJson(user))

    }

    fun getUserInfoLoggedIn(context: Context): UserInfoDataUiModel? {
//        val arrayItems: List<UserInfoDataDomainModel>
//        val serializedObject: String? = SharedPrefUtils.getStringData(context, SharedPrefUtils.USER_INFO_LOGGED_IN)
//        if (serializedObject != null) {
//            val gson = Gson()
//            val type: Type = TypeToken.getParameterized(List::class.java, UserInfoDataDomainModel::class.java).type
//            arrayItems = gson.fromJson(serializedObject, type)
//            return arrayItems[0]
//        }
//        return null
        return try {
            Gson().fromJson(
                SharedPrefUtils.getStringData(context, SharedPrefUtils.USER_INFO_LOGGED_IN),
                UserInfoDataUiModel::class.java
            )
        } catch (ex: Exception) {
            null
        }
    }

    fun updateIpatList(context: Context, ipatList: IpatListDomainModel) {
        val userInfo = getUserInfoLoggedIn(context)
        val newUserInfo = userInfo?.copy(
            iPatId1 = ipatList.iPatId1,
            iPatPars1 = ipatList.iPatPars1,
            iPatPass1 = ipatList.iPatPass1,
            ysnFlg1 = ipatList.ysnFlg1,
            iPatId2 = ipatList.iPatId2,
            iPatPars2 = ipatList.iPatPars2,
            iPatPass2 = ipatList.iPatPass2,
            ysnFlg2 = ipatList.ysnFlg2,
        )
        newUserInfo?.let { saveUserInfoLoggedIn(context, it) }
    }

    fun getIpatList(context: Context): IpatListUiModel? {
        val userInfo = getUserInfoLoggedIn(context)
        if (userInfo != null) {
            return if (userInfo.iPatId1.isNullOrEmpty() && userInfo.iPatId2.isNullOrEmpty()) {
                null
            } else {
                IpatListUiModel(
                    iPatId1 = userInfo.iPatId1,
                    iPatPars1 = userInfo.iPatPars1,
                    iPatPass1 = userInfo.iPatPass1,
                    ysnFlg1 = userInfo.ysnFlg1,
                    iPatId2 = userInfo.iPatId2,
                    iPatPars2 = userInfo.iPatPars2,
                    iPatPass2 = userInfo.iPatPass2,
                    ysnFlg2 = userInfo.ysnFlg2,
                )
            }
        }
        return null
    }

    fun getCurrentIpatSkipLoggin(context: Context): UserInfoModel? {
        val userInfoSkipLogin = getIpatList(context)
        return userInfoSkipLogin?.let {
            if (userInfoSkipLogin.ysnFlg1 == "1") {
                UserInfoModel(
                    siteUserId = it.iPatId1.toString(),
                    parsNo = it.iPatPars1.toString(),
                    pinCode = it.iPatPass1.toString(),
                    cjnCode = null
                )
            } else if (userInfoSkipLogin.ysnFlg2 == "1") {
                UserInfoModel(
                    siteUserId = it.iPatId2.toString(),
                    parsNo = it.iPatPars2.toString(),
                    pinCode = it.iPatPass2.toString(),
                    cjnCode = null
                )
            } else {
                UserInfoModel(
                    siteUserId = "",
                    parsNo = "",
                    pinCode = "",
                    cjnCode = null
                )
            }
        }
    }

    fun OkHttpClient.Builder.ignoreAllSSLErrors(): OkHttpClient.Builder {
        val naiveTrustManager =
            @SuppressLint("CustomX509TrustManager")
            object : X509TrustManager {
                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
                override fun checkClientTrusted(certs: Array<X509Certificate>, authType: String) =
                    Unit

                override fun checkServerTrusted(certs: Array<X509Certificate>, authType: String) =
                    Unit
            }

        val insecureSocketFactory = SSLContext.getInstance("TLSv1.2").apply {
            val trustAllCerts = arrayOf<TrustManager>(naiveTrustManager)
            init(null, trustAllCerts, SecureRandom())
        }.socketFactory

        sslSocketFactory(insecureSocketFactory, naiveTrustManager)
        hostnameVerifier { _, _ -> true }
        return this
    }

    fun getAndSendFCMToken(
        mContext: Context,
        userId: String,
        viewLifecycleOwner: LifecycleOwner,
        pushToken: (String, String, String) -> LiveData<Resource<FcmResponseModel>>,
        dropToken: (oldToken: String) -> LiveData<Resource<FcmResponseModel>>
    ) {
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener(OnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w("FCM", "Fetching FCM registration token failed", task.exception)
                    return@OnCompleteListener
                }
                val token = task.result
                val tokenUser = token + userId
                val oldToken = SharedPrefUtils.getStringData(mContext, SharedPrefUtils.FCM_TOKEN)
                val oldUser = SharedPrefUtils.getStringData(mContext, SharedPrefUtils.FCM_OLD_TOKEN_USER)
                val oldTokenUser = oldToken + oldUser
                val tknNum = "2"
                if (oldToken.isNullOrEmpty()) {
                    SharedPrefUtils.saveData(mContext, SharedPrefUtils.FCM_TOKEN, token)
                    SharedPrefUtils.saveData(mContext, SharedPrefUtils.FCM_OLD_TOKEN_USER, userId)
                    pushToken(userId, tknNum, token).observe(viewLifecycleOwner) {
                        try {
                            it.data?.let { it1 ->
                                Log.d("FCM", "Send token success: " + it1.success)
                            }
                        } catch (_: Exception) {
                        }
                    }
                } else if (tokenUser != oldTokenUser) {
                    SharedPrefUtils.saveData(mContext, SharedPrefUtils.FCM_TOKEN, token)
                    SharedPrefUtils.saveData(mContext, SharedPrefUtils.FCM_OLD_TOKEN_USER, userId)
                    dropToken(oldToken).observe(viewLifecycleOwner) {
                        try {
                            it.data?.let { it1 ->
                                Log.d("FCM", "Drop token success: " + it1.success)
                            }
                        } catch (_: Exception) {
                        }
                    }
                    pushToken(userId, tknNum, token)
                        .observe(viewLifecycleOwner) {
                            try {
                                it.data?.let { it1 ->
                                    Log.d("FCM", "Send token success: " + it1.success)
                                }
                            } catch (_: Exception) {
                            }
                        }
                }
            }
            )
    }

    fun isValidEmail(str: String): Boolean {
//        val emailPattern = Pattern.compile(
//            "[a-zA-Z0-9+._%\\-]{1,256}" +
//                    "@" +
//                    "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
//                    "(" +
//                    "\\." +
//                    "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
//                    ")+"
//        )
        val emailPattern =
            Pattern.compile("^\\s*[A-Z0-9a-z-!#\$%&'*+/=?^_`{|}~]{0,}(([A-Z0-9a-z-!#\$%&'*+/=?^_`{|}~]+\\.){0,})+([A-Z0-9a-z-!#\$%&'*+/=?^_`{|}~]{1,})+@([A-Za-z0-9-]+\\.)+[A-Za-z]{2,}\\s*\$")
        return emailPattern.matcher(str).matches()
    }

    // At least 1 lowercase, 1 uppercase, 1 digit & only alpha-numeric/ASCII
    fun isValidPassword(password: String): Boolean {
//        val passwordPolicy = Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{8,16}$")
//        return passwordPolicy.matcher(password).matches() && password.matches("\\A\\p{ASCII}*\\z".toRegex())
        val passwordPolicy = Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?!.*\\W).{8,16}\$")
        return passwordPolicy.matcher(password).matches() && password.matches("\\A\\p{ASCII}*\\z".toRegex())
    }

    fun isValidPasswordOld(password: String): Boolean {
        val passwordPolicy = Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])\\S[a-zA-Z0-9_.]{7,15}\$")
        return passwordPolicy.matcher(password).matches() && password.matches("\\A\\p{ASCII}*\\z".toRegex())
    }

    fun isAppInstalled(context: Context, packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun <T> reverseList(list: List<T>): List<T> {
        return list.indices.map { i: Int -> list[list.size - 1 - i] }
    }

    fun isUserUnderage(context: Context): Boolean {
        val birthdayLocalDate = try {
            LocalDate.parse(
                Gson().fromJson(
                    SharedPrefUtils.getStringData(context, SharedPrefUtils.USER_INFO_LOGGED_IN),
                    UserInfoDataUiModel::class.java
                ).birthday, DateTimeFormatter.ofPattern("yyyyMMdd")
            )
        } catch (ex: Exception) {
            null
        }
        return if (birthdayLocalDate == null) true
        else {
            val currentDate = LocalDate.now()
            val age = ChronoUnit.YEARS.between(birthdayLocalDate, currentDate)
            // < 20
            age < Constants.VOTING_AGE
            // >= 20
        }
    }

    // 0 : email, 1 : password
    fun changeSavedInfo(context: Context, isEmail: Boolean, newInfo: String) {
        val data = try {
            Gson().fromJson(EncryptedSharedPrefUtil.getInfo(context), LoginInfo::class.java)
        } catch (ex: Exception) {
            null
        }
        data?.let {
            val newLoginInfo = if (isEmail) {
                it.copy(email = newInfo)
            } else {
                it.copy(password = newInfo)
            }
            EncryptedSharedPrefUtil.saveInfo(context, Gson().toJson(newLoginInfo))
        }
//        val cryptographyManager = CryptographyManager()
//        val ciphertextWrapper = cryptographyManager.getCiphertextWrapperFromSharedPrefs(
//            context,
//            Constants.SHARED_PREFS_FILENAME, Context.MODE_PRIVATE,
//            Constants.CIPHERTEXT_WRAPPER
//        )
//        ciphertextWrapper?.let { textWrapper ->
//            val data = cryptographyManager.getInitializedCipherForDecryption(
//                Constants.SECRET_KEY_NAME, textWrapper.initializationVector
//            ).let { cipher ->
//                try {
//                    cryptographyManager.decryptData(textWrapper.ciphertext, cipher)
//                } catch (ex: Exception) {
//                    Toast.makeText(
//                        context,
//                        "Biometrics added/removed. Please re-login using email and password again.",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                    return@let null
//                }
//            }
//            data?.let {
//                val authInfo = try {
//                    Gson().fromJson(data, LoginInfo::class.java)
//                } catch (ex: Exception) {
//                    null
//                }
//                authInfo?.let {
//                    val newLoginInfo = when (isEmail) {
//                        true -> authInfo.copy(email = newInfo)
//                        else -> authInfo.copy(password = newInfo)
//                    }
//                    val cipherEnc =
//                        cryptographyManager.getInitializedCipherForEncryption(Constants.SECRET_KEY_NAME)
//                    val encryptedData =
//                        cryptographyManager.encryptData(Gson().toJson(newLoginInfo), cipherEnc)
//                    cryptographyManager.persistCiphertextWrapperToSharedPrefs(
//                        encryptedData, context,
//                        Constants.SHARED_PREFS_FILENAME, Context.MODE_PRIVATE,
//                        Constants.CIPHERTEXT_WRAPPER
//                    )
//                }
//            }
//        }
    }

    fun logEventAF(context: Context, action: String) {
        val eventValue = mapOf("value" to 1)
        AppsFlyerLib.getInstance().logEvent(context, action, eventValue,
            object : AppsFlyerRequestListener {
                override fun onSuccess() {
                    Log.d(Constants.AF_TAG, "$action: Event sent successfully")
                }

                override fun onError(errorCode: Int, errorDesc: String) {
                    Log.d(
                        Constants.AF_TAG, "$action: Event failed to be sent:\n" +
                                "Error code: " + errorCode + "\n"
                                + "Error description: " + errorDesc
                    )
                }
            })
    }

    fun showSystemUI(activity: MainActivity) {
        activity.apply {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            WindowCompat.setDecorFitsSystemWindows(window, true)
            WindowInsetsControllerCompat(window, window.decorView).show(
                WindowInsetsCompat.Type.systemBars()
            )
            mViewBinding.bottomNavigationView.isVisible = true
            mViewBinding.toolbar.isVisible = true
        }
    }

    fun getUmacaList(context: Context): List<UmacaUiModel> {
        val userId = getUserId(context)
        val jsonPreferences = SharedPrefUtils.getStringData(context, userId + SharedPrefUtils.UMACA_INFO)
        jsonPreferences?.let {
            try {
                val type: Type = TypeToken.getParameterized(List::class.java, UmacaUiModel::class.java).type
                return Gson().fromJson(jsonPreferences, type)
            } catch (ex: Exception) {
                return emptyList()
            }
        } ?: run {
            return emptyList()
        }
    }

    fun getUserId(context: Context): String {
        return try {
            Gson().fromJson(
                SharedPrefUtils.getStringData(context, SharedPrefUtils.USER_INFO_LOGGED_IN),
                UserInfoDataUiModel::class.java
            ).userId
        } catch (_: Exception) {
            ""
        } ?: ""
    }

//
//    fun getDecryptedUserId(context: Context): String {
//        return try {
//            AESManager.decrypt(
//                Gson().fromJson(
//                    SharedPrefUtils.getStringData(context, SharedPrefUtils.USER_INFO_LOGGED_IN),
//                    UserInfoDataUiModel::class.java
//                ).userId,
//                isUserId = true
//            )
//        } catch (_: Exception) {
//            ""
//        }
//    }
//
//    fun retrieveUserId(context: Context): String {
//        val tempId = getUserId(context)
//        val userId = when (AESManager.decrypt(tempId, isUserId = true).isEmpty()) {
//            true -> tempId
//            false -> AESManager.decrypt(tempId, isUserId = true)
//        }
//        return userId
//    }

    fun getUserEmail(context: Context): String {
        return try {
            Gson().fromJson(
                SharedPrefUtils.getStringData(context, SharedPrefUtils.USER_INFO_LOGGED_IN),
                UserInfoDataUiModel::class.java
            ).email
        } catch (_: Exception) {
            ""
        } ?: ""
    }

    fun containsSpace(text: String): Boolean {
        return text.contains(' ') || text.contains('　')
    }

    fun containsAscii(text: String): Boolean {
        return text.matches("\\A\\p{ASCII}*\\z".toRegex())
    }

    private fun isHalfWidthKatakana(char: Char): Boolean {
        return char in '\uFF61'..'\uFF9F'
    }

    fun containsHalfWidthKatakana(text: String): Boolean {
        return text.any { isHalfWidthKatakana(it) }
    }

    fun goToInquiryExternal(context: Context, idx: Int = 0, email: String = "") {
        context.startActivity(
            Intent(
                Intent.ACTION_VIEW, Uri.parse(
                    "${BuildConfig.FAQ_EMAIL}?email=$email&category=$idx&ver=${BuildConfig.VERSION_NAME}"
                )
            )
        )
    }

    fun subScribeToTopic(topicName: String, tag: String) {
        FirebaseMessaging.getInstance().subscribeToTopic(topicName).addOnCompleteListener {
            if (!it.isSuccessful) Log.d(tag, "$topicName: Subscribe failed")
            else Log.d(tag, "$topicName: Subscribe Success")
        }
    }

    fun unSubscribeFromTopic(topicName: String, tag: String) {
        FirebaseMessaging.getInstance().unsubscribeFromTopic(topicName).addOnCompleteListener {
            if (!it.isSuccessful) Log.d(tag, "$topicName: Unsubscribe failed")
            else Log.d(tag, "$topicName: Unsubscribe Success")
        }
    }

    fun isMailClientPresent(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_SEND)
        intent.setType("text/html")
        val packageManager = context.packageManager
        val list = packageManager.queryIntentActivities(intent, 0)

        return if (list.size == 0) false
        else true
    }
}