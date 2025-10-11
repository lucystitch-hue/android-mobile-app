package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.BaseRepository
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.IpatListDomainModel

interface BaseIpatRepository : BaseRepository {
    fun getIpatList(userId: String): LiveData<Resource<BaseResponseDomainModel<IpatListDomainModel>>>

    fun updateIpatList(
        userId: String,
        index: String,
        iPatId: String,
        iPatPars: String,
        iPatPass: String,
        ysnFlg: String,
    ): LiveData<Resource<BaseResponseDomainModel<IpatListDomainModel>>>

    fun updateUmacaFlag(flag: Int): LiveData<Resource<BaseResponseDomainModel<Any>>>
}