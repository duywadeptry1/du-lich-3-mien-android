package com.example.baitap2.domain.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import kotlin.math.roundToInt

/**
 * Domain Model bất biến (@Immutable) đại diện cho một danh lam thắng cảnh.
 * Tích hợp tính toán điểm sao trung bình động (displayRating) từ đánh giá thực tế.
 */
@Immutable
data class Place(
    val id: String,
    val name: String,
    val region: Region,
    val address: String,
    val baseRating: Float,
    val description: String,
    @param:DrawableRes val imageResId: Int,
    val bestSeason: String,
    val services: List<ServiceOffering>,
    val itinerary: List<String>,
    val tips: List<String>,
    val isFavorite: Boolean = false,
    val reviews: List<Review> = emptyList(),
    val bookings: List<Booking> = emptyList()
) {
    /**
     * Tính toán điểm đánh giá trung bình động làm tròn 1 chữ số thập phân.
     * Khi có đánh giá từ du khách, kết hợp trọng số nền (weight = 2) với điểm thực tế
     * để phản ánh tức thì trải nghiệm người dùng mà vẫn giữ độ ổn định thống kê.
     */
    val displayRating: Float
        get() {
            if (reviews.isEmpty()) return baseRating
            val baseWeight = 2
            val weightedSum = (baseRating * baseWeight) + reviews.sumOf { it.rating }.toFloat()
            val rawAverage = weightedSum / (baseWeight + reviews.size)
            return (rawAverage * 10f).roundToInt() / 10f
        }

    val reviewCount: Int
        get() = reviews.size
}
