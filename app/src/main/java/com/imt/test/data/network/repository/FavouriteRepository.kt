package com.imt.test.data.network.repository

import androidx.lifecycle.LiveData
import com.imt.test.data.network.AppService
import com.imt.test.data.network.common.ApiResponse
import com.imt.test.data.network.common.NetworkBoundResourceNoDb
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.models.BaseResponse
import com.imt.test.data.network.models.FavHorseModel
import com.imt.test.data.network.models.FavJockeyModel
import com.imt.test.data.network.models.HorseRankingModel
import com.imt.test.data.network.models.RegisDateModel
import com.imt.test.domain.BaseFavouriteRepository
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.FavHorseDomainModel
import com.imt.test.domain.models.FavJockeyDomainModel
import com.imt.test.domain.models.HorseRankingDomainModel
import com.imt.test.domain.models.RegisDateDomainModel

class FavouriteRepository(
    private val appService: AppService
) : BaseFavouriteRepository {

    // horse
    override fun getFavHorseList(userId: String): LiveData<Resource<List<FavHorseDomainModel>>> {
        return object : NetworkBoundResourceNoDb<List<FavHorseDomainModel>, List<FavHorseModel>>() {
            override fun createCall(): LiveData<ApiResponse<List<FavHorseModel>>> {
                return appService.getFavouriteHorseList(userId = userId)
            }

            override fun transform(item: List<FavHorseModel>): List<FavHorseDomainModel> {
                return item.map {
                    FavHorseDomainModel(
                        blr = it.blr,
                        bna = it.bna,
                        sexcod = it.sexcod,
                        age = it.age,
                        delyear = it.delyear,
                        tyn = it.tyn,
                        wkb = it.wkb,
                        rahmaskbn = it.rahmaskbn,
                        shusso = it.shusso,
                        hoboku = it.hoboku,
                        url = it.url,
                        torokuzumi = it.torokuzumi
                    )
                }
            }

        }.asLiveData()
    }

    override fun addFavHorse(userId: String, horseId: String): LiveData<Resource<Any>> {
        return object : NetworkBoundResourceNoDb<Any, Any>() {
            override fun createCall(): LiveData<ApiResponse<Any>> {
                return appService.addFavouriteHorse(userId = userId, horseId = horseId)
            }

            override fun transform(item: Any): Any {
                return item
            }

        }.asLiveData()
    }

    override fun deleteFavHorse(userId: String, horseId: String): LiveData<Resource<List<FavHorseDomainModel>>> {
        return object : NetworkBoundResourceNoDb<List<FavHorseDomainModel>, List<FavHorseModel>>() {
            override fun createCall(): LiveData<ApiResponse<List<FavHorseModel>>> {
                return appService.deleteFavouriteHorse(userId = userId, horseId = horseId)
            }

            override fun transform(item: List<FavHorseModel>): List<FavHorseDomainModel> {
                return item.map {
                    FavHorseDomainModel(
                        blr = it.blr,
                        bna = it.bna,
                        sexcod = it.sexcod,
                        age = it.age,
                        delyear = it.delyear,
                        tyn = it.tyn,
                        wkb = it.wkb,
                        rahmaskbn = it.rahmaskbn,
                        shusso = it.shusso,
                        hoboku = it.hoboku,
                        url = it.url,
                        torokuzumi = it.torokuzumi
                    )
                }
            }
        }.asLiveData()
    }

    override fun deleteMultipleFavHorses(
        userId: String,
        horseIds: String
    ): LiveData<Resource<List<FavHorseDomainModel>>> {
        return object : NetworkBoundResourceNoDb<List<FavHorseDomainModel>, List<FavHorseModel>>() {
            override fun createCall(): LiveData<ApiResponse<List<FavHorseModel>>> {
                return appService.deleteMultipleFavouriteHorses(userId = userId, horseIds = horseIds)
            }

            override fun transform(item: List<FavHorseModel>): List<FavHorseDomainModel> {
                return item.map {
                    FavHorseDomainModel(
                        blr = it.blr,
                        bna = it.bna,
                        sexcod = it.sexcod,
                        age = it.age,
                        delyear = it.delyear,
                        tyn = it.tyn,
                        wkb = it.wkb,
                        rahmaskbn = it.rahmaskbn,
                        shusso = it.shusso,
                        hoboku = it.hoboku,
                        url = it.url,
                        torokuzumi = it.torokuzumi
                    )
                }
            }
        }.asLiveData()
    }

    override fun searchHorse(
        userId: String,
        bna: String,
        opt: String,
        ewtkbc: String,
        sex: String,
        del: String
    ): LiveData<Resource<List<FavHorseDomainModel>>> {
        return object : NetworkBoundResourceNoDb<List<FavHorseDomainModel>, List<FavHorseModel>>() {
            override fun createCall(): LiveData<ApiResponse<List<FavHorseModel>>> {
                return appService.searchHorse(
                    userId = userId,
                    bna = bna,
                    opt = opt,
                    ewtkbc = ewtkbc,
                    sex = sex,
                    del = del
                )
            }

            override fun transform(item: List<FavHorseModel>): List<FavHorseDomainModel> {
                return item.map {
                    FavHorseDomainModel(
                        blr = it.blr,
                        bna = it.bna,
                        sexcod = it.sexcod,
                        age = it.age,
                        delyear = it.delyear,
                        tyn = it.tyn,
                        wkb = it.wkb,
                        rahmaskbn = it.rahmaskbn,
                        shusso = it.shusso,
                        hoboku = it.hoboku,
                        url = it.url,
                        torokuzumi = it.torokuzumi
                    )
                }
            }
        }.asLiveData()
    }

    override fun getTopTenList(): LiveData<Resource<List<HorseRankingDomainModel>>> {
        return object : NetworkBoundResourceNoDb<List<HorseRankingDomainModel>, List<HorseRankingModel>>() {
            override fun createCall(): LiveData<ApiResponse<List<HorseRankingModel>>> {
                return appService.getTopTenList()
            }

            override fun transform(item: List<HorseRankingModel>): List<HorseRankingDomainModel> {
                return item.map {
                    HorseRankingDomainModel(
                        rnknum = it.rnknum,
                        blr = it.blr,
                        bna = it.bna,
                        count = it.count
                    )
                }
            }

        }.asLiveData()
    }

    override fun getTopTenListWeekly(): LiveData<Resource<List<HorseRankingDomainModel>>> {
        return object : NetworkBoundResourceNoDb<List<HorseRankingDomainModel>, List<HorseRankingModel>>() {
            override fun createCall(): LiveData<ApiResponse<List<HorseRankingModel>>> {
                return appService.getTopTenListWeekly()
            }

            override fun transform(item: List<HorseRankingModel>): List<HorseRankingDomainModel> {
                return item.map {
                    HorseRankingDomainModel(
                        rnknum = it.rnknum,
                        blr = it.blr,
                        bna = it.bna,
                        count = it.count
                    )
                }
            }

        }.asLiveData()
    }


    // jockey
    override fun getFavJockeyList(userId: String): LiveData<Resource<List<FavJockeyDomainModel>>> {
        return object : NetworkBoundResourceNoDb<List<FavJockeyDomainModel>, List<FavJockeyModel>>() {
            override fun createCall(): LiveData<ApiResponse<List<FavJockeyModel>>> {
                return appService.getFavouriteJockeyList(userId = userId)
            }

            override fun transform(item: List<FavJockeyModel>): List<FavJockeyDomainModel> {
                return item.map {
                    FavJockeyDomainModel(
                        joccode = it.joccode,
                        jon = it.jon,
                        masflg = it.masflg,
                        joewkb = it.joewkb,
                        url = it.url,
                        param = it.param,
                        torokuzumi = it.torokuzumi
                    )
                }
            }
        }.asLiveData()
    }

    override fun addFavJockey(userId: String, jockeyId: String): LiveData<Resource<Any>> {
        return object : NetworkBoundResourceNoDb<Any, Any>() {
            override fun createCall(): LiveData<ApiResponse<Any>> {
                return appService.addFavouriteJockey(userId = userId, jockeyId = jockeyId)
            }

            override fun transform(item: Any): Any {
                return item
            }

        }.asLiveData()
    }

    override fun deleteFavJockey(userId: String, jockeyId: String): LiveData<Resource<List<FavJockeyDomainModel>>> {
        return object : NetworkBoundResourceNoDb<List<FavJockeyDomainModel>, List<FavJockeyModel>>() {
            override fun createCall(): LiveData<ApiResponse<List<FavJockeyModel>>> {
                return appService.deleteFavouriteJockey(userId = userId, jockeyId = jockeyId)
            }

            override fun transform(item: List<FavJockeyModel>): List<FavJockeyDomainModel> {
                return item.map {
                    FavJockeyDomainModel(
                        joccode = it.joccode,
                        jon = it.jon,
                        masflg = it.masflg,
                        joewkb = it.joewkb,
                        url = it.url,
                        param = it.param,
                        torokuzumi = it.torokuzumi
                    )
                }
            }
        }.asLiveData()
    }

    override fun deleteMultipleFavJockeys(
        userId: String,
        jockeyIds: String
    ): LiveData<Resource<List<FavJockeyDomainModel>>> {
        return object : NetworkBoundResourceNoDb<List<FavJockeyDomainModel>, List<FavJockeyModel>>() {
            override fun createCall(): LiveData<ApiResponse<List<FavJockeyModel>>> {
                return appService.deleteMultipleFavouriteJockeys(userId = userId, jockeyIds = jockeyIds)
            }

            override fun transform(item: List<FavJockeyModel>): List<FavJockeyDomainModel> {
                return item.map {
                    FavJockeyDomainModel(
                        joccode = it.joccode,
                        jon = it.jon,
                        masflg = it.masflg,
                        joewkb = it.joewkb,
                        url = it.url,
                        param = it.param,
                        torokuzumi = it.torokuzumi
                    )
                }
            }
        }.asLiveData()
    }

    override fun searchJockey(
        userId: String,
        param: String
    ): LiveData<Resource<List<FavJockeyDomainModel>>> {
        return object : NetworkBoundResourceNoDb<List<FavJockeyDomainModel>, List<FavJockeyModel>>() {
            override fun createCall(): LiveData<ApiResponse<List<FavJockeyModel>>> {
                return appService.searchJockey(userId = userId, param = param)
            }

            override fun transform(item: List<FavJockeyModel>): List<FavJockeyDomainModel> {
                return item.map {
                    FavJockeyDomainModel(
                        joccode = it.joccode,
                        jon = it.jon,
                        initial = it.initial,
                        masflg = it.masflg,
                        joewkb = it.joewkb,
                        url = it.url,
                        param = it.param,
                        torokuzumi = it.torokuzumi
                    )
                }
            }
        }.asLiveData()
    }

    override fun getRegistDate(): LiveData<Resource<BaseResponseDomainModel<RegisDateDomainModel>>> {
        return object :
            NetworkBoundResourceNoDb<BaseResponseDomainModel<RegisDateDomainModel>, BaseResponse<RegisDateModel>>() {
            override fun createCall(): LiveData<ApiResponse<BaseResponse<RegisDateModel>>> {
                return appService.getRegistDate()
            }

            override fun transform(item: BaseResponse<RegisDateModel>): BaseResponseDomainModel<RegisDateDomainModel> {
                return BaseResponseDomainModel(
                    success = item.success,
                    message = item.message,
                    data = item.data?.let { model ->
                        RegisDateDomainModel(model.regisDate)
                    })
            }

        }.asLiveData()
    }
}