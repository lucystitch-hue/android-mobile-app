package com.imt.test.ui.ticketMemorial.scanQRCode

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.imt.test.common.ui.BaseViewModel
import com.imt.test.data.network.common.Resource
import com.imt.test.domain.RegistBakenImageUseCase
import com.imt.test.ui.models.BakenImageModel
import com.imt.test.ui.models.ParamsRegistImage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ScanQrViewModel @Inject constructor(
    private val registBakenImageUseCase: RegistBakenImageUseCase,
) : BaseViewModel() {

    private val _isLeft = MutableLiveData(true)
    val left: LiveData<Boolean> = _isLeft

    fun setLeft(value: Boolean) {
        _isLeft.value = value
    }

    fun registBakenImage(userId: String, qrCode: String): LiveData<Resource<BakenImageModel>> {
        val params = ParamsRegistImage(userId, qrCode)
        return registBakenImageUseCase.invoke(params).map {
            Resource(
                status = it.status,
                data = it.data?.let { model ->
                    BakenImageModel(
                        memorialId = model.memorialId,
                        image = model.image,
                        regDate = model.regDate
                    )
                },
                message = it.message
            )
        }
    }
}