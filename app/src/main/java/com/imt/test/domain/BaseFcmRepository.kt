package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.BaseRepository
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel

interface BaseFcmRepository : BaseRepository {
//    fun pushFcmToken(userId: String, tknNum: String, uToken: String ): LiveData<Resource<FcmResponseDomainModel>>
//    fun dropFcmToken(uToken: String ): LiveData<Resource<FcmResponseDomainModel>>

    fun pushFcmToken(userId: String, tknNum: String, uToken: String): LiveData<Resource<BaseResponseDomainModel<Any>>>
    fun dropFcmToken(userId: String, uToken: String): LiveData<Resource<BaseResponseDomainModel<Any>>>
}