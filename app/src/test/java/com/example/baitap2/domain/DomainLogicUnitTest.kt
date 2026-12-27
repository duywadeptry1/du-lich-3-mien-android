package com.example.baitap2.domain

import com.example.baitap2.data.local.seed.PlaceCatalogDataSource
import com.example.baitap2.domain.model.Booking
import com.example.baitap2.domain.model.Review
import com.example.baitap2.domain.util.VietnameseTextNormalizer
import com.example.baitap2.domain.validation.TravelValidators
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainLogicUnitTest {

    private val referenceToday = LocalDate.of(2026, 12, 27)

    @Test
    fun `normalize strips Vietnamese diacritics and special letter d`() {
        val normalized = VietnameseTextNormalizer.normalize("  Đà Nẵng & Chợ nổi Cái Răng  ")
        assertEquals("da nang & cho noi cai rang", normalized)
    }

    @Test
    fun `matchesQuery supports unaccented multi-token search`() {
        val target = "Phố cổ Hội An Quảng Nam Miền Trung"
        assertTrue(VietnameseTextNormalizer.matchesQuery(target, "hoi an"))
        assertTrue(VietnameseTextNormalizer.matchesQuery(target, "quang trung"))
        assertFalse(VietnameseTextNormalizer.matchesQuery(target, "phu quoc"))
    }

    @Test
    fun `validateBooking accepts valid future booking and rejects invalid inputs`() {
        val valid = TravelValidators.validateBooking(
            customerName = "Nguyễn Văn A",
            serviceName = "Vé du thuyền",
            quantityText = "4",
            travelDateText = "15/01/2027",
            note = "Ngồi tầng 2",
            today = referenceToday
        )
        assertTrue(valid.isValid)

        val pastDate = TravelValidators.validateBooking(
            customerName = "Nguyễn Văn A",
            serviceName = "Vé du thuyền",
            quantityText = "2",
            travelDateText = "20/12/2026",
            note = "",
            today = referenceToday
        )
        assertFalse(pastDate.isValid)
        assertNotNull(pastDate.dateError)

        val impossibleCalendarDate = TravelValidators.validateBooking(
            customerName = "Nguyễn Văn A",
            serviceName = "Vé du thuyền",
            quantityText = "0",
            travelDateText = "31/02/2027",
            note = "",
            today = referenceToday
        )
        assertFalse(impossibleCalendarDate.isValid)
        assertNotNull(impossibleCalendarDate.quantityError)
        assertNotNull(impossibleCalendarDate.dateError)
    }

    @Test
    fun `validateReview enforces author length rating bounds and comment length`() {
        val valid = TravelValidators.validateReview(
            author = "Minh Anh",
            rating = 5,
            comment = "Phong cảnh tuyệt đẹp và dịch vụ rất chu đáo!"
        )
        assertTrue(valid.isValid)

        val invalid = TravelValidators.validateReview(
            author = "A",
            rating = 6,
            comment = "Ngắn"
        )
        assertFalse(invalid.isValid)
        assertNotNull(invalid.authorError)
        assertNotNull(invalid.ratingError)
        assertNotNull(invalid.commentError)
    }

    @Test
    fun `place displayRating dynamically recalculates when reviews change`() {
        val basePlace = PlaceCatalogDataSource.catalogPlaces.first() // baseRating = 4.9f
        assertEquals(4.9f, basePlace.displayRating, 0.01f)

        val withLowReviews = basePlace.copy(
            reviews = listOf(
                Review("r1", basePlace.id, "User 1", 1, "Chưa hài lòng lắm", 1000L),
                Review("r2", basePlace.id, "User 2", 2, "Cần cải thiện thêm", 2000L)
            )
        )
        // Weighted: (4.9 * 2 + 1 + 2) / (2 + 2) = 12.8 / 4 = 3.2
        assertEquals(3.2f, withLowReviews.displayRating, 0.01f)
    }

    @Test
    fun `booking totalPriceVnd multiplies unit price by quantity accurately`() {
        val booking = Booking(
            id = "b1",
            placeId = "1",
            placeName = "Vịnh Hạ Long",
            customerName = "Trần B",
            serviceName = "Vé du thuyền",
            unitPriceVnd = 650_000L,
            quantity = 3,
            travelDate = "10/02/2027",
            note = "",
            createdAtEpochMillis = 1000L
        )
        assertEquals(1_950_000L, booking.totalPriceVnd)
    }
}
