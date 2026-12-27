package com.example.baitap2.di

import android.content.Context
import com.example.baitap2.data.local.TravelDatabase
import com.example.baitap2.data.repository.OfflineTravelRepository
import com.example.baitap2.domain.repository.TravelRepository

/**
 * Manual Dependency Injection Container theo chuẩn kiến trúc của Google Android Architecture Guide.
 * Quản lý vòng đời Singleton của Database và Repository mà không gây overhead reflection lúc khởi động.
 */
interface AppContainer {
    val travelRepository: TravelRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val database: TravelDatabase by lazy {
        TravelDatabase.getInstance(context)
    }

    override val travelRepository: TravelRepository by lazy {
        OfflineTravelRepository(
            bookingDao = database.bookingDao(),
            reviewDao = database.reviewDao(),
            favoritePlaceDao = database.favoritePlaceDao()
        )
    }
}
