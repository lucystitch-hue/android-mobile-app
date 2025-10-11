package com.imt.test.ui.profile.change_infomation_user

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.CheckPostalCodeUseCase
import com.imt.test.domain.UpdateInfoUseCase
import com.imt.test.domain.models.UpdateInfoParamsDomainModel
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.CheckPostalCodeResponseUiModel
import com.imt.test.ui.models.UserInfoDataUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class InputChangeInformationUserViewModel @Inject constructor(
    private val updateInfoUseCase: UpdateInfoUseCase,
    private val checkPostalCodeUseCase: CheckPostalCodeUseCase
) : BaseViewModel() {
    fun updateUserInfo(newUserInfo: UserInfoDataUiModel): LiveData<Resource<BaseResponseUiModel<UserInfoDataUiModel>>> {
        val userInfoParams = UpdateInfoParamsDomainModel(
            birthday = newUserInfo.birthday,
            job = newUserInfo.job,
            postCode = newUserInfo.postCode,
            sex = newUserInfo.sex,
            racingStartYear = newUserInfo.racingStartYear,
            dayOff = newUserInfo.dayOff,
            regisReason = newUserInfo.regisReason,
            serviceType = newUserInfo.serviceType,
            userId = newUserInfo.userId
        )
        return updateInfoUseCase.invoke(userInfoParams).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            UserInfoDataUiModel(
                                userId = model.userId,
                                birthday = model.birthday,
                                sex = model.sex,
                                job = model.job,
                                postCode = model.postCode,
                                racingStartYear = model.racingStartYear,
                                serviceType = model.serviceType,
                                regisReason = model.regisReason,
                                dayOff = model.dayOff,
                            )
                        }
                    )
                }
            )

        }
    }

    fun checkPostalCode(postalCode: String): LiveData<Resource<CheckPostalCodeResponseUiModel>> {
        return checkPostalCodeUseCase.invoke(postalCode).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.let { response ->
                    CheckPostalCodeResponseUiModel(
                        status = response.status,
                        message = response.message,
                        results = response.results
                    )

                }
            )
        }
    }
}