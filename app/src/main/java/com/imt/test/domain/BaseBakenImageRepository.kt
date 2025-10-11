package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.BaseRepository
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BakenImageDomainModel

interface BaseBakenImageRepository : BaseRepository {
    fun registBakenImage(userId: String, qrCode: String): LiveData<Resource<BakenImageDomainModel>>
    fun getBakenImageById(userId: String, bakenId: String): LiveData<Resource<BakenImageDomainModel>>

}