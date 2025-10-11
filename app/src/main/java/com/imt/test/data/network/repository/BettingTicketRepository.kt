package com.imt.test.data.network.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.imt.test.data.database.dao.BettingTicketDao
import com.imt.test.data.network.AppService
import com.imt.test.data.network.common.ApiResponse
import com.imt.test.data.network.common.NetworkBoundResourceNoDb
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.models.BettingTicket
import com.imt.test.data.network.models.DeleteBettingTicket
import com.imt.test.domain.BaseBettingTicketRepository
import com.imt.test.domain.models.BettingTicketDomainModel
import com.imt.test.domain.models.DeleteBettingTicketDomainModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope


class BettingTicketRepository(
    @ApplicationContext val context: Context,
    private val externalScope: CoroutineScope,
    private val bettingTicketDao: BettingTicketDao,
    private val appService: AppService
) : BaseBettingTicketRepository {

    override fun getListBettingTicket(userId: String): LiveData<Resource<List<BettingTicketDomainModel>>> {
        return object : NetworkBoundResourceNoDb<List<BettingTicketDomainModel>, List<BettingTicket>>() {
            override fun createCall(): LiveData<ApiResponse<List<BettingTicket>>> {
                return appService.fetchListBettingTickets(userId)
            }

            override fun transform(item: List<BettingTicket>): List<BettingTicketDomainModel> {
                return item.map { model ->
                    BettingTicketDomainModel(
                        memorialId = model.memorialId,
                        place = model.place,
                        date = model.date,
                        grade = model.grade,
                        name = model.name,
                        raceNo = model.raceNo,
                        userId = model.userId,
                    )
                }
            }
        }.asLiveData()
    }

    override fun deleteBettingTicket(
        userId: String,
        bakenId: String
    ): LiveData<Resource<DeleteBettingTicketDomainModel>> {
        return object : NetworkBoundResourceNoDb<DeleteBettingTicketDomainModel, DeleteBettingTicket>() {
            override fun createCall(): LiveData<ApiResponse<DeleteBettingTicket>> {
                return appService.deleteBettingTicket(userId, bakenId)
            }

            override fun transform(item: DeleteBettingTicket): DeleteBettingTicketDomainModel {
                return DeleteBettingTicketDomainModel(status = item.status)
            }
        }.asLiveData()
    }

    override fun deleteMultipleTickets(
        userId: String,
        bakenIds: String
    ): LiveData<Resource<List<BettingTicketDomainModel>>> {
        return object : NetworkBoundResourceNoDb<List<BettingTicketDomainModel>, List<BettingTicket>>() {
            override fun createCall(): LiveData<ApiResponse<List<BettingTicket>>> {
                return appService.deleteMultipleTickets(userId, bakenIds)
            }

            override fun transform(item: List<BettingTicket>): List<BettingTicketDomainModel> {
                return item.map { model ->
                    BettingTicketDomainModel(
                        memorialId = model.memorialId,
                        place = model.place,
                        date = model.date,
                        grade = model.grade,
                        name = model.name,
                        raceNo = model.raceNo,
                        userId = model.userId,
                    )
                }
            }
        }.asLiveData()
    }
}