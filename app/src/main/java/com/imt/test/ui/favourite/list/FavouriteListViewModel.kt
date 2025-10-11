package com.imt.test.ui.favourite.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.*
import com.imt.test.ui.models.FavouriteItemUiModel
import com.imt.test.ui.models.Sys01UiModel
import com.imt.test.ui.models.UrgentNoticeModelUiModel
import com.imt.test.ui.models.UrgentNoticeUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FavouriteListViewModel @Inject constructor(
    private val getFavHorseListUseCase: GetFavHorseListUseCase,
    private val deleteFavHorseUseCase: DeleteFavHorseUseCase,
    private val getFavJockeyListUseCase: GetFavJockeyListUseCase,
    private val deleteFavJockeyUseCase: DeleteFavJockeyUseCase,
    private val deleteMultipleFavHorsesUseCase: DeleteMultipleFavHorsesUseCase,
    private val deleteMultipleFavJockeysUseCase: DeleteMultipleFavJockeysUseCase,
    private val urgentNoticeUseCase: UrgentNoticeUseCase
) : BaseViewModel() {
    private var _dataList = MutableLiveData(listOf<FavouriteItemUiModel>())
    val dataList: LiveData<List<FavouriteItemUiModel>> = _dataList
    var lastBtnStateValue = -1
    private var _countSelected = MutableLiveData(0)
    val countSelected: LiveData<Int> = _countSelected

    fun setData(newList: List<FavouriteItemUiModel>) {
        _dataList.value = newList
    }

    fun setCountSelected(count: Int) {
        _countSelected.value = count
    }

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

    fun deleteFavHorse(userId: String, horseId: String): LiveData<Resource<List<FavouriteItemUiModel>>> {
        return deleteFavHorseUseCase.invoke(listOf(userId, horseId)).map {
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

    fun deleteMultipleFavHorses(userId: String, horseIds: String): LiveData<Resource<List<FavouriteItemUiModel>>> {
        return deleteMultipleFavHorsesUseCase.invoke(listOf(userId, horseIds)).map {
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

    fun getJockeyList(userId: String): LiveData<Resource<List<FavouriteItemUiModel>>> {
        return getFavJockeyListUseCase.invoke(userId).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.map { model ->
                    FavouriteItemUiModel(
                        joccode = model.joccode,
                        jon = model.jon,
                        masflg = model.masflg,
                        joewkb = model.joewkb,
                        param = model.param,
                        url = model.url,
                        torokuzumi = model.torokuzumi
                    )
                }
            )
        }
    }

    fun deleteFavJockey(userId: String, jockeyId: String): LiveData<Resource<List<FavouriteItemUiModel>>> {
        return deleteFavJockeyUseCase.invoke(listOf(userId, jockeyId)).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.map { model ->
                    FavouriteItemUiModel(
                        joccode = model.joccode,
                        jon = model.jon,
                        masflg = model.masflg,
                        joewkb = model.joewkb,
                        param = model.param,
                        url = model.url,
                        torokuzumi = model.torokuzumi
                    )
                }
            )
        }
    }

    fun deleteMultipleFavJockeys(userId: String, jockeyIds: String): LiveData<Resource<List<FavouriteItemUiModel>>> {
        return deleteMultipleFavJockeysUseCase.invoke(listOf(userId, jockeyIds)).map {
            Resource(
                status = it.status,
                message = it.message,
                data = it.data?.map { model ->
                    FavouriteItemUiModel(
                        joccode = model.joccode,
                        jon = model.jon,
                        masflg = model.masflg,
                        joewkb = model.joewkb,
                        param = model.param,
                        url = model.url,
                        torokuzumi = model.torokuzumi
                    )
                }
            )
        }
    }

    fun getUrgentNotice(): LiveData<Resource<UrgentNoticeModelUiModel>> {
        return urgentNoticeUseCase.invoke().map {
            Resource(
                it.status,
                it.data?.let { response ->
                    UrgentNoticeModelUiModel(
                        aysy02 = response.aysy02?.map { mo ->
                            UrgentNoticeUiModel(
                                id = mo?.id,
                                caption = mo?.caption,
                                title = mo?.title,
                                info = mo?.info,
                                hyojiStart = mo?.hyojiStart,
                                hyojiEnd = mo?.hyojiEnd,
                                yukoFlg = mo?.yukoFlg,
                            )
                        },
                        aysy01 = response.aysy01?.map { sys ->
                            Sys01UiModel(
                                sys01keycode = sys?.sys01keycode,
                                sys01name = sys?.sys01name,
                                sys01value = sys?.sys01value,
                                sys01memo = sys?.sys01memo,
                            )
                        },
                    )
                },
                it.message
            )
        }
    }
}