package com.daksliv.mylifeos.data.repository

import android.content.Context
import com.daksliv.mylifeos.data.database.AppDatabase
import com.daksliv.mylifeos.domain.usecases.MaterializeDayUseCase
import com.daksliv.mylifeos.domain.usecases.RolloverUseCase

class PlanningRepository(db: AppDatabase, appContext: Context) {
    private val materialize = MaterializeDayUseCase(db, appContext)
    private val rollover = RolloverUseCase(db, appContext)

    suspend fun planToday(dateIso: String): PlanResult {
        val rolled = rollover.run(dateIso)
        val materialized = materialize.run(dateIso)
        return PlanResult(materialized, rolled)
    }
}

data class PlanResult(val materialized: Int, val rolledOver: Int)