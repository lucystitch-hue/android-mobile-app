package com.imt.test.domain

import com.imt.test.common.BaseRepository
import com.imt.test.domain.models.NewsDomainModel

interface BaseNewsRepository : BaseRepository {

    suspend fun fetchNews(maxValue: Int): List<NewsDomainModel>?
}