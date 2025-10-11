package com.imt.test.data.network.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.imt.test.data.network.AppService
import com.imt.test.data.network.common.ApiResponse
import com.imt.test.data.network.common.NetworkBoundResourceNoDb
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.models.*
import com.imt.test.domain.BaseNotificationRepository
import com.imt.test.domain.models.*
import dagger.hilt.android.qualifiers.ApplicationContext

class NotificationRepository(
    @ApplicationContext val context: Context,
    private val appService: AppService
) : BaseNotificationRepository {
    override fun updateSettings(params: NotificationSettingsParamsDomainModel): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        val model = params.let { NotificationSettingsParams(userId = it.userId, requestBody = it.requestBody) }
        return object : NetworkBoundResourceNoDb<BaseResponseDomainModel<Any>, BaseResponse<Any>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<Any>>> {
                return appService.updateNotificationSettings(model.userId, model.requestBody)
            }

            override fun transform(item: BaseResponse<Any>): BaseResponseDomainModel<Any> {
                return BaseResponseDomainModel(success = item.success, message = item.message, data = item.data)
            }
        }.asLiveData()
    }

    override fun countNotification(userId: String): LiveData<Resource<BaseResponseDomainModel<CountNotificationDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<CountNotificationDomainModel>, BaseResponse<NumNotification>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<NumNotification>>> {
                return appService.getNumNotification(userId)
            }

            override fun transform(item: BaseResponse<NumNotification>): BaseResponseDomainModel<CountNotificationDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { it1 ->
                        CountNotificationDomainModel(count = it1.count)
                    })
            }
        }.asLiveData()
    }

    override fun fetchNotification(userId: String): LiveData<Resource<BaseResponseDomainModel<List<NotificationDomainModel>>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<List<NotificationDomainModel>>, BaseResponse<List<Notification>>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<List<Notification>>>> {
                return appService.fetchNotification(userId)
            }

            override fun transform(item: BaseResponse<List<Notification>>): BaseResponseDomainModel<List<NotificationDomainModel>> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.map { notification ->
                        NotificationDomainModel(
                            sendDate = notification.sendDate,
                            status = notification.status,
                            title = notification.title,
                            messageCode = notification.messageCode,
                            message = notification.message,
                            url = notification.url
                        )

                    })
            }
        }.asLiveData()
    }

    override fun getNotificationDetail(
        userId: String, messageCode: String
    ): LiveData<Resource<BaseResponseDomainModel<NotificationDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<NotificationDomainModel>, BaseResponse<List<Notification>>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<List<Notification>>>> {
                return appService.getNotificationDetail(userId, messageCode)
            }

            override fun transform(item: BaseResponse<List<Notification>>): BaseResponseDomainModel<NotificationDomainModel> {
                return BaseResponseDomainModel(success = item.success, message = item.message,
                    data = when (item.data.isNullOrEmpty()) {
                        true -> null
                        false -> {
                            item.data.first().let { model ->
                                NotificationDomainModel(
                                    sendDate = model.sendDate,
                                    title = model.title,
                                    messageCode = messageCode,
                                    message = model.message,
                                    status = model.status,
                                    url = model.url
                                )
                            }
                        }
                    })
            }
        }.asLiveData()
    }

    override fun markAllAsRead(userId: String): LiveData<Resource<BaseResponseDomainModel<List<NotificationDomainModel>>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<List<NotificationDomainModel>>, BaseResponse<List<Notification>>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<List<Notification>>>> {
                return appService.markAllNotificationAsRead(userId)
            }

            override fun transform(item: BaseResponse<List<Notification>>): BaseResponseDomainModel<List<NotificationDomainModel>> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.map { notification ->
                        NotificationDomainModel(
                            sendDate = notification.sendDate,
                            status = notification.status,
                            title = notification.title,
                            messageCode = notification.messageCode,
                            message = notification.message,
                            url = notification.url
                        )
                    })
            }
        }.asLiveData()
    }

    override fun getSettings(userId: String): LiveData<Resource<BaseResponseDomainModel<NotificationSettingsDomainModel>>> {

        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<NotificationSettingsDomainModel>, BaseResponse<NotificationSettings>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<NotificationSettings>>> {
                return appService.getNotificationSettings(userId)
            }

            override fun transform(item: BaseResponse<NotificationSettings>): BaseResponseDomainModel<NotificationSettingsDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        NotificationSettingsDomainModel(
                            news = model.news,
                            torikeshi = model.torikeshi,
                            jogai = model.jogai,
                            kisyu = model.kisyu,
                            harai = model.harai,
                            thisWeek = model.thisWeek,
                            mokuden = model.mokuden,
                            baba = model.baba,
                            utokubetsu = model.utokubetsu,
                            jikoku = model.jikoku,
                            weather = model.weather,
                            umaWeight = model.umaWeight,
                            yokuden = model.yokuden,
                            favTokubetsu = model.favTokubetsu,
                            favYokuden = model.favYokuden,
                            favHarai = model.favHarai,
                            favJoc = model.favJoc
                        )
                    })
            }
        }.asLiveData()
    }

    suspend fun countNotiService(userId: String): BaseResponse<NumNotification>? {
        return try {
            appService.getCountNotiService(userId)
        } catch (ex: Exception) {
            null
        }
    }
}