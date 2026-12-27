package com.example.baitap2.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.baitap2.domain.model.Place
import com.example.baitap2.domain.model.Region
import com.example.baitap2.domain.model.SortOption
import com.example.baitap2.domain.repository.TravelRepository
import com.example.baitap2.domain.util.VietnameseTextNormalizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private data class FilterCriteria(
    val searchQuery: String = "",
    val selectedRegion: Region = Region.ALL,
    val onlyFavorites: Boolean = false,
    val sortOption: SortOption = SortOption.RATING_DESC
)

/**
 * ViewModel màn hình Khám phá tuân thủ Unidirectional Data Flow (UDF).
 * Xử lý tìm kiếm tiếng Việt không dấu, lọc vùng miền, lọc yêu thích và sắp xếp qua Reactive Flow.
 */
class HomeViewModel(
    private val repository: TravelRepository
) : ViewModel() {

    private val criteriaFlow = MutableStateFlow(FilterCriteria())

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeAllPlaces(),
        criteriaFlow
    ) { allPlaces, criteria ->
        val filtered = allPlaces.filter { place ->
            val matchesRegion = criteria.selectedRegion == Region.ALL ||
                place.region == criteria.selectedRegion
            val matchesFavorite = !criteria.onlyFavorites || place.isFavorite
            val searchableText = "${place.name} ${place.address} ${place.region.displayName} ${place.description}"
            val matchesQuery = VietnameseTextNormalizer.matchesQuery(
                target = searchableText,
                query = criteria.searchQuery
            )
            matchesRegion && matchesFavorite && matchesQuery
        }

        val sorted = sortPlaces(filtered, criteria.sortOption)

        HomeUiState(
            isLoading = false,
            searchQuery = criteria.searchQuery,
            selectedRegion = criteria.selectedRegion,
            onlyFavorites = criteria.onlyFavorites,
            sortOption = criteria.sortOption,
            displayedPlaces = sorted,
            totalPlacesCount = allPlaces.size,
            favoriteCount = allPlaces.count { it.isFavorite },
            totalBookingsCount = allPlaces.sumOf { it.bookings.size }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun onSearchQueryChange(newQuery: String) {
        criteriaFlow.value = criteriaFlow.value.copy(searchQuery = newQuery)
    }

    fun onClearSearch() {
        criteriaFlow.value = criteriaFlow.value.copy(searchQuery = "")
    }

    fun onRegionSelected(region: Region) {
        criteriaFlow.value = criteriaFlow.value.copy(selectedRegion = region)
    }

    fun onToggleOnlyFavorites() {
        criteriaFlow.value = criteriaFlow.value.copy(
            onlyFavorites = !criteriaFlow.value.onlyFavorites
        )
    }

    fun onSortOptionSelected(option: SortOption) {
        criteriaFlow.value = criteriaFlow.value.copy(sortOption = option)
    }

    fun onTogglePlaceFavorite(placeId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(placeId)
        }
    }

    private fun sortPlaces(places: List<Place>, sortOption: SortOption): List<Place> {
        return when (sortOption) {
            SortOption.RATING_DESC -> places.sortedWith(
                compareByDescending<Place> { it.displayRating }
                    .thenByDescending { it.reviewCount }
            )
            SortOption.MOST_REVIEWED -> places.sortedWith(
                compareByDescending<Place> { it.reviewCount }
                    .thenByDescending { it.displayRating }
            )
            SortOption.NAME_ASC -> places.sortedBy {
                VietnameseTextNormalizer.normalize(it.name)
            }
        }
    }

    companion object {
        fun provideFactory(repository: TravelRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(repository) as T
                }
            }
    }
}
