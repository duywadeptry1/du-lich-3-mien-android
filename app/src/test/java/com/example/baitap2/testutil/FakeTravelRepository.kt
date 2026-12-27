package com.example.baitap2.testutil

import com.example.baitap2.data.local.seed.PlaceCatalogDataSource
import com.example.baitap2.domain.model.Booking
import com.example.baitap2.domain.model.Place
import com.example.baitap2.domain.model.Review
import com.example.baitap2.domain.repository.TravelRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * In-memory Test Double của TravelRepository phục vụ Unit Test độc lập không cần SQLite thật.
 */
class FakeTravelRepository(
    initialPlaces: List<Place> = PlaceCatalogDataSource.catalogPlaces
) : TravelRepository {

    private val catalog = initialPlaces
    private val bookingsFlow = MutableStateFlow<List<Booking>>(emptyList())
    private val reviewsFlow = MutableStateFlow<List<Review>>(emptyList())
    private val favoritesFlow = MutableStateFlow<Set<String>>(emptySet())

    override fun observeAllPlaces(): Flow<List<Place>> {
        return combine(bookingsFlow, reviewsFlow, favoritesFlow) { bookings, reviews, favs ->
            val bookingsByPlace = bookings.groupBy { it.placeId }
            val reviewsByPlace = reviews.groupBy { it.placeId }
            catalog.map { place ->
                place.copy(
                    isFavorite = place.id in favs,
                    bookings = bookingsByPlace[place.id].orEmpty(),
                    reviews = reviewsByPlace[place.id].orEmpty()
                )
            }
        }
    }

    override fun observePlaceById(placeId: String): Flow<Place?> {
        return observeAllPlaces().map { list -> list.firstOrNull { it.id == placeId } }
    }

    override fun observeAllBookings(): Flow<List<Booking>> = bookingsFlow

    override suspend fun ensureSeedDataInitialized() = Unit

    override suspend fun toggleFavorite(placeId: String) {
        favoritesFlow.update { current ->
            if (placeId in current) current - placeId else current + placeId
        }
    }

    override suspend fun upsertBooking(booking: Booking) {
        bookingsFlow.update { current ->
            val existingIndex = current.indexOfFirst { it.id == booking.id }
            if (existingIndex >= 0) {
                current.toMutableList().apply { set(existingIndex, booking) }
            } else {
                listOf(booking) + current
            }
        }
    }

    override suspend fun deleteBooking(bookingId: String) {
        bookingsFlow.update { current -> current.filterNot { it.id == bookingId } }
    }

    override suspend fun upsertReview(review: Review) {
        reviewsFlow.update { current ->
            val existingIndex = current.indexOfFirst { it.id == review.id }
            if (existingIndex >= 0) {
                current.toMutableList().apply { set(existingIndex, review) }
            } else {
                listOf(review) + current
            }
        }
    }

    override suspend fun deleteReview(reviewId: String) {
        reviewsFlow.update { current -> current.filterNot { it.id == reviewId } }
    }
}
