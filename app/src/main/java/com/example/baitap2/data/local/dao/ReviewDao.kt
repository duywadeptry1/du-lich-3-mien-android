package com.example.baitap2.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.example.baitap2.data.local.entity.ReviewEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews ORDER BY createdAtEpochMillis DESC")
    fun observeAllReviews(): Flow<List<ReviewEntity>>

    @Query("SELECT COUNT(*) FROM reviews")
    suspend fun countReviews(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSeedReviews(entities: List<ReviewEntity>)

    @Upsert
    suspend fun upsertReview(entity: ReviewEntity)

    @Query("DELETE FROM reviews WHERE id = :reviewId")
    suspend fun deleteReviewById(reviewId: String)
}
