package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.BaseRepository
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.TopicDomainModel

interface BaseFeaturedRaceRepository : BaseRepository {
    fun getOverseaRaces(): LiveData<Resource<BaseResponseDomainModel<List<TopicDomainModel>>>>

}