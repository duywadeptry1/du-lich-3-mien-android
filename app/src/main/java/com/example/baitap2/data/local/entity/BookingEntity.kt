package com.example.baitap2.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.baitap2.domain.model.Booking

@Entity(
    tableName = "bookings",
    indices = [Index(value = ["placeId"])]
)
data class BookingEntity(
    @PrimaryKey val id: String,
    val placeId: String,
    val placeName: String,
    val customerName: String,
    val serviceName: String,
    val unitPriceVnd: Long,
    val quantity: Int,
    val travelDate: String,
    val note: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
) {
    fun toDomain(): Booking = Booking(
        id = id,
        placeId = placeId,
        placeName = placeName,
        customerName = customerName,
        serviceName = serviceName,
        unitPriceVnd = unitPriceVnd,
        quantity = quantity,
        travelDate = travelDate,
        note = note,
        createdAtEpochMillis = createdAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis
    )

    companion object {
        fun fromDomain(booking: Booking): BookingEntity = BookingEntity(
            id = booking.id,
            placeId = booking.placeId,
            placeName = booking.placeName,
            customerName = booking.customerName,
            serviceName = booking.serviceName,
            unitPriceVnd = booking.unitPriceVnd,
            quantity = booking.quantity,
            travelDate = booking.travelDate,
            note = booking.note,
            createdAtEpochMillis = booking.createdAtEpochMillis,
            updatedAtEpochMillis = booking.updatedAtEpochMillis
        )
    }
}
