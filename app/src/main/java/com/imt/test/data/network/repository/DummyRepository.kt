package com.imt.test.data.network.repository

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.imt.test.common.util.Utils
import com.imt.test.data.database.dao.DummyDao
import com.imt.test.data.database.models.DummyEntity
import com.imt.test.data.network.AppService
import com.imt.test.data.network.common.NetworkBoundResource
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.models.Dummy
import com.imt.test.domain.BaseDummyRepository
import com.imt.test.domain.models.RaceDomainModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

class DummyRepository @Inject constructor(
    @ApplicationContext val context: Context,
    private val externalScope: CoroutineScope,
    private val dummyDao: DummyDao,
    private val dummyService: AppService
) : BaseDummyRepository {


    override fun getAllDummy(): LiveData<Resource<List<RaceDomainModel>>> {
        return object : NetworkBoundResource<List<RaceDomainModel>, List<Dummy>>(externalScope) {
            override fun saveCallResult(item: List<Dummy>) {
                dummyDao.deleteAll()
                dummyDao.save(item.map { DummyEntity(it.id, it.location, it.date, it.type, it.location) })
            }

            override fun shouldFetch(data: List<RaceDomainModel>?) =
                Utils.isNetworkConnected(context)

            override fun loadFromDb() = dummyDao.getAll().map {
                it.map { model ->
                    RaceDomainModel(
                        model.id, model.location, model.date, model.type, model.location
                    )
                }
            }

            override fun createCall() = dummyService.fetchAll()

        }.asLiveData()
    }

    override fun getDummy(id: Int): LiveData<Resource<RaceDomainModel>> {
        return object : NetworkBoundResource<RaceDomainModel, Dummy>(externalScope) {
            override fun saveCallResult(item: Dummy) {
                dummyDao.save(DummyEntity(item.id, item.location, item.date, item.type, item.location))
            }

            override fun shouldFetch(data: RaceDomainModel?) = Utils.isNetworkConnected(context)

            override fun loadFromDb() = dummyDao.getByID(id).map { model ->
                RaceDomainModel(model.id, model.location, model.date, model.type, model.location)
            }

            override fun createCall() = dummyService.fetchByID(id)

        }.asLiveData()
    }
}
