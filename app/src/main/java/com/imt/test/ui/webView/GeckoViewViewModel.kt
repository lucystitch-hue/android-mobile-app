package com.imt.test.ui.webView

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.imt.test.common.ui.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import org.mozilla.geckoview.GeckoSession
import javax.inject.Inject

@HiltViewModel
class GeckoViewViewModel @Inject constructor() : BaseViewModel() {
    var savedSessionStateGecko: GeckoSession.SessionState? = null
    private val _started = MutableLiveData(false)
    val started: LiveData<Boolean> = _started

    fun startOrPause() {
        _started.value = _started.value != true
    }

    fun setStartOrPause(newVal: Boolean) {
        _started.value = newVal
    }
}