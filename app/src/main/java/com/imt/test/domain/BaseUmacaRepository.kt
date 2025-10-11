package com.imt.test.domain

import com.imt.test.common.BaseRepository
import com.imt.test.domain.models.UmacaDomainModel

interface BaseUmacaRepository : BaseRepository {
    suspend fun getUmacaUserId(userId: String): UmacaDomainModel?

    suspend fun deleteUmacaUserId(userId: String)

    suspend fun saveUmacaUserId(userId: String, item: UmacaDomainModel)

}