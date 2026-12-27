package com.example.baitap2.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.baitap2.domain.model.Review

@Entity(
    tableName = "reviews",
    indices = [Index(value = ["placeId"])]
)
data class ReviewEntity(
    @PrimaryKey val id: String,
    val placeId: String,
    val author: String,
    val rating: Int,
    val comment: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
) {
    fun toDomain(): Review = Review(
        id = id,
        placeId = placeId,
        author = author,
        rating = rating,
        comment = comment,
        createdAtEpochMillis = createdAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis
    )

    companion object {
        fun fromDomain(review: Review): ReviewEntity = ReviewEntity(
            id = review.id,
            placeId = review.placeId,
            author = review.author,
            rating = review.rating,
            comment = review.comment,
            createdAtEpochMillis = review.createdAtEpochMillis,
            updatedAtEpochMillis = review.updatedAtEpochMillis
        )
    }
}
