package com.imt.test.data.network.repository

import com.imt.test.data.database.dao.UmacaDao
import com.imt.test.data.database.models.UmacaEntity
import com.imt.test.domain.BaseUmacaRepository
import com.imt.test.domain.models.UmacaDomainModel

class UmacaRepository(
    private val umacaDao: UmacaDao
) : BaseUmacaRepository {
    override suspend fun getUmacaUserId(userId: String): UmacaDomainModel? {
        val result = umacaDao.getUmacaForUserId(userId)
        result?.let {
            return UmacaDomainModel(
                accountNo = it.accountNo,
                birthday = it.birthday,
                pin = it.pin,
                isSelected = it.isSelected
            )
        } ?: run { return null }
    }

    override suspend fun deleteUmacaUserId(userId: String) {
        return umacaDao.deleteUmacaForUserId(userId)
    }

    override suspend fun saveUmacaUserId(userId: String, item: UmacaDomainModel) {
        return umacaDao.save(
            UmacaEntity(
                userId = userId,
                accountNo = item.accountNo,
                birthday = item.birthday,
                pin = item.pin,
                isSelected = item.isSelected
            )
        )
    }
}