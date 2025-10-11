package com.imt.test.data.network.repository

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.util.Utils
import com.imt.test.data.database.dao.UserInfoDao
import com.imt.test.data.database.models.UserInfoEntity
import com.imt.test.data.network.AppService
import com.imt.test.data.network.common.ApiEmptyResponse
import com.imt.test.data.network.common.ApiErrorResponse
import com.imt.test.data.network.common.ApiResponse
import com.imt.test.data.network.common.ApiSuccessResponse
import com.imt.test.data.network.common.NetworkBoundResource
import com.imt.test.data.network.common.NetworkBoundResourceNoDb
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.models.FcmRequestParam
import com.imt.test.data.network.models.UserInfo
import com.imt.test.domain.BaseUserInfoRepository
import com.imt.test.domain.models.DeleteBettingTicketDomainModel
import com.imt.test.domain.models.FcmResponseDomainModel
import com.imt.test.domain.models.UserInfoDomainModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope


class UserInfoRepository(
    @ApplicationContext val context: Context,
    private val externalScope: CoroutineScope,
    private val userInfoDao: UserInfoDao,
    private val appService: AppService
): BaseUserInfoRepository {

    override fun getUserInfo(id: String): LiveData<Resource<List<UserInfoDomainModel>>> {
        return object : NetworkBoundResource<List<UserInfoDomainModel>, List<UserInfo>>(externalScope) {

            override fun saveCallResult(item: List<UserInfo>) {
                userInfoDao.deleteAll()
                userInfoDao.save(item.map {
                    UserInfoEntity(
                        siteUserId = it.siteUserId,
                        parsNo = it.parsNo,
                        pinCode = it.pinCode,
                        cjnCode = it.cjnCode
                    )
                })
            }

            override fun shouldFetch(data: List<UserInfoDomainModel>?) = Utils.isNetworkConnected(context)

            override fun loadFromDb() = userInfoDao.getAll().map { model ->
                model.map {
                    UserInfoDomainModel(
                        it.siteUserId, it.parsNo, it.pinCode, it.cjnCode
                    )
                }
            }

            override fun createCall() = appService.getUserInfo(id)

        }.asLiveData()
    }
}