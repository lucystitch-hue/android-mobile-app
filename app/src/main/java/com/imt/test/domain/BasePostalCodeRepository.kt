package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.CheckPostalCodeResponseDomainModel

interface BasePostalCodeRepository {

    fun checkPostalCode(postalCode: String): LiveData<Resource<CheckPostalCodeResponseDomainModel>>
}