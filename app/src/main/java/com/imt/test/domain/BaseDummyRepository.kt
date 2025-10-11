package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.BaseRepository
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.RaceDomainModel

interface BaseDummyRepository : BaseRepository {
    fun getAllDummy(): LiveData<Resource<List<RaceDomainModel>>>

    fun getDummy(id: Int): LiveData<Resource<RaceDomainModel>>
}