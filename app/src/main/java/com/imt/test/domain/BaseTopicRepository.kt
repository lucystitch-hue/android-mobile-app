package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.BaseRepository
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.TopicDomainModel

interface BaseTopicRepository : BaseRepository {
    fun getTopics(): LiveData<Resource<List<TopicDomainModel>>>

    fun getOverseaRace(systemDate: String): LiveData<Resource<List<TopicDomainModel>>>
}