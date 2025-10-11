package com.imt.test.ui.live

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.imt.test.common.ui.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LiveViewModel @Inject constructor() : BaseViewModel() {
    private val _started = MutableLiveData(false)
    val started: LiveData<Boolean> = _started

    fun startOrPause() {
        _started.value = _started.value != true
    }

    fun setStartOrPause(newVal: Boolean) {
        _started.value = newVal
    }
}