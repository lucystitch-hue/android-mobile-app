package com.imt.test.data.network.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.imt.test.data.network.AppService
import com.imt.test.data.network.common.ApiResponse
import com.imt.test.data.network.common.NetworkBoundResourceNoDb
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.models.BaseResponse
import com.imt.test.data.network.models.FcmRequestParam
import com.imt.test.domain.BaseFcmRepository
import com.imt.test.domain.models.BaseResponseDomainModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class FcmRepository @Inject constructor(
    @ApplicationContext val context: Context,
    private val appService: AppService
) : BaseFcmRepository {
    override fun pushFcmToken(
        userId: String,
        tknNum: String,
        uToken: String
    ): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return object : NetworkBoundResourceNoDb<BaseResponseDomainModel<Any>, BaseResponse<Any>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<Any>>> {
                val params = FcmRequestParam(
                    userId = userId,
                    tknNum = tknNum,
                    uToken = uToken
                )
                return appService.pushToken(params)
            }

            override fun transform(item: BaseResponse<Any>): BaseResponseDomainModel<Any> {
                return BaseResponseDomainModel(success = item.success, message = item.message, data = item.data)
            }
        }.asLiveData()
    }

    override fun dropFcmToken(userId: String, uToken: String): LiveData<Resource<BaseResponseDomainModel<Any>>> {
        return object : NetworkBoundResourceNoDb<BaseResponseDomainModel<Any>, BaseResponse<Any>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<Any>>> {
                return appService.dropToken(mapOf("userId" to userId, "uToken" to uToken))
            }

            override fun transform(item: BaseResponse<Any>): BaseResponseDomainModel<Any> {
                return BaseResponseDomainModel(success = item.success, message = item.message, data = item.data)
            }
        }.asLiveData()
    }
}