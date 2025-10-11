package com.imt.test.common

import com.imt.test.domain.models.DomainModel
import com.imt.test.ui.models.UiModel

interface BaseUiModelsMapper {
    fun mapDomainModelToUiModel(domainModel: DomainModel): UiModel?
}