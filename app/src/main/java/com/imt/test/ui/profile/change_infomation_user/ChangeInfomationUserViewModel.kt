package com.imt.test.ui.profile.change_infomation_user

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.GetUserInfoUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.UserInfoDataUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ChangeInformationUserViewModel @Inject constructor(
    private val getUserInfoUseCase: GetUserInfoUseCase,
) : BaseViewModel() {

    private val _userInfo = MutableLiveData<UserInfoDataUiModel>()
    val userInfo: LiveData<UserInfoDataUiModel> = _userInfo

    fun setUserInfo(userInfo: UserInfoDataUiModel) {
        _userInfo.value = userInfo
    }

    fun getUserInfoLoggedIn(userId: String): LiveData<Resource<BaseResponseUiModel<UserInfoDataUiModel>>> {
        return getUserInfoUseCase.invoke(userId).map {
            Resource(
                it.status,
                it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data =
                        response.data?.let { model ->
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
                                email = model.email,
                                iPatId1 = model.iPatId1,
                                iPatPars1 = model.iPatPars1,
                                iPatPass1 = model.iPatPass1,
                                ysnFlg1 = model.ysnFlg1,
                                iPatId2 = model.iPatId2,
                                iPatPars2 = model.iPatPars2,
                                iPatPass2 = model.iPatPass2,
                                ysnFlg2 = model.ysnFlg2,
                                userKbn = model.userKbn
                            )
                        })
                },
                it.message
            )
        }
    }
}