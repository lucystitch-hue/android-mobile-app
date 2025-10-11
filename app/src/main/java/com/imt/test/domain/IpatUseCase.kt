package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.IpatListDomainModel
import javax.inject.Inject

class GetIpatListUseCase @Inject constructor(private val ipatRepository: BaseIpatRepository) :
    LiveDataParametrizedUseCase<String, Resource<BaseResponseDomainModel<IpatListDomainModel>>> {
        override fun invoke(params: String): LiveData<Resource<BaseResponseDomainModel<IpatListDomainModel>>> {
            return ipatRepository.getIpatList(userId = params)
    }
}

class UpdateIpatListUseCase @Inject constructor(private val ipatRepository: BaseIpatRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<BaseResponseDomainModel<IpatListDomainModel>>> {
    override fun invoke(params: List<String>): LiveData<Resource<BaseResponseDomainModel<IpatListDomainModel>>> {
        return ipatRepository.updateIpatList(
            userId = params[0],
            index = params[1],
            iPatId = params[2],
            iPatPars = params[3],
            iPatPass = params[4],
            ysnFlg = params[5]
        )
    }
}