package com.imt.test.domain

import com.imt.test.domain.models.UmacaDomainModel
import javax.inject.Inject

class SaveUmacaUseCase @Inject constructor(private val umacaRepository: BaseUmacaRepository) {
    suspend fun invoke(userId: String, item: UmacaDomainModel) {
        return umacaRepository.saveUmacaUserId(userId, item)
    }
}

class DeleteUmacaUseCase @Inject constructor(private val umacaRepository: BaseUmacaRepository) {
    suspend fun invoke(userId: String) {
        return umacaRepository.deleteUmacaUserId(userId)
    }
}

class GetUmacaUseCase @Inject constructor(private val umacaRepository: BaseUmacaRepository) {
    suspend fun invoke(userId: String): UmacaDomainModel? {
        return umacaRepository.getUmacaUserId(userId)
    }
}