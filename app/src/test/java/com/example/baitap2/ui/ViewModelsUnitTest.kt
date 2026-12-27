package com.example.baitap2.ui

import com.example.baitap2.domain.model.Region
import com.example.baitap2.domain.model.SortOption
import com.example.baitap2.testutil.FakeTravelRepository
import com.example.baitap2.testutil.MainDispatcherRule
import com.example.baitap2.ui.bookings.MyTripsViewModel
import com.example.baitap2.ui.detail.PlaceDetailViewModel
import com.example.baitap2.ui.home.HomeViewModel
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsUnitTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `HomeViewModel filters by region unaccented search favorite and sorts correctly`() = runTest {
        val repository = FakeTravelRepository()
        val viewModel = HomeViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(6, viewModel.uiState.value.displayedPlaces.size)

        // Lọc Miền Trung -> Hội An & Đà Nẵng
        viewModel.onRegionSelected(Region.CENTRAL)
        assertEquals(2, viewModel.uiState.value.displayedPlaces.size)

        // Tìm kiếm tiếng Việt không dấu "cau vang"
        viewModel.onSearchQueryChange("cau vang")
        assertEquals(1, viewModel.uiState.value.displayedPlaces.size)
        assertEquals("Đà Nẵng & Cầu Vàng", viewModel.uiState.value.displayedPlaces.first().name)

        // Xóa tìm kiếm & bật lọc Yêu thích
        viewModel.onClearSearch()
        viewModel.onRegionSelected(Region.ALL)
        viewModel.onTogglePlaceFavorite("5") // Phú Quốc
        viewModel.onToggleOnlyFavorites()
        assertEquals(1, viewModel.uiState.value.displayedPlaces.size)
        assertEquals("5", viewModel.uiState.value.displayedPlaces.first().id)

        // Tắt lọc yêu thích & sắp xếp theo Tên A-Z
        viewModel.onToggleOnlyFavorites()
        viewModel.onSortOptionSelected(SortOption.NAME_ASC)
        assertEquals("Chợ nổi Cái Răng", viewModel.uiState.value.displayedPlaces.first().name)
    }

    @Test
    fun `PlaceDetailViewModel executes full Booking and Review CRUD with safe confirmation`() = runTest {
        val repository = FakeTravelRepository()
        val fixedToday = LocalDate.of(2026, 12, 27)
        val viewModel = PlaceDetailViewModel(
            placeId = "1",
            repository = repository,
            clockProvider = { 1_700_000_000_000L },
            todayProvider = { fixedToday }
        )

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        // 1. Thử đặt dịch vụ rỗng -> báo lỗi validation, không lưu DB
        viewModel.onSubmitBooking()
        assertNotNull(viewModel.uiState.value.bookingForm.customerNameError)
        assertEquals(0, viewModel.uiState.value.place?.bookings?.size)

        // 2. Điền thông tin hợp lệ -> Tạo Booking thành công
        viewModel.onCustomerNameChange("Lê Hoàng Long")
        viewModel.onIncrementQuantity() // 1 -> 2
        viewModel.onTravelDateChange("15/02/2027")
        viewModel.onNoteChange("Cần ghế trẻ em")
        viewModel.onSubmitBooking()

        val createdBookings = viewModel.uiState.value.place?.bookings.orEmpty()
        assertEquals(1, createdBookings.size)
        assertEquals("Lê Hoàng Long", createdBookings.first().customerName)
        assertEquals(2, createdBookings.first().quantity)
        assertTrue(createdBookings.first().totalPriceVnd > 0L)

        // 3. Chỉnh sửa Booking (Update)
        viewModel.onStartEditBooking(createdBookings.first())
        assertTrue(viewModel.uiState.value.bookingForm.isEditing)
        viewModel.onCustomerNameChange("Lê Hoàng Long (VIP)")
        viewModel.onSubmitBooking()
        assertFalse(viewModel.uiState.value.bookingForm.isEditing)
        assertEquals(
            "Lê Hoàng Long (VIP)",
            viewModel.uiState.value.place?.bookings?.first()?.customerName
        )

        // 4. Yêu cầu xóa Booking -> Hiện hộp thoại xác nhận -> Xác nhận xóa
        val updatedBooking = viewModel.uiState.value.place!!.bookings.first()
        viewModel.onRequestDeleteBooking(updatedBooking)
        assertNotNull(viewModel.uiState.value.pendingDeleteTarget)
        viewModel.onConfirmDelete()
        assertNull(viewModel.uiState.value.pendingDeleteTarget)
        assertEquals(0, viewModel.uiState.value.place?.bookings?.size)

        // 5. Thêm Review -> Cập nhật điểm đánh giá động
        viewModel.onReviewAuthorChange("Phạm Thanh Thảo")
        viewModel.onReviewRatingChange(2)
        viewModel.onReviewCommentChange("Đông khách cuối tuần nên chờ tàu hơi lâu.")
        viewModel.onSubmitReview()

        val reviews = viewModel.uiState.value.place?.reviews.orEmpty()
        assertEquals(1, reviews.size)
        assertTrue(viewModel.uiState.value.place!!.displayRating < 4.9f)
    }

    @Test
    fun `MyTripsViewModel aggregates bookings total spend and favorite places across regions`() = runTest {
        val repository = FakeTravelRepository()
        val detailVm = PlaceDetailViewModel(
            placeId = "3", // Hội An
            repository = repository,
            clockProvider = { 1_700_000_000_000L },
            todayProvider = { LocalDate.of(2026, 12, 27) }
        )
        val tripsVm = MyTripsViewModel(repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            detailVm.uiState.collect()
        }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            tripsVm.uiState.collect()
        }

        detailVm.onToggleFavorite()
        detailVm.onCustomerNameChange("Nguyễn Thu Thủy")
        detailVm.onQuantityChange("2")
        detailVm.onTravelDateChange("20/03/2027")
        detailVm.onSubmitBooking()

        assertEquals(1, tripsVm.uiState.value.favoritePlaces.size)
        assertEquals(1, tripsVm.uiState.value.bookings.size)
        assertTrue(tripsVm.uiState.value.totalEstimatedSpendVnd > 0L)

        tripsVm.onCancelBooking(tripsVm.uiState.value.bookings.first().id)
        assertEquals(0, tripsVm.uiState.value.bookings.size)
        assertEquals(0L, tripsVm.uiState.value.totalEstimatedSpendVnd)
    }
}
