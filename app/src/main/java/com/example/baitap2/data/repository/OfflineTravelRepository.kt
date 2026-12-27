package com.example.baitap2.data.repository

import com.example.baitap2.data.local.dao.BookingDao
import com.example.baitap2.data.local.dao.FavoritePlaceDao
import com.example.baitap2.data.local.dao.ReviewDao
import com.example.baitap2.data.local.entity.BookingEntity
import com.example.baitap2.data.local.entity.FavoritePlaceEntity
import com.example.baitap2.data.local.entity.ReviewEntity
import com.example.baitap2.data.local.seed.PlaceCatalogDataSource
import com.example.baitap2.domain.model.Booking
import com.example.baitap2.domain.model.Place
import com.example.baitap2.domain.model.Review
import com.example.baitap2.domain.repository.TravelRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Triển khai Offline-First của TravelRepository sử dụng Room SQLite kết hợp Kotlin Flow.
 * Mọi thao tác I/O đều chạy bất đồng bộ trên Dispatchers.IO, đảm bảo Main Thread luôn mượt 60/120fps.
 */
class OfflineTravelRepository(
    private val bookingDao: BookingDao,
    private val reviewDao: ReviewDao,
    private val favoritePlaceDao: FavoritePlaceDao,
    private val catalogPlaces: List<Place> = PlaceCatalogDataSource.catalogPlaces,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : TravelRepository {

    override fun observeAllPlaces(): Flow<List<Place>> {
        return combine(
            bookingDao.observeAllBookings(),
            reviewDao.observeAllReviews(),
            favoritePlaceDao.observeFavoritePlaceIds()
        ) { bookingEntities, reviewEntities, favoriteIds ->
            val bookingsByPlace = bookingEntities
                .map { it.toDomain() }
                .groupBy { it.placeId }
            val reviewsByPlace = reviewEntities
                .map { it.toDomain() }
                .groupBy { it.placeId }
            val favoriteSet = favoriteIds.toSet()

            catalogPlaces.map { template ->
                template.copy(
                    isFavorite = template.id in favoriteSet,
                    reviews = reviewsByPlace[template.id].orEmpty(),
                    bookings = bookingsByPlace[template.id].orEmpty()
                )
            }
        }.flowOn(ioDispatcher)
    }

    override fun observePlaceById(placeId: String): Flow<Place?> {
        return observeAllPlaces().map { places ->
            places.firstOrNull { it.id == placeId }
        }
    }

    override fun observeAllBookings(): Flow<List<Booking>> {
        return bookingDao.observeAllBookings()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(ioDispatcher)
    }

    override suspend fun ensureSeedDataInitialized() = withContext(ioDispatcher) {
        if (reviewDao.countReviews() == 0) {
            val seedEntities = PlaceCatalogDataSource.initialSampleReviews()
                .map(ReviewEntity::fromDomain)
            reviewDao.insertSeedReviews(seedEntities)
        }
    }

    override suspend fun toggleFavorite(placeId: String) = withContext(ioDispatcher) {
        if (favoritePlaceDao.isFavorite(placeId)) {
            favoritePlaceDao.removeFavorite(placeId)
        } else {
            favoritePlaceDao.addFavorite(
                FavoritePlaceEntity(
                    placeId = placeId,
                    savedAtEpochMillis = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun upsertBooking(booking: Booking) = withContext(ioDispatcher) {
        bookingDao.upsertBooking(BookingEntity.fromDomain(booking))
    }

    override suspend fun deleteBooking(bookingId: String) = withContext(ioDispatcher) {
        bookingDao.deleteBookingById(bookingId)
    }

    override suspend fun upsertReview(review: Review) = withContext(ioDispatcher) {
        reviewDao.upsertReview(ReviewEntity.fromDomain(review))
    }

    override suspend fun deleteReview(reviewId: String) = withContext(ioDispatcher) {
        reviewDao.deleteReviewById(reviewId)
    }
}
