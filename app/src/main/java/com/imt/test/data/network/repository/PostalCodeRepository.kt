package com.imt.test.data.network.repository

import androidx.lifecycle.LiveData
import com.imt.test.data.network.AppService
import com.imt.test.data.network.common.ApiResponse
import com.imt.test.data.network.common.NetworkBoundResourceNoDb
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.models.CheckPostalCodeResponse
import com.imt.test.domain.BasePostalCodeRepository
import com.imt.test.domain.models.CheckPostalCodeResponseDomainModel

class PostalCodeRepository(
    private val appService: AppService
) : BasePostalCodeRepository {
    override fun checkPostalCode(postalCode: String): LiveData<Resource<CheckPostalCodeResponseDomainModel>> {
        return object : NetworkBoundResourceNoDb<CheckPostalCodeResponseDomainModel, CheckPostalCodeResponse>() {
            override fun createCall(): LiveData<ApiResponse<CheckPostalCodeResponse>> {
                return appService.checkPostalCode(postalCode)
            }

            override fun transform(item: CheckPostalCodeResponse): CheckPostalCodeResponseDomainModel {
                return CheckPostalCodeResponseDomainModel(
                    status = item.status,
                    results = item.results,
                    message = item.message
                )
            }
        }.asLiveData()
    }
}