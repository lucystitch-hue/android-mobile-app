package com.imt.test.ui.favourite.top_ten

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.GetFavHorseListUseCase
import com.imt.test.domain.GetRegisDateUseCase
import com.imt.test.domain.GetTopTenListUseCase
import com.imt.test.domain.GetTopTenListWeeklyUseCase
import com.imt.test.ui.models.BaseResponseUiModel
import com.imt.test.ui.models.FavouriteItemUiModel
import com.imt.test.ui.models.HorseRankingModelUiModel
import com.imt.test.ui.models.RegisDateUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TopTenViewModel @Inject constructor(
    private val getFavHorseListUseCase: GetFavHorseListUseCase,
    private val getTopTenListUseCase: GetTopTenListUseCase,
    private val getTopTenListWeeklyUseCase: GetTopTenListWeeklyUseCase,
    private val getRegisDateUseCase: GetRegisDateUseCase
) : BaseViewModel() {
    fun getHorseList(userId: String): LiveData<Resource<List<FavouriteItemUiModel>>> {
        return getFavHorseListUseCase.invoke(userId).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.map { model ->
                    FavouriteItemUiModel(
                        blr = model.blr,
                        bna = model.bna,
                        sexcod = model.sexcod,
                        age = model.age,
                        delyear = model.delyear,
                        tyn = model.tyn,
                        wkb = model.wkb,
                        rahmaskbn = model.rahmaskbn,
                        shusso = model.shusso,
                        hoboku = model.hoboku,
                        url = model.url,
                        torokuzumi = model.torokuzumi
                    )
                }
            )
        }
    }

    fun getTopTenList(): LiveData<Resource<List<HorseRankingModelUiModel>>> {
        return getTopTenListUseCase.invoke().map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.map { model ->
                    HorseRankingModelUiModel(
                        rnknum = model.rnknum,
                        blr = model.blr,
                        bna = model.bna,
                        count = model.count
                    )
                }
            )
        }
    }

    fun getTopTenListWeekly(): LiveData<Resource<List<HorseRankingModelUiModel>>> {
        return getTopTenListWeeklyUseCase.invoke().map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.map { model ->
                    HorseRankingModelUiModel(
                        rnknum = model.rnknum,
                        blr = model.blr,
                        bna = model.bna,
                        count = model.count
                    )
                }
            )
        }
    }

    fun getRegisDate(): LiveData<Resource<BaseResponseUiModel<RegisDateUiModel>>> {
        return getRegisDateUseCase.invoke().map {
            Resource(
                status = it.status,
                data = it.data?.let { response ->
                    BaseResponseUiModel(
                        success = response.success,
                        message = response.message,
                        data = response.data?.let { model ->
                            RegisDateUiModel(
                                regisDate = model.regisDate
                            )
                        }
                    )
                },
                message = it.message
            )
        }
    }
}