package com.example.baitap2.domain.validation

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

data class BookingValidationResult(
    val customerNameError: String? = null,
    val serviceError: String? = null,
    val quantityError: String? = null,
    val dateError: String? = null,
    val noteError: String? = null
) {
    val isValid: Boolean
        get() = customerNameError == null &&
            serviceError == null &&
            quantityError == null &&
            dateError == null &&
            noteError == null
}

data class ReviewValidationResult(
    val authorError: String? = null,
    val ratingError: String? = null,
    val commentError: String? = null
) {
    val isValid: Boolean
        get() = authorError == null && ratingError == null && commentError == null
}

/**
 * Bộ kiểm tra quy tắc nghiệp vụ (Business Rule Validator) độc lập hoàn toàn với Android UI,
 * giúp đảm bảo tính toàn vẹn dữ liệu và dễ dàng kiểm thử tự động 100% bằng Unit Test.
 */
object TravelValidators {
    const val MIN_QUANTITY = 1
    const val MAX_QUANTITY = 50
    const val MAX_NOTE_LENGTH = 200
    const val MIN_COMMENT_LENGTH = 6
    const val MAX_COMMENT_LENGTH = 500

    private val strictDateFormatter: DateTimeFormatter = DateTimeFormatter
        .ofPattern("dd/MM/uuuu")
        .withResolverStyle(ResolverStyle.STRICT)

    fun validateBooking(
        customerName: String,
        serviceName: String,
        quantityText: String,
        travelDateText: String,
        note: String,
        today: LocalDate = LocalDate.now()
    ): BookingValidationResult {
        val trimmedName = customerName.trim()
        val nameError = when {
            trimmedName.isEmpty() -> "Vui lòng nhập họ và tên người đặt"
            trimmedName.length < 2 -> "Họ và tên phải có ít nhất 2 ký tự"
            trimmedName.length > 80 -> "Họ và tên không vượt quá 80 ký tự"
            else -> null
        }

        val serviceError = if (serviceName.isBlank()) {
            "Vui lòng chọn một gói dịch vụ"
        } else {
            null
        }

        val parsedQty = quantityText.trim().toIntOrNull()
        val quantityError = when {
            parsedQty == null -> "Số lượng phải là số nguyên hợp lệ"
            parsedQty < MIN_QUANTITY -> "Số lượng tối thiểu là $MIN_QUANTITY"
            parsedQty > MAX_QUANTITY -> "Số lượng đặt trực tuyến tối đa là $MAX_QUANTITY"
            else -> null
        }

        val trimmedDate = travelDateText.trim()
        val dateError = if (trimmedDate.isEmpty()) {
            "Vui lòng chọn ngày khởi hành (DD/MM/YYYY)"
        } else {
            try {
                val parsedDate = LocalDate.parse(trimmedDate, strictDateFormatter)
                if (parsedDate.isBefore(today)) {
                    "Ngày khởi hành không được nằm trong quá khứ"
                } else {
                    null
                }
            } catch (_: DateTimeParseException) {
                "Ngày không hợp lệ (định dạng chuẩn DD/MM/YYYY)"
            }
        }

        val noteError = if (note.trim().length > MAX_NOTE_LENGTH) {
            "Ghi chú không vượt quá $MAX_NOTE_LENGTH ký tự"
        } else {
            null
        }

        return BookingValidationResult(
            customerNameError = nameError,
            serviceError = serviceError,
            quantityError = quantityError,
            dateError = dateError,
            noteError = noteError
        )
    }

    fun validateReview(
        author: String,
        rating: Int,
        comment: String
    ): ReviewValidationResult {
        val trimmedAuthor = author.trim()
        val authorError = when {
            trimmedAuthor.isEmpty() -> "Vui lòng nhập tên của bạn"
            trimmedAuthor.length < 2 -> "Tên hiển thị phải có ít nhất 2 ký tự"
            trimmedAuthor.length > 60 -> "Tên hiển thị không vượt quá 60 ký tự"
            else -> null
        }

        val ratingError = if (rating !in 1..5) {
            "Số sao đánh giá phải từ 1 đến 5"
        } else {
            null
        }

        val trimmedComment = comment.trim()
        val commentError = when {
            trimmedComment.isEmpty() -> "Vui lòng nhập cảm nhận trải nghiệm"
            trimmedComment.length < MIN_COMMENT_LENGTH ->
                "Nội dung đánh giá cần ít nhất $MIN_COMMENT_LENGTH ký tự"
            trimmedComment.length > MAX_COMMENT_LENGTH ->
                "Nội dung đánh giá không vượt quá $MAX_COMMENT_LENGTH ký tự"
            else -> null
        }

        return ReviewValidationResult(
            authorError = authorError,
            ratingError = ratingError,
            commentError = commentError
        )
    }
}
