package com.example.baitap2.ui.home

import androidx.compose.runtime.Immutable
import com.example.baitap2.domain.model.Place
import com.example.baitap2.domain.model.Region
import com.example.baitap2.domain.model.SortOption

@Immutable
data class HomeUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedRegion: Region = Region.ALL,
    val onlyFavorites: Boolean = false,
    val sortOption: SortOption = SortOption.RATING_DESC,
    val displayedPlaces: List<Place> = emptyList(),
    val totalPlacesCount: Int = 0,
    val favoriteCount: Int = 0,
    val totalBookingsCount: Int = 0
)
