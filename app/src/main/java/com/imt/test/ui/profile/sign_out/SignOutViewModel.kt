package com.imt.test.ui.profile.sign_out

import androidx.lifecycle.ViewModel
import com.imt.test.domain.DropTokenUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SignOutViewModel @Inject constructor(
    private val dropTokenUseCase: DropTokenUseCase
) : ViewModel() {}