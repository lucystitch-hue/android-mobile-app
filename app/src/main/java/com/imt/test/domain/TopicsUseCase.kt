package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.TopicDomainModel
import javax.inject.Inject

class TopicsUseCase @Inject constructor(private val homeRepository: BaseTopicRepository) :
    LiveDataUseCase<Resource<List<TopicDomainModel>>> {
    override fun invoke(): LiveData<Resource<List<TopicDomainModel>>> {
        return homeRepository.getTopics()
    }
}