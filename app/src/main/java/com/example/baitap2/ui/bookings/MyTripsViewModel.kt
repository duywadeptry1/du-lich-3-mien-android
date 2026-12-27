package com.example.baitap2.ui.bookings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.baitap2.domain.model.Booking
import com.example.baitap2.domain.model.Place
import com.example.baitap2.domain.repository.TravelRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class MyTripsUiState(
    val bookings: List<Booking> = emptyList(),
    val favoritePlaces: List<Place> = emptyList(),
    val totalEstimatedSpendVnd: Long = 0L
)

class MyTripsViewModel(
    private val repository: TravelRepository
) : ViewModel() {

    val uiState: StateFlow<MyTripsUiState> = combine(
        repository.observeAllBookings(),
        repository.observeAllPlaces()
    ) { allBookings, allPlaces ->
        MyTripsUiState(
            bookings = allBookings,
            favoritePlaces = allPlaces.filter { it.isFavorite },
            totalEstimatedSpendVnd = allBookings.sumOf { it.totalPriceVnd }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MyTripsUiState()
    )

    fun onCancelBooking(bookingId: String) {
        viewModelScope.launch {
            repository.deleteBooking(bookingId)
        }
    }

    fun onRemoveFavorite(placeId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(placeId)
        }
    }

    companion object {
        fun provideFactory(repository: TravelRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MyTripsViewModel(repository) as T
                }
            }
    }
}
