package com.example.baitap2.domain.model

import androidx.compose.runtime.Immutable

/**
 * Domain Model bất biến (@Immutable) đại diện cho đơn đặt dịch vụ du lịch.
 */
@Immutable
data class Booking(
    val id: String,
    val placeId: String,
    val placeName: String,
    val customerName: String,
    val serviceName: String,
    val unitPriceVnd: Long,
    val quantity: Int,
    val travelDate: String,
    val note: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long = createdAtEpochMillis
) {
    val totalPriceVnd: Long
        get() = unitPriceVnd * quantity
}
