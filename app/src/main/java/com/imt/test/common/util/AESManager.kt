/*
* Date: March 7, 2024
* Description: Remove Encryption
* */
package com.imt.test.common.util

//import android.util.Base64
//import com.imt.test.BuildConfig
//import java.net.URLDecoder
//import java.net.URLEncoder
//import javax.crypto.Cipher
//import javax.crypto.spec.SecretKeySpec


//object AESManager {
//    private const val ALGORITHM = "AES/ECB/PKCS7Padding"
//    private const val CHARSET = "UTF-8"
//
//    fun encrypt(data: String?, isUserId: Boolean = false): String {
//        if (data.isNullOrEmpty()) {
//            return ""
//        }
//        var retVal = ""
//        try {
//            val key = SecretKeySpec(
//                BuildConfig.APP_KEY.toByteArray(
//                    charset(
//                        CHARSET
//                    )
//                ), ALGORITHM
//            )
//            val cipher = Cipher.getInstance(ALGORITHM)
//            cipher.init(Cipher.ENCRYPT_MODE, key)
//            val byteResult = cipher.doFinal(data.toByteArray())
//            retVal = when (isUserId) {
//                false -> Base64.encodeToString(byteResult, Base64.NO_WRAP)
//                true -> URLEncoder.encode(
//                    URLEncoder.encode(Base64.encodeToString(byteResult, Base64.NO_WRAP), CHARSET),
//                    CHARSET
//                )
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//        return retVal
//    }
//
//    fun decrypt(data: String?, isUserId: Boolean = false): String {
//        if (data.isNullOrEmpty()) {
//            return ""
//        }
//        var retVal = ""
//        try {
//            val newData = when (isUserId) {
//                false -> data
//                true -> URLDecoder.decode(URLDecoder.decode(data, CHARSET), CHARSET)
//            }
//
//            val byteText: ByteArray = Base64.decode(newData, Base64.DEFAULT)
//            val key = SecretKeySpec(
//                BuildConfig.APP_KEY.toByteArray(charset(CHARSET)), ALGORITHM
//            )
//            val cipher = Cipher.getInstance(ALGORITHM)
//            cipher.init(Cipher.DECRYPT_MODE, key)
//            val byteResult = cipher.doFinal(byteText)
//            retVal = String(byteResult, charset(CHARSET))
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//        return retVal
//    }
//}
