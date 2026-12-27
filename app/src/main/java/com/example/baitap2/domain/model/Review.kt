package com.example.baitap2.domain.model

import androidx.compose.runtime.Immutable

/**
 * Domain Model bất biến (@Immutable) đại diện cho một đánh giá của du khách.
 */
@Immutable
data class Review(
    val id: String,
    val placeId: String,
    val author: String,
    val rating: Int,
    val comment: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long = createdAtEpochMillis
)
