package com.imt.test.domain

import androidx.lifecycle.LiveData
import com.imt.test.common.LiveDataParametrizedUseCase
import com.imt.test.common.LiveDataUseCase
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.models.BaseResponseDomainModel
import com.imt.test.domain.models.FavHorseDomainModel
import com.imt.test.domain.models.FavJockeyDomainModel
import com.imt.test.domain.models.HorseRankingDomainModel
import com.imt.test.domain.models.RegisDateDomainModel
import javax.inject.Inject


// horse
class SaveFavHorseUseCase @Inject constructor(private val favouriteRepository: BaseFavouriteRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<Any>> {
    override fun invoke(params: List<String>): LiveData<out Resource<Any>> {
        return favouriteRepository.addFavHorse(userId = params[0], horseId = params[1])
    }
}

class DeleteFavHorseUseCase @Inject constructor(private val favouriteRepository: BaseFavouriteRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<List<FavHorseDomainModel>>> {
    override fun invoke(params: List<String>): LiveData<out Resource<List<FavHorseDomainModel>>> {
        return favouriteRepository.deleteFavHorse(userId = params[0], horseId = params[1])
    }
}

class DeleteMultipleFavHorsesUseCase @Inject constructor(private val favouriteRepository: BaseFavouriteRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<List<FavHorseDomainModel>>> {
    override fun invoke(params: List<String>): LiveData<out Resource<List<FavHorseDomainModel>>> {
        return favouriteRepository.deleteMultipleFavHorses(userId = params[0], horseIds = params[1])
    }
}

class GetFavHorseListUseCase @Inject constructor(private val favouriteRepository: BaseFavouriteRepository) :
    LiveDataParametrizedUseCase<String, Resource<List<FavHorseDomainModel>>> {
    override fun invoke(params: String): LiveData<out Resource<List<FavHorseDomainModel>>> {
        return favouriteRepository.getFavHorseList(userId = params)
    }
}

class SearchHorseUseCase @Inject constructor(private val favouriteRepository: BaseFavouriteRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<List<FavHorseDomainModel>>> {
    override fun invoke(params: List<String>): LiveData<out Resource<List<FavHorseDomainModel>>> {
        return favouriteRepository.searchHorse(
            userId = params[0],
            bna = params[1],
            opt = params[2],
            ewtkbc = params[3],
            sex = params[4],
            del = params[5]
        )
    }
}

class GetTopTenListUseCase @Inject constructor(private val favouriteRepository: BaseFavouriteRepository) :
    LiveDataUseCase<Resource<List<HorseRankingDomainModel>>> {
    override fun invoke(): LiveData<Resource<List<HorseRankingDomainModel>>> {
        return favouriteRepository.getTopTenList()
    }
}

class GetTopTenListWeeklyUseCase @Inject constructor(private val favouriteRepository: BaseFavouriteRepository) :
    LiveDataUseCase<Resource<List<HorseRankingDomainModel>>> {
    override fun invoke(): LiveData<Resource<List<HorseRankingDomainModel>>> {
        return favouriteRepository.getTopTenListWeekly()
    }
}

// jockey

class SaveFavJockeyUseCase @Inject constructor(private val favouriteRepository: BaseFavouriteRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<Any>> {
    override fun invoke(params: List<String>): LiveData<out Resource<Any>> {
        return favouriteRepository.addFavJockey(userId = params[0], jockeyId = params[1])
    }
}

class DeleteFavJockeyUseCase @Inject constructor(private val favouriteRepository: BaseFavouriteRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<List<FavJockeyDomainModel>>> {
    override fun invoke(params: List<String>): LiveData<out Resource<List<FavJockeyDomainModel>>> {
        return favouriteRepository.deleteFavJockey(userId = params[0], jockeyId = params[1])
    }
}

class DeleteMultipleFavJockeysUseCase @Inject constructor(private val favouriteRepository: BaseFavouriteRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<List<FavJockeyDomainModel>>> {
    override fun invoke(params: List<String>): LiveData<out Resource<List<FavJockeyDomainModel>>> {
        return favouriteRepository.deleteMultipleFavJockeys(userId = params[0], jockeyIds = params[1])
    }
}

class GetFavJockeyListUseCase @Inject constructor(private val favouriteRepository: BaseFavouriteRepository) :
    LiveDataParametrizedUseCase<String, Resource<List<FavJockeyDomainModel>>> {
    override fun invoke(params: String): LiveData<out Resource<List<FavJockeyDomainModel>>> {
        return favouriteRepository.getFavJockeyList(userId = params)
    }
}

class SearchJockeyUseCase @Inject constructor(private val favouriteRepository: BaseFavouriteRepository) :
    LiveDataParametrizedUseCase<List<String>, Resource<List<FavJockeyDomainModel>>> {
    override fun invoke(params: List<String>): LiveData<out Resource<List<FavJockeyDomainModel>>> {
        return favouriteRepository.searchJockey(
            userId = params[0],
            param = params[1]
        )
    }
}

class GetRegisDateUseCase @Inject constructor(private val favouriteRepository: BaseFavouriteRepository) :
    LiveDataUseCase<Resource<BaseResponseDomainModel<RegisDateDomainModel>>> {
    override fun invoke(): LiveData<Resource<BaseResponseDomainModel<RegisDateDomainModel>>> {
        return favouriteRepository.getRegistDate()
    }
}