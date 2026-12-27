package com.example.baitap2.domain.model

/**
 * Phân loại vùng miền du lịch chuẩn hóa bằng Enum thay vì Magic String.
 */
enum class Region(val displayName: String) {
    ALL("Tất cả"),
    NORTH("Miền Bắc"),
    CENTRAL("Miền Trung"),
    SOUTH("Miền Nam")
}
