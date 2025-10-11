package com.imt.test.data.network.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.imt.test.data.database.dao.TopicDao
import com.imt.test.data.network.AppService
import com.imt.test.data.network.common.ApiResponse
import com.imt.test.data.network.common.NetworkBoundResourceNoDb
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.models.Topic
import com.imt.test.domain.BaseTopicRepository
import com.imt.test.domain.models.TopicDomainModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import java.time.LocalDate
import java.time.format.DateTimeFormatter


class TopicRepository(
    @ApplicationContext val context: Context,
    private val externalScope: CoroutineScope,
    private val topicDao: TopicDao,
    private val appService: AppService
) : BaseTopicRepository {

    override fun getTopics(): LiveData<Resource<List<TopicDomainModel>>> {

        return object : NetworkBoundResourceNoDb<List<TopicDomainModel>, List<Topic>>() {
            override fun createCall(): LiveData<ApiResponse<List<Topic>>> {
                val systemDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")).toString()
                return appService.fetchTopic(systemDate)
            }

            override fun transform(item: List<Topic>): List<TopicDomainModel> {
                return item.map { model ->
                    TopicDomainModel(
                        place = model.place,
                        date = model.date,
                        grade = model.grade,
                        name = model.name,
                        gradeName = model.gradeName,
                        coller = model.coller
                    )
                }
            }
        }.asLiveData()
    }

    override fun getOverseaRace(systemDate: String): LiveData<Resource<List<TopicDomainModel>>> {
        return object : NetworkBoundResourceNoDb<List<TopicDomainModel>, List<Topic>>() {
            override fun createCall(): LiveData<ApiResponse<List<Topic>>> {
                return appService.getOverseaRaces(systemDate)
            }

            override fun transform(item: List<Topic>): List<TopicDomainModel> {
                return item.map { model ->
                    TopicDomainModel(
                        place = model.place,
                        date = model.date,
                        grade = model.grade,
                        name = model.name,
                        gradeName = model.gradeName,
                        coller = model.coller
                    )
                }
            }
        }.asLiveData()
    }
}