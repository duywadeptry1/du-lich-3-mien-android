package com.example.baitap2.domain.repository

import com.example.baitap2.domain.model.Booking
import com.example.baitap2.domain.model.Place
import com.example.baitap2.domain.model.Review
import kotlinx.coroutines.flow.Flow

/**
 * Hợp đồng trừu tượng (Repository Interface) theo nguyên lý Dependency Inversion (SOLID).
 * Tầng ViewModel chỉ phụ thuộc vào interface này, không phụ thuộc trực tiếp vào Room/SQLite.
 */
interface TravelRepository {
    fun observeAllPlaces(): Flow<List<Place>>
    fun observePlaceById(placeId: String): Flow<Place?>
    fun observeAllBookings(): Flow<List<Booking>>

    suspend fun ensureSeedDataInitialized()
    suspend fun toggleFavorite(placeId: String)

    suspend fun upsertBooking(booking: Booking)
    suspend fun deleteBooking(bookingId: String)

    suspend fun upsertReview(review: Review)
    suspend fun deleteReview(reviewId: String)
}
