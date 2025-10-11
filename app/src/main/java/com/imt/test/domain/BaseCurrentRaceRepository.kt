package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.BaseRepository
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.CurrentRaceDomainModel
import com.imt.test.domain.models.LatestEventDateDomainModel

interface BaseCurrentRaceRepository : BaseRepository {
    fun getCurrentRaceByDate(date: String) : LiveData<Resource<List<CurrentRaceDomainModel>>>
    fun getLatestEventDate(): LiveData<Resource<BaseResponseDomainModel<LatestEventDateDomainModel>>>
}