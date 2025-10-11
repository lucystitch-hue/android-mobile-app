/*
* Date: March 7, 2024
* Description: Remove Encryption
* */

package com.imt.test.data.network.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.imt.test.common.util.Utils
import com.imt.test.data.network.AppService
import com.imt.test.data.network.common.ApiResponse
import com.imt.test.data.network.common.NetworkBoundResourceNoDb
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.models.BaseResponse
import com.imt.test.data.network.models.IpatList
import com.imt.test.domain.BaseIpatRepository
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.IpatListDomainModel
import dagger.hilt.android.qualifiers.ApplicationContext

class IpatRepository(
    @ApplicationContext val context: Context,
    private val appService: AppService
) : BaseIpatRepository {

    override fun getIpatList(userId: String): LiveData<Resource<BaseResponseDomainModel<IpatListDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<IpatListDomainModel>, BaseResponse<IpatList>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<IpatList>>> {
                return appService.getListIpat(userId)
            }

            override fun transform(item: BaseResponse<IpatList>): BaseResponseDomainModel<IpatListDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        IpatListDomainModel(
                            iPatId1 = model.iPatId1,
                            iPatPars1 = model.iPatPars1,
                            iPatPass1 = model.iPatPass1,
                            ysnFlg1 = model.ysnFlg1,
                            iPatId2 = model.iPatId2,
                            iPatPars2 = model.iPatPars2,
                            iPatPass2 = model.iPatPass2,
                            ysnFlg2 = model.ysnFlg2,
                        )
                    })
            }
        }.asLiveData()
    }

    override fun updateIpatList(
        userId: String,
        index: String,
        iPatId: String,
        iPatPars: String,
        iPatPass: String,
        ysnFlg: String
    ): LiveData<Resource<BaseResponseDomainModel<IpatListDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<IpatListDomainModel>, BaseResponse<IpatList>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<IpatList>>> {
                val requestBody: Map<String, String> = if (index == "1") {
                    mapOf(
                        "iPatId1" to iPatId,
                        "iPatPars1" to iPatPars,
                        "iPatPass1" to iPatPass,
                        "ysnFlg1" to ysnFlg,
                    )
                } else {
                    mapOf(
                        "iPatId2" to iPatId,
                        "iPatPars2" to iPatPars,
                        "iPatPass2" to iPatPass,
                        "ysnFlg2" to ysnFlg,
                    )
                }
                return appService.updateIpat(userId, requestBody)
            }

            override fun transform(item: BaseResponse<IpatList>): BaseResponseDomainModel<IpatListDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        IpatListDomainModel(
                            iPatId1 = model.iPatId1,
                            iPatPars1 = model.iPatPars1,
                            iPatPass1 = model.iPatPass1,
                            ysnFlg1 = model.ysnFlg1,
                            iPatId2 = model.iPatId2,
                            iPatPars2 = model.iPatPars2,
                            iPatPass2 = model.iPatPass2,
                            ysnFlg2 = model.ysnFlg2,
                        )
                    })
            }
        }.asLiveData()
    }

    override fun updateUmacaFlag(flag: Int): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        val userId = Utils.getUserId(context)
        return object : NetworkBoundResourceNoDb<BaseResponseDomainModel<Any>, BaseResponse<Any>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<Any>>> {
                return appService.updateUmacaFlag(userId, mapOf("umacaFlg" to flag))
            }

            override fun transform(item: BaseResponse<Any>): BaseResponseDomainModel<Any> {
                return BaseResponseDomainModel(
                    success = item.success, message = item.message, data = item.data
                )
            }
        }.asLiveData()
    }
}