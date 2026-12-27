package com.example.baitap2.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.baitap2.domain.repository.TravelRepository
import com.example.baitap2.ui.bookings.MyTripsScreen
import com.example.baitap2.ui.bookings.MyTripsViewModel
import com.example.baitap2.ui.detail.PlaceDetailScreen
import com.example.baitap2.ui.detail.PlaceDetailViewModel
import com.example.baitap2.ui.home.HomeScreen
import com.example.baitap2.ui.home.HomeViewModel
import kotlinx.serialization.Serializable

/**
 * Định nghĩa các Route điều hướng an toàn kiểu dữ liệu (Type-Safe Navigation Compose)
 * thông qua Kotlinx Serialization, triệt tiêu lỗi sai chuỗi URL và hỗ trợ Back Stack chuẩn Android.
 */
@Serializable
data object HomeRoute

@Serializable
data class PlaceDetailRoute(val placeId: String)

@Serializable
data object MyTripsRoute

@Composable
fun TravelNavGraph(
    repository: TravelRepository,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier
    ) {
        composable<HomeRoute> {
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.provideFactory(repository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            HomeScreen(
                uiState = uiState,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onClearSearch = viewModel::onClearSearch,
                onRegionSelected = viewModel::onRegionSelected,
                onToggleOnlyFavorites = viewModel::onToggleOnlyFavorites,
                onSortOptionSelected = viewModel::onSortOptionSelected,
                onTogglePlaceFavorite = viewModel::onTogglePlaceFavorite,
                onPlaceClick = { placeId ->
                    navController.navigate(PlaceDetailRoute(placeId))
                },
                onNavigateToMyTrips = {
                    navController.navigate(MyTripsRoute)
                }
            )
        }

        composable<PlaceDetailRoute> { backStackEntry ->
            val route: PlaceDetailRoute = backStackEntry.toRoute()
            val viewModel: PlaceDetailViewModel = viewModel(
                factory = PlaceDetailViewModel.provideFactory(
                    placeId = route.placeId,
                    repository = repository
                )
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            PlaceDetailScreen(
                uiState = uiState,
                snackbarMessages = viewModel.snackbarMessages,
                onBackClick = { navController.popBackStack() },
                onToggleFavorite = viewModel::onToggleFavorite,
                onCustomerNameChange = viewModel::onCustomerNameChange,
                onServiceSelected = viewModel::onServiceSelected,
                onQuantityChange = viewModel::onQuantityChange,
                onIncrementQuantity = viewModel::onIncrementQuantity,
                onDecrementQuantity = viewModel::onDecrementQuantity,
                onTravelDateChange = viewModel::onTravelDateChange,
                onOpenDatePicker = viewModel::onOpenDatePicker,
                onDismissDatePicker = viewModel::onDismissDatePicker,
                onDatePickedFromMillis = viewModel::onDatePickedFromMillis,
                onNoteChange = viewModel::onNoteChange,
                onStartEditBooking = viewModel::onStartEditBooking,
                onCancelEditBooking = viewModel::onCancelEditBooking,
                onSubmitBooking = viewModel::onSubmitBooking,
                onRequestDeleteBooking = viewModel::onRequestDeleteBooking,
                onReviewAuthorChange = viewModel::onReviewAuthorChange,
                onReviewRatingChange = viewModel::onReviewRatingChange,
                onReviewCommentChange = viewModel::onReviewCommentChange,
                onStartEditReview = viewModel::onStartEditReview,
                onCancelEditReview = viewModel::onCancelEditReview,
                onSubmitReview = viewModel::onSubmitReview,
                onRequestDeleteReview = viewModel::onRequestDeleteReview,
                onDismissDeleteDialog = viewModel::onDismissDeleteDialog,
                onConfirmDelete = viewModel::onConfirmDelete
            )
        }

        composable<MyTripsRoute> {
            val viewModel: MyTripsViewModel = viewModel(
                factory = MyTripsViewModel.provideFactory(repository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MyTripsScreen(
                uiState = uiState,
                onBackClick = { navController.popBackStack() },
                onOpenPlaceDetail = { placeId ->
                    navController.navigate(PlaceDetailRoute(placeId))
                },
                onCancelBooking = viewModel::onCancelBooking,
                onRemoveFavorite = viewModel::onRemoveFavorite
            )
        }
    }
}
