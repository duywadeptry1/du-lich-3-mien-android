package com.example.baitap2.domain.model

/**
 * Các tiêu chí sắp xếp danh sách địa điểm du lịch.
 */
enum class SortOption(val displayName: String) {
    RATING_DESC("Điểm cao nhất"),
    MOST_REVIEWED("Nhiều đánh giá"),
    NAME_ASC("Tên A - Z")
}
