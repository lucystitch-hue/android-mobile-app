package com.imt.test.data.network.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.imt.test.data.network.AppService
import com.imt.test.data.network.common.ApiResponse
import com.imt.test.data.network.common.NetworkBoundResourceNoDb
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.models.BakenImage
import com.imt.test.domain.BaseBakenImageRepository
import com.imt.test.domain.models.BakenImageDomainModel
import dagger.hilt.android.qualifiers.ApplicationContext


class BakenImageRepository(
    @ApplicationContext val context: Context,
    private val appService: AppService
) : BaseBakenImageRepository {
    override fun registBakenImage(userId: String, qrCode: String): LiveData<Resource<BakenImageDomainModel>> {
        return object : NetworkBoundResourceNoDb<BakenImageDomainModel, BakenImage>() {
            override fun createCall(): LiveData<ApiResponse<BakenImage>> {
                return appService.registBakenImage(userId, qrCode)
            }

            override fun transform(item: BakenImage): BakenImageDomainModel {
                return BakenImageDomainModel(
                    memorialId = item.memorialId,
                    image = item.image,
                    regDate = item.regDate
                )
            }
        }.asLiveData()
    }

    override fun getBakenImageById(userId: String, bakenId: String): LiveData<Resource<BakenImageDomainModel>> {
        return object : NetworkBoundResourceNoDb<BakenImageDomainModel, BakenImage>() {
            override fun createCall(): LiveData<ApiResponse<BakenImage>> {
                return appService.getBakenImage(userId, bakenId)
            }

            override fun transform(item: BakenImage): BakenImageDomainModel {
                return BakenImageDomainModel(
                    memorialId = item.memorialId,
                    image = item.image,
                    regDate = item.regDate
                )
            }

        }.asLiveData()
    }
}