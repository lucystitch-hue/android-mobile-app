package com.imt.test.ui.profile.ipat

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.common.util.Utils
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.GetIpatListUseCase
import com.imt.test.domain.UpdateIpatListUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.IpatListUiModel
import com.imt.test.ui.models.UserInfoSkipLoginModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NumberLinkViewModel @Inject constructor(
    private val getIpatListUseCase: GetIpatListUseCase,
    private val updateIpatListUseCase: UpdateIpatListUseCase
) : BaseViewModel() {
    fun getIpatList(context: Context, userId: String)
            : LiveData<Resource<BaseResponseUiModel<IpatListUiModel>>> {
        return getIpatListUseCase.invoke(userId).map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            Utils.updateIpatList(context, model)
                            IpatListUiModel(
                                iPatId1 = model.iPatId1,
                                iPatPars1 = model.iPatPars1,
                                iPatPass1 = model.iPatPass1,
                                ysnFlg1 = model.ysnFlg1,
                                iPatId2 = model.iPatId2,
                                iPatPars2 = model.iPatPars2,
                                iPatPass2 = model.iPatPass2,
                                ysnFlg2 = model.ysnFlg2,
                            )
                        }
                    )
                },
                message = it.message
            )
        }
    }

    fun updateIpatList(context: Context, userId: String, index: String, ipat: UserInfoSkipLoginModel)
            : LiveData<Resource<BaseResponseUiModel<IpatListUiModel>>> {
        return updateIpatListUseCase.invoke(
            listOf(
                userId,
                index,
                ipat.siteUserId,
                ipat.parsNo,
                ipat.pinCode,
                ipat.flag
            )
        ).map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            Utils.updateIpatList(context, model)
                            IpatListUiModel(
                                iPatId1 = model.iPatId1,
                                iPatPars1 = model.iPatPars1,
                                iPatPass1 = model.iPatPass1,
                                ysnFlg1 = model.ysnFlg1,
                                iPatId2 = model.iPatId2,
                                iPatPars2 = model.iPatPars2,
                                iPatPass2 = model.iPatPass2,
                                ysnFlg2 = model.ysnFlg2,
                            )
                        }
                    )
                },
                message = it.message
            )
        }
    }

    fun updateList(context: Context, userId: String, index: String, ipat: UserInfoSkipLoginModel)
            : LiveData<Resource<BaseResponseUiModel<IpatListUiModel>>> {
        return updateIpatListUseCase.invoke(
            listOf(
                userId,
                index,
                ipat.siteUserId,
                ipat.parsNo,
                ipat.pinCode,
                ipat.flag
            )
        ).map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            Utils.updateIpatList(context, model)
                            IpatListUiModel(
                                iPatId1 = model.iPatId1,
                                iPatPars1 = model.iPatPars1,
                                iPatPass1 = model.iPatPass1,
                                ysnFlg1 = model.ysnFlg1,
                                iPatId2 = model.iPatId2,
                                iPatPars2 = model.iPatPars2,
                                iPatPass2 = model.iPatPass2,
                                ysnFlg2 = model.ysnFlg2,
                            )
                        }
                    )
                },
                message = it.message
            )
        }
    }
}