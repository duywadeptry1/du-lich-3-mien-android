package com.example.baitap2.ui.detail

import androidx.compose.runtime.Immutable
import com.example.baitap2.domain.model.Place

@Immutable
data class BookingFormState(
    val editingBookingId: String? = null,
    val customerName: String = "",
    val selectedServiceName: String = "",
    val quantityText: String = "1",
    val travelDateText: String = "",
    val note: String = "",
    val customerNameError: String? = null,
    val serviceError: String? = null,
    val quantityError: String? = null,
    val dateError: String? = null,
    val noteError: String? = null
) {
    val isEditing: Boolean get() = editingBookingId != null
}

@Immutable
data class ReviewFormState(
    val editingReviewId: String? = null,
    val author: String = "",
    val rating: Int = 5,
    val comment: String = "",
    val authorError: String? = null,
    val ratingError: String? = null,
    val commentError: String? = null
) {
    val isEditing: Boolean get() = editingReviewId != null
}

sealed interface PendingDeleteTarget {
    data class BookingItem(val id: String, val serviceName: String) : PendingDeleteTarget
    data class ReviewItem(val id: String, val author: String) : PendingDeleteTarget
}

@Immutable
data class PlaceDetailUiState(
    val isLoading: Boolean = true,
    val place: Place? = null,
    val bookingForm: BookingFormState = BookingFormState(),
    val reviewForm: ReviewFormState = ReviewFormState(),
    val pendingDeleteTarget: PendingDeleteTarget? = null,
    val isDatePickerVisible: Boolean = false
)
