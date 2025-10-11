package com.imt.test.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.RemoteException
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.appsflyer.AppsFlyerLib
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.imt.test.R
import com.imt.test.common.Constants
import com.imt.test.common.util.Utils
import com.imt.test.data.network.repository.NotificationRepository
import com.imt.test.ui.authentication.AuthActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class AppFirebaseMessagingService :
    FirebaseMessagingService() {
    private var id = 0
    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    @Inject
    lateinit var notificationRepository: NotificationRepository

    // Receive notification
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        id++.apply {
//        val intent = Intent(this, MainActivity::class.java).apply {
//            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
//        }

            val intent = Intent(this@AppFirebaseMessagingService, AuthActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }

            var title = ""
            var body = ""
            var category: String
            var type: String
            var messageCode: String
            var url: String

            val userId = Utils.getUserId(applicationContext)

            remoteMessage.notification?.let { notification ->
                title = notification.title.toString()
                body = notification.body.toString()
            }

            remoteMessage.data.let { data ->
                category = data[Constants.CATEGORY] ?: "-1"
                type = data[Constants.TYPE] ?: "-1"
                messageCode = data[Constants.MESSAGE_CODE].toString()
                url = data[Constants.URL].toString()
            }
            Log.i(TAG, "title $title body $body type $type, messageCode $messageCode, category $category, url $url")
            scope.launch {
                // This prevent blank notification to be sent after allowing permission
                if (title != "null" && title != "") {
                    intent.apply {
                        putExtra(Constants.MESSAGE_CODE, messageCode)
                        putExtra(Constants.CATEGORY, category)
                        putExtra(Constants.TYPE, type)
                        putExtra(Constants.URL, url)
                    }

                    try {
                        val pendingIntent = PendingIntent.getActivity(
                            this@AppFirebaseMessagingService.applicationContext, this@apply /* Request code */, intent,
                            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_CANCEL_CURRENT
                        )

                        val channelId = getString(R.string.default_notification_channel_id)


                        val notificationManager =
                            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            val channel = NotificationChannel(
                                channelId,
                                getString(R.string.default_notification_channel_id),
                                NotificationManager.IMPORTANCE_DEFAULT
                            )
                            notificationManager.createNotificationChannel(channel)
                        }

                        val countJob = async {
                            delay(1500L)
                            notificationRepository.countNotiService(userId)
                        }
                        val response = countJob.await()
                        val messageCount = response?.data?.count

                        val notificationBuilder =
                            NotificationCompat.Builder(this@AppFirebaseMessagingService.applicationContext, channelId)
                                .apply {
                                    setSmallIcon(R.drawable.ic_notification)
                                    setContentTitle(title)
                                    setContentText(body)
                                    setAutoCancel(true)
                                    setBadgeIconType(NotificationCompat.BADGE_ICON_SMALL)
                                    setContentIntent(pendingIntent)
                                    val activeNotificationCount = notificationManager.activeNotifications.size
                                    if (activeNotificationCount > 0) {
                                        setNumber(1)
                                    } else {
                                        setNumber((messageCount ?: 0))
                                    }
                                }

                        notificationManager.notify(this@apply, notificationBuilder.build())
                        val newIntent = Intent(Constants.ACTION_UPDATE_NOTI_COUNT)
                        newIntent.putExtra(Constants.NOTI_COUNT_KEY, (messageCount ?: 0))
                        LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(newIntent)
                        id++
                    } catch (e: RemoteException) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }
    //Do FCMMessageService start NotificationsProcessingService khi muốn hiển thị thông báo.
    // Nếu FCMMessageService bị kill trước khi NotificationsProcessingService start thì có thể dẫn đến ngoại lệ DeadSystemException.
    //Cách fix:
    //- Do DeadSystemException này chỉ được add khi API >= 24 cho nên sẽ bắt ngoại lên cha của nó là RemoteException.

    // Get new token
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        AppsFlyerLib.getInstance().updateServerUninstallToken(applicationContext, token)
        FirebaseMessaging.getInstance().subscribeToTopic(TOPIC)
        sendRegistrationToServer(token)
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }

    // Regist token with server
    private fun sendRegistrationToServer(token: String) {
        // send token to server
    }

    companion object {
        private const val TOPIC = "PUSH_RC"
        private const val TAG = "AppFirebaseMessagingService"
    }

    override fun handleIntent(intent: Intent?) {
        try {
            if (intent != null) {
                if (intent.extras != null) {
                    val builder =
                        RemoteMessage.Builder(intent.extras!!.getString("from").toString() + "@fcm.googleapis.com")
                    for (key in intent.extras!!.keySet()) {
                        builder.addData(key!!, intent.extras?.getString(key))
                    }
                    onMessageReceived(builder.build())

                } else {
                    super.handleIntent(intent)
                }
            }
        } catch (e: Exception) {
            super.handleIntent(intent)
        }
    }
}