package com.imt.test.ui.profile.notification

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.CountNotificationUseCase
import com.imt.test.domain.GetNotificationDetailUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.CountNotificationsModel
import com.imt.test.ui.models.NotificationUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NotificationDetailViewModel @Inject constructor(
    private val getNotificationDetailUseCase: GetNotificationDetailUseCase,
    private val countNotificationUseCase: CountNotificationUseCase
) :
    BaseViewModel() {

    fun getNotificationDetail(
        userId: String,
        messageCode: String
    ): LiveData<Resource<BaseResponseUiModel<NotificationUiModel>>> {
        return getNotificationDetailUseCase.invoke(listOf(userId, messageCode)).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            NotificationUiModel(
                                status = model.status,
                                title = model.title,
                                message = model.message,
                                messageCode = model.messageCode,
                                sendDate = model.sendDate,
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