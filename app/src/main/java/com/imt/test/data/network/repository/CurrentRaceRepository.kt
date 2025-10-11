package com.imt.test.data.network.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.imt.test.data.database.dao.CurrentRaceDao
import com.imt.test.data.network.AppService
import com.imt.test.data.network.common.ApiResponse
import com.imt.test.data.network.common.NetworkBoundResourceNoDb
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.models.BaseResponse
import com.imt.test.data.network.models.CurrentRace
import com.imt.test.data.network.models.LatestEventDate
import com.imt.test.domain.BaseCurrentRaceRepository
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.CurrentRaceDomainModel
import com.imt.test.domain.models.LatestEventDateDomainModel
import com.imt.test.domain.models.Race
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

class CurrentRaceRepository @Inject constructor(
    @ApplicationContext val context: Context,
    private val externalScope: CoroutineScope,
    private val currentRaceDao: CurrentRaceDao,
    private val currentRaceService: AppService
) : BaseCurrentRaceRepository {
    override fun getCurrentRaceByDate(date: String): LiveData<Resource<List<CurrentRaceDomainModel>>> {
        return object : NetworkBoundResourceNoDb<List<CurrentRaceDomainModel>, List<CurrentRace>>() {
            override fun createCall(): LiveData<ApiResponse<List<CurrentRace>>> {
                return currentRaceService.fetchCurrentRaces(date)
            }

            override fun transform(item: List<CurrentRace>): List<CurrentRaceDomainModel> {
                return item.map { it1 ->
                    CurrentRaceDomainModel(it1.date, it1.place, it1.coller, it1.races.map { it2 ->
                        Race(
                            no = it2.no,
                            name = it2.name,
                            mark = it2.mark,
                            starttime = it2.starttime,
                            cource = it2.cource,
                            distance = it2.distance,
                            count = it2.count,
                            result = it2.result,
                            video = it2.video,
                            odds = it2.odds,
                            oddsUrl = it2.oddsUrl,
                            linkUrl = it2.linkUrl,
                            resultUrl = it2.resultUrl,
                            videoUrl = it2.videoUrl
                        )
                    })
                }
            }
        }.asLiveData()
    }

    override fun getLatestEventDate(): LiveData<Resource<BaseResponseDomainModel<LatestEventDateDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<LatestEventDateDomainModel>, BaseResponse<LatestEventDate>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<LatestEventDate>>> {
                return currentRaceService.getLatestEventDate()
            }

            override fun transform(item: BaseResponse<LatestEventDate>): BaseResponseDomainModel<LatestEventDateDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        LatestEventDateDomainModel(model.latestEventDate)
                    })
            }

        }.asLiveData()
    }
}