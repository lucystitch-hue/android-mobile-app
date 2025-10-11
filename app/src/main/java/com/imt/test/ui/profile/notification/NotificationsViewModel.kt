package com.imt.test.ui.profile.notification

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.CountNotificationUseCase
import com.imt.test.domain.GetNotificationListUseCase
import com.imt.test.domain.MarkAllNotificationsAsReadUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.CountNotificationsModel
import com.imt.test.ui.models.NotificationUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val getNotificationListUseCase: GetNotificationListUseCase,
    private val markAllNotificationsAsReadUseCase: MarkAllNotificationsAsReadUseCase,
    private val countNotificationUseCase: CountNotificationUseCase
) : BaseViewModel() {

    private val _notificationList = MutableLiveData<List<NotificationUiModel>>()
    var notificationList: LiveData<List<NotificationUiModel>> = _notificationList

    fun setNotiList(list: List<NotificationUiModel>) {
        _notificationList.value = list
    }

    fun fetchNotification(userId: String): LiveData<Resource<BaseResponseUiModel<List<NotificationUiModel>>>> {
        return getNotificationListUseCase.invoke(userId).map {
            Resource(
                status = it.status, message = it.message, data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.map { model ->
                            NotificationUiModel(
                                sendDate = model.sendDate,
                                status = model.status,
                                title = model.title,
                                messageCode = model.messageCode,
                                message = model.message,
                                url = model.url
                            )
                        }
                    )
                }
            )
        }
    }

    fun markAllAsRead(userId: String): LiveData<Resource<BaseResponseUiModel<List<NotificationUiModel>>>> {
        return markAllNotificationsAsReadUseCase.invoke(userId).map {
            Resource(
                status = it.status, message = it.message, data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.map { model ->
                            NotificationUiModel(
                                sendDate = model.sendDate,
                                status = model.status,
                                title = model.title,
                                messageCode = model.messageCode,
                                message = model.message,
                                url = model.url
                            )
                        }
                    )
                }
            )
        }
    }

    fun getCountNotification(userId: String): LiveData<Resource<BaseResponseUiModel<CountNotificationsModel>>> {
        return countNotificationUseCase.invoke(userId).map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            CountNotificationsModel(
                                count = model.count,
                            )
                        }
                    )
                },
                message = it.message
            )
        }
    }
}