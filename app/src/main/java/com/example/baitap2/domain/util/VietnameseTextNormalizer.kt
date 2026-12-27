package com.example.baitap2.domain.util

import java.text.Normalizer
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Bộ tiện ích chuẩn hóa tiếng Việt (bỏ dấu thanh & chữ đ/Đ) phục vụ tìm kiếm thông minh,
 * cùng các hàm định dạng tiền tệ VNĐ và ngày tháng.
 */
object VietnameseTextNormalizer {
    private val diacriticsRegex = "\\p{InCombiningDiacriticalMarks}+".toRegex()
    private val whitespaceRegex = "\\s+".toRegex()

    fun normalize(input: String): String {
        if (input.isBlank()) return ""
        val decomposed = Normalizer.normalize(input.trim(), Normalizer.Form.NFD)
        return diacriticsRegex.replace(decomposed, "")
            .replace('đ', 'd')
            .replace('Đ', 'd')
            .lowercase(Locale.ROOT)
            .replace(whitespaceRegex, " ")
    }

    fun matchesQuery(target: String, query: String): Boolean {
        val normalizedQuery = normalize(query)
        if (normalizedQuery.isEmpty()) return true
        val normalizedTarget = normalize(target)
        return normalizedQuery.split(" ").all { token ->
            normalizedTarget.contains(token)
        }
    }
}

object DisplayFormatters {
    private val vndLocale = Locale.forLanguageTag("vi-VN")
    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")

    fun formatVnd(amount: Long): String {
        val formatted = NumberFormat.getNumberInstance(vndLocale).format(amount)
        return "$formatted ₫"
    }

    fun formatEpochDate(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(epochMillis)
            .atZone(zoneId)
            .toLocalDate()
            .format(dateFormatter)
    }
}
