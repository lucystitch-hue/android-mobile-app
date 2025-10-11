package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.*

interface BaseNotificationRepository {
    fun updateSettings(params: NotificationSettingsParamsDomainModel): LiveData<Resource<BaseResponseDomainModel<Any>>>
    fun countNotification(userId: String): LiveData<Resource<BaseResponseDomainModel<CountNotificationDomainModel>>>

    fun fetchNotification(userId: String): LiveData<Resource<BaseResponseDomainModel<List<NotificationDomainModel>>>>

    fun getNotificationDetail(
        userId: String, messageCode: String
    ): LiveData<Resource<BaseResponseDomainModel<NotificationDomainModel>>>

    fun markAllAsRead(userId: String): LiveData<Resource<BaseResponseDomainModel<List<NotificationDomainModel>>>>

    fun getSettings(userId: String): LiveData<Resource<BaseResponseDomainModel<NotificationSettingsDomainModel>>>
}