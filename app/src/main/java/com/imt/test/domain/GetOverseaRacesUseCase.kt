package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.TopicDomainModel
import javax.inject.Inject

class GetOverseaRacesUseCase @Inject constructor(private val topicRepository: BaseTopicRepository) :
    LiveDataParametrizedUseCase<String, Resource<List<TopicDomainModel>>> {
    override fun invoke(params: String): LiveData<out Resource<List<TopicDomainModel>>> {
        return topicRepository.getOverseaRace(params)
    }

}