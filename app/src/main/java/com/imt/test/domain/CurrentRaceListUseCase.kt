package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.CurrentRaceDomainModel
import javax.inject.Inject
 class CurrentRaceListUseCase @Inject constructor(private val currentRaceRepository: BaseCurrentRaceRepository) :
    LiveDataParametrizedUseCase<String, Resource<List<CurrentRaceDomainModel>>> {
     override fun invoke(params: String): LiveData<out Resource<List<CurrentRaceDomainModel>>> {
         return currentRaceRepository.getCurrentRaceByDate(params)
     }
 }