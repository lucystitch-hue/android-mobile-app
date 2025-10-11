package com.imt.test.domain

import javax.inject.Inject

class HolidayUseCase @Inject constructor(private val holidayRepository: BaseHolidayRepository) {
    fun invoke(): HashMap<String, String> {
        return holidayRepository.getHolidays()
    }
}