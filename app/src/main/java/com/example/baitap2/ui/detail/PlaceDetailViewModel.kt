package com.example.baitap2.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.baitap2.domain.model.Booking
import com.example.baitap2.domain.model.Review
import com.example.baitap2.domain.repository.TravelRepository
import com.example.baitap2.domain.util.DisplayFormatters
import com.example.baitap2.domain.validation.TravelValidators
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel màn hình Chi tiết Địa điểm.
 * Đóng gói toàn bộ logic CRUD Đặt dịch vụ & Đánh giá, kiểm tra hợp lệ dữ liệu (Validation),
 * xác nhận trước khi xóa và phát sự kiện Snackbar một lần (One-off UI Events).
 */
class PlaceDetailViewModel(
    private val placeId: String,
    private val repository: TravelRepository,
    private val clockProvider: () -> Long = { System.currentTimeMillis() },
    private val todayProvider: () -> LocalDate = { LocalDate.now() }
) : ViewModel() {

    private val bookingFormFlow = MutableStateFlow(BookingFormState())
    private val reviewFormFlow = MutableStateFlow(ReviewFormState())
    private val pendingDeleteFlow = MutableStateFlow<PendingDeleteTarget?>(null)
    private val datePickerVisibleFlow = MutableStateFlow(false)

    private val _snackbarMessages = Channel<String>(Channel.BUFFERED)
    val snackbarMessages: Flow<String> = _snackbarMessages.receiveAsFlow()

    val uiState: StateFlow<PlaceDetailUiState> = combine(
        repository.observePlaceById(placeId),
        bookingFormFlow,
        reviewFormFlow,
        pendingDeleteFlow,
        datePickerVisibleFlow
    ) { place, bookingForm, reviewForm, pendingDelete, isDatePickerOpen ->
        val resolvedBookingForm = if (
            bookingForm.selectedServiceName.isBlank() &&
            place != null &&
            place.services.isNotEmpty()
        ) {
            bookingForm.copy(selectedServiceName = place.services.first().name)
        } else {
            bookingForm
        }

        PlaceDetailUiState(
            isLoading = false,
            place = place,
            bookingForm = resolvedBookingForm,
            reviewForm = reviewForm,
            pendingDeleteTarget = pendingDelete,
            isDatePickerVisible = isDatePickerOpen
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlaceDetailUiState()
    )

    fun onToggleFavorite() {
        viewModelScope.launch {
            repository.toggleFavorite(placeId)
        }
    }

    // --- Quản lý Form Đặt Dịch Vụ (Booking CRUD) ---

    fun onCustomerNameChange(value: String) {
        bookingFormFlow.update { it.copy(customerName = value, customerNameError = null) }
    }

    fun onServiceSelected(serviceName: String) {
        bookingFormFlow.update { it.copy(selectedServiceName = serviceName, serviceError = null) }
    }

    fun onQuantityChange(value: String) {
        val filtered = value.filter { it.isDigit() }.take(2)
        bookingFormFlow.update { it.copy(quantityText = filtered, quantityError = null) }
    }

    fun onIncrementQuantity() {
        val current = bookingFormFlow.value.quantityText.toIntOrNull() ?: 1
        val next = (current + 1).coerceAtMost(TravelValidators.MAX_QUANTITY)
        bookingFormFlow.update { it.copy(quantityText = next.toString(), quantityError = null) }
    }

    fun onDecrementQuantity() {
        val current = bookingFormFlow.value.quantityText.toIntOrNull() ?: 1
        val next = (current - 1).coerceAtLeast(TravelValidators.MIN_QUANTITY)
        bookingFormFlow.update { it.copy(quantityText = next.toString(), quantityError = null) }
    }

    fun onTravelDateChange(value: String) {
        bookingFormFlow.update { it.copy(travelDateText = value, dateError = null) }
    }

    fun onOpenDatePicker() {
        datePickerVisibleFlow.value = true
    }

    fun onDismissDatePicker() {
        datePickerVisibleFlow.value = false
    }

    fun onDatePickedFromMillis(utcEpochMillis: Long) {
        val formattedDate = DisplayFormatters.formatEpochDate(utcEpochMillis, ZoneOffset.UTC)
        bookingFormFlow.update { it.copy(travelDateText = formattedDate, dateError = null) }
        datePickerVisibleFlow.value = false
    }

    fun onNoteChange(value: String) {
        bookingFormFlow.update { it.copy(note = value, noteError = null) }
    }

    fun onStartEditBooking(booking: Booking) {
        bookingFormFlow.value = BookingFormState(
            editingBookingId = booking.id,
            customerName = booking.customerName,
            selectedServiceName = booking.serviceName,
            quantityText = booking.quantity.toString(),
            travelDateText = booking.travelDate,
            note = booking.note
        )
    }

    fun onCancelEditBooking() {
        val defaultService = uiState.value.place?.services?.firstOrNull()?.name.orEmpty()
        bookingFormFlow.value = BookingFormState(selectedServiceName = defaultService)
    }

    fun onSubmitBooking() {
        val currentPlace = uiState.value.place ?: return
        val form = uiState.value.bookingForm
        val validation = TravelValidators.validateBooking(
            customerName = form.customerName,
            serviceName = form.selectedServiceName,
            quantityText = form.quantityText,
            travelDateText = form.travelDateText,
            note = form.note,
            today = todayProvider()
        )

        if (!validation.isValid) {
            bookingFormFlow.update {
                it.copy(
                    customerNameError = validation.customerNameError,
                    serviceError = validation.serviceError,
                    quantityError = validation.quantityError,
                    dateError = validation.dateError,
                    noteError = validation.noteError
                )
            }
            return
        }

        val now = clockProvider()
        val existingBooking = currentPlace.bookings.firstOrNull { it.id == form.editingBookingId }
        val selectedOffering = currentPlace.services.firstOrNull {
            it.name == form.selectedServiceName
        }
        val unitPrice = selectedOffering?.unitPriceVnd ?: existingBooking?.unitPriceVnd ?: 0L
        val booking = Booking(
            id = existingBooking?.id ?: UUID.randomUUID().toString(),
            placeId = currentPlace.id,
            placeName = currentPlace.name,
            customerName = form.customerName.trim(),
            serviceName = form.selectedServiceName,
            unitPriceVnd = unitPrice,
            quantity = form.quantityText.trim().toInt(),
            travelDate = form.travelDateText.trim(),
            note = form.note.trim(),
            createdAtEpochMillis = existingBooking?.createdAtEpochMillis ?: now,
            updatedAtEpochMillis = now
        )

        viewModelScope.launch {
            repository.upsertBooking(booking)
            val defaultService = currentPlace.services.firstOrNull()?.name.orEmpty()
            bookingFormFlow.value = BookingFormState(selectedServiceName = defaultService)
            _snackbarMessages.send(
                if (existingBooking == null) {
                    "Đã xác nhận đặt dịch vụ thành công!"
                } else {
                    "Đã cập nhật đơn đặt dịch vụ!"
                }
            )
        }
    }

    // --- Quản lý Form Đánh Giá (Review CRUD) ---

    fun onReviewAuthorChange(value: String) {
        reviewFormFlow.update { it.copy(author = value, authorError = null) }
    }

    fun onReviewRatingChange(rating: Int) {
        reviewFormFlow.update { it.copy(rating = rating, ratingError = null) }
    }

    fun onReviewCommentChange(value: String) {
        reviewFormFlow.update { it.copy(comment = value, commentError = null) }
    }

    fun onStartEditReview(review: Review) {
        reviewFormFlow.value = ReviewFormState(
            editingReviewId = review.id,
            author = review.author,
            rating = review.rating,
            comment = review.comment
        )
    }

    fun onCancelEditReview() {
        reviewFormFlow.value = ReviewFormState()
    }

    fun onSubmitReview() {
        val currentPlace = uiState.value.place ?: return
        val form = reviewFormFlow.value
        val validation = TravelValidators.validateReview(
            author = form.author,
            rating = form.rating,
            comment = form.comment
        )

        if (!validation.isValid) {
            reviewFormFlow.update {
                it.copy(
                    authorError = validation.authorError,
                    ratingError = validation.ratingError,
                    commentError = validation.commentError
                )
            }
            return
        }

        val now = clockProvider()
        val existingReview = currentPlace.reviews.firstOrNull { it.id == form.editingReviewId }
        val review = Review(
            id = existingReview?.id ?: UUID.randomUUID().toString(),
            placeId = currentPlace.id,
            author = form.author.trim(),
            rating = form.rating,
            comment = form.comment.trim(),
            createdAtEpochMillis = existingReview?.createdAtEpochMillis ?: now,
            updatedAtEpochMillis = now
        )

        viewModelScope.launch {
            repository.upsertReview(review)
            reviewFormFlow.value = ReviewFormState()
            _snackbarMessages.send(
                if (existingReview == null) {
                    "Cảm ơn bạn đã gửi đánh giá trải nghiệm!"
                } else {
                    "Đã cập nhật đánh giá của bạn!"
                }
            )
        }
    }

    // --- Xác nhận Xóa an toàn (Safe Delete Dialog) ---

    fun onRequestDeleteBooking(booking: Booking) {
        pendingDeleteFlow.value = PendingDeleteTarget.BookingItem(
            id = booking.id,
            serviceName = booking.serviceName
        )
    }

    fun onRequestDeleteReview(review: Review) {
        pendingDeleteFlow.value = PendingDeleteTarget.ReviewItem(
            id = review.id,
            author = review.author
        )
    }

    fun onDismissDeleteDialog() {
        pendingDeleteFlow.value = null
    }

    fun onConfirmDelete() {
        val target = pendingDeleteFlow.value ?: return
        pendingDeleteFlow.value = null

        viewModelScope.launch {
            when (target) {
                is PendingDeleteTarget.BookingItem -> {
                    if (bookingFormFlow.value.editingBookingId == target.id) {
                        onCancelEditBooking()
                    }
                    repository.deleteBooking(target.id)
                    _snackbarMessages.send("Đã hủy đơn đặt dịch vụ")
                }
                is PendingDeleteTarget.ReviewItem -> {
                    if (reviewFormFlow.value.editingReviewId == target.id) {
                        onCancelEditReview()
                    }
                    repository.deleteReview(target.id)
                    _snackbarMessages.send("Đã xóa đánh giá")
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            placeId: String,
            repository: TravelRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PlaceDetailViewModel(
                    placeId = placeId,
                    repository = repository
                ) as T
            }
        }
    }
}
