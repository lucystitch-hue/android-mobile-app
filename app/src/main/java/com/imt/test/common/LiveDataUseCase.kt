package com.imt.test.common

import androidx.lifecycle.LiveData

interface LiveDataUseCase<Result> : BaseUseCase {
    operator fun invoke(): LiveData<Result>
}
