package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.BaseRepository
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.FcmResponseDomainModel
import com.imt.test.domain.models.UserInfoDomainModel

interface BaseUserInfoRepository : BaseRepository {

    fun getUserInfo(id: String): LiveData<Resource<List<UserInfoDomainModel>>>
}