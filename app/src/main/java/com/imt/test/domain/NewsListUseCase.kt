package com.imt.test.domain

import com.imt.test.domain.models.NewsDomainModel
import javax.inject.Inject

class FetchNewsUseCase @Inject constructor(private val newsRepository: BaseNewsRepository) {
    suspend fun invoke(maxValue: Int): List<NewsDomainModel>? {
        return newsRepository.fetchNews(maxValue)
    }
}