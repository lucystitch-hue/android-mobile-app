package com.imt.test.domain

import com.imt.test.common.BaseRepository

interface BaseHolidayRepository : BaseRepository {
    fun getHolidays(): HashMap<String, String>
}