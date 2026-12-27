package com.example.baitap2.domain.model

import androidx.compose.runtime.Immutable

/**
 * Gói dịch vụ trải nghiệm tại địa điểm kèm đơn giá tham khảo (VNĐ).
 */
@Immutable
data class ServiceOffering(
    val name: String,
    val unitPriceVnd: Long,
    val unitLabel: String = "khách"
)
