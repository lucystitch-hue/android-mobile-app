package com.imt.test.common

import androidx.lifecycle.LiveData

interface LiveDataParametrizedUseCase<in Params,  Result> : BaseUseCase {
    operator fun invoke(params: Params): LiveData<out Result>
}