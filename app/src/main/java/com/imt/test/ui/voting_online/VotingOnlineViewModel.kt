package com.imt.test.ui.voting_online

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.imt.test.common.ui.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class VotingOnlineViewModel @Inject constructor(
) : BaseViewModel() {
    private var _currentUrl = MutableLiveData("")
    val currentUrl: LiveData<String> = _currentUrl
    var currentName = ""

    fun setCurrentUrl(url: String) {
        _currentUrl.value = url
    }
 }