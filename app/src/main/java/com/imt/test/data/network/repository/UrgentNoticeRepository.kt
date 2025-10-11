package com.imt.test.data.network.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.imt.test.data.network.AppService
import com.imt.test.data.network.common.ApiResponse
import com.imt.test.data.network.common.NetworkBoundResourceNoDb
import com.imt.test.data.network.common.Resource
import com.imt.test.data.network.models.UrgentNoticeModel
import com.imt.test.domain.BaseUrgentNotice
import com.imt.test.domain.models.Sys01DomainModel
import com.imt.test.domain.models.UrgentNoticeDomainModel
import com.imt.test.domain.models.UrgentNoticeModelDomainModel
import dagger.hilt.android.qualifiers.ApplicationContext

class UrgentNoticeRepository(
    @ApplicationContext val context: Context,
    private val appService: AppService
) : BaseUrgentNotice {
    override fun getUrgentNotice(): LiveData<Resource<UrgentNoticeModelDomainModel>> {
        return object : NetworkBoundResourceNoDb<UrgentNoticeModelDomainModel, UrgentNoticeModel>() {
            override fun createCall(): LiveData<ApiResponse<UrgentNoticeModel>> {
                return appService.getUrgentNotice()
            }

            override fun transform(item: UrgentNoticeModel): UrgentNoticeModelDomainModel {
                return UrgentNoticeModelDomainModel(aysy01 = item.aysy01?.map { sys ->
                    Sys01DomainModel(
                        sys01keycode = sys?.sys01keycode,
                        sys01name = sys?.sys01name,
                        sys01value = sys?.sys01value,
                        sys01memo = sys?.sys01memo,
                    )
                }, aysy02 = item.aysy02?.map { mo ->
                    UrgentNoticeDomainModel(
                        id = mo?.id,
                        caption = mo?.caption,
                        title = mo?.title,
                        info = mo?.info,
                        hyojiStart = mo?.hyojiStart,
                        hyojiEnd = mo?.hyojiEnd,
                        yukoFlg = mo?.yukoFlg,
                    )
                })
            }
        }.asLiveData()
    }
}