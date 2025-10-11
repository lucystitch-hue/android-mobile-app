package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.BaseRepository
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.FavHorseDomainModel
import com.imt.test.domain.models.FavJockeyDomainModel
import com.imt.test.domain.models.HorseRankingDomainModel
import com.imt.test.domain.models.RegisDateDomainModel

interface BaseFavouriteRepository : BaseRepository {
    // horse
    fun getFavHorseList(userId: String): LiveData<Resource<List<FavHorseDomainModel>>>

    fun deleteFavHorse(userId: String, horseId: String): LiveData<Resource<List<FavHorseDomainModel>>>

    fun addFavHorse(userId: String, horseId: String): LiveData<Resource<Any>>
    fun deleteMultipleFavHorses(userId: String, horseIds: String): LiveData<Resource<List<FavHorseDomainModel>>>
    fun searchHorse(
        userId: String,
        bna: String,
        opt: String,
        ewtkbc: String,
        sex: String,
        del: String
    ): LiveData<Resource<List<FavHorseDomainModel>>>

    fun getTopTenList(): LiveData<Resource<List<HorseRankingDomainModel>>>
    fun getTopTenListWeekly(): LiveData<Resource<List<HorseRankingDomainModel>>>

    // jockey
    fun getFavJockeyList(userId: String): LiveData<Resource<List<FavJockeyDomainModel>>>
    fun deleteFavJockey(userId: String, jockeyId: String): LiveData<Resource<List<FavJockeyDomainModel>>>
    fun addFavJockey(userId: String, jockeyId: String): LiveData<Resource<Any>>
    fun deleteMultipleFavJockeys(userId: String, jockeyIds: String): LiveData<Resource<List<FavJockeyDomainModel>>>
    fun searchJockey(userId: String, param: String): LiveData<Resource<List<FavJockeyDomainModel>>>

    fun getRegistDate(): LiveData<Resource<BaseResponseDomainModel<RegisDateDomainModel>>>
}