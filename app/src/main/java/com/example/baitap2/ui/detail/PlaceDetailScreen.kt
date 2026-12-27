package com.example.baitap2.ui.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.baitap2.domain.model.Booking
import com.example.baitap2.domain.model.Place
import com.example.baitap2.domain.model.Review
import com.example.baitap2.domain.util.DisplayFormatters
import com.example.baitap2.ui.components.EmptyStateView
import com.example.baitap2.ui.components.InteractiveRatingSelector
import com.example.baitap2.ui.components.TravelIcons
import com.example.baitap2.ui.theme.StarGold
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceDetailScreen(
    uiState: PlaceDetailUiState,
    snackbarMessages: Flow<String>,
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onServiceSelected: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onIncrementQuantity: () -> Unit,
    onDecrementQuantity: () -> Unit,
    onTravelDateChange: (String) -> Unit,
    onOpenDatePicker: () -> Unit,
    onDismissDatePicker: () -> Unit,
    onDatePickedFromMillis: (Long) -> Unit,
    onNoteChange: (String) -> Unit,
    onStartEditBooking: (Booking) -> Unit,
    onCancelEditBooking: () -> Unit,
    onSubmitBooking: () -> Unit,
    onRequestDeleteBooking: (Booking) -> Unit,
    onReviewAuthorChange: (String) -> Unit,
    onReviewRatingChange: (Int) -> Unit,
    onReviewCommentChange: (String) -> Unit,
    onStartEditReview: (Review) -> Unit,
    onCancelEditReview: () -> Unit,
    onSubmitReview: () -> Unit,
    onRequestDeleteReview: (Review) -> Unit,
    onDismissDeleteDialog: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val place = uiState.place

    LaunchedEffect(snackbarMessages) {
        snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (uiState.isDatePickerVisible) {
        val todayStartUtcMillis = remember {
            LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = todayStartUtcMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= todayStartUtcMillis
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = onDismissDatePicker,
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            onDatePickedFromMillis(selectedMillis)
                        } else {
                            onDismissDatePicker()
                        }
                    }
                ) {
                    Text("Chọn ngày")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDatePicker) {
                    Text("Đóng")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    uiState.pendingDeleteTarget?.let { target ->
        val message = when (target) {
            is PendingDeleteTarget.BookingItem ->
                "Bạn có chắc chắn muốn hủy đơn đặt \"${target.serviceName}\" không?"
            is PendingDeleteTarget.ReviewItem ->
                "Bạn có chắc chắn muốn xóa đánh giá của \"${target.author}\" không?"
        }
        AlertDialog(
            onDismissRequest = onDismissDeleteDialog,
            title = { Text("Xác nhận xóa") },
            text = { Text(message) },
            confirmButton = {
                Button(
                    onClick = onConfirmDelete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Xóa")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onDismissDeleteDialog) {
                    Text("Giữ lại")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = place?.name ?: "Chi tiết điểm đến",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = TravelIcons.ArrowBack,
                            contentDescription = "Quay lại danh sách"
                        )
                    }
                },
                actions = {
                    if (place != null) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (place.isFavorite) {
                                    TravelIcons.FavoriteFilled
                                } else {
                                    TravelIcons.FavoriteBorder
                                },
                                contentDescription = "Lưu yêu thích",
                                tint = if (place.isFavorite) {
                                    Color(0xFFFB7185)
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (place == null) {
            EmptyStateView(
                icon = TravelIcons.Compass,
                title = "Không tìm thấy thông tin điểm đến",
                subtitle = "Vui lòng quay lại trang khám phá và chọn lại địa điểm.",
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item(key = "hero", contentType = "hero") {
                PlaceHeroOverviewCard(place = place)
            }

            item(key = "itinerary", contentType = "info_card") {
                ItineraryAndTipsSection(place = place)
            }

            item(key = "booking_form", contentType = "booking_form") {
                BookingFormCard(
                    place = place,
                    form = uiState.bookingForm,
                    onCustomerNameChange = onCustomerNameChange,
                    onServiceSelected = onServiceSelected,
                    onQuantityChange = onQuantityChange,
                    onIncrementQuantity = onIncrementQuantity,
                    onDecrementQuantity = onDecrementQuantity,
                    onTravelDateChange = onTravelDateChange,
                    onOpenDatePicker = onOpenDatePicker,
                    onNoteChange = onNoteChange,
                    onCancelEditBooking = onCancelEditBooking,
                    onSubmitBooking = onSubmitBooking
                )
            }

            if (place.bookings.isNotEmpty()) {
                item(key = "bookings_header", contentType = "section_header") {
                    Text(
                        text = "Đơn dịch vụ đã đặt tại đây (${place.bookings.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                items(
                    items = place.bookings,
                    key = { "booking_${it.id}" },
                    contentType = { "booking_item" }
                ) { booking ->
                    BookingItemCard(
                        booking = booking,
                        onEdit = { onStartEditBooking(booking) },
                        onDelete = { onRequestDeleteBooking(booking) }
                    )
                }
            }

            item(key = "review_form", contentType = "review_form") {
                ReviewFormCard(
                    form = uiState.reviewForm,
                    onAuthorChange = onReviewAuthorChange,
                    onRatingChange = onReviewRatingChange,
                    onCommentChange = onReviewCommentChange,
                    onCancelEditReview = onCancelEditReview,
                    onSubmitReview = onSubmitReview
                )
            }

            item(key = "reviews_header", contentType = "section_header") {
                Text(
                    text = "Đánh giá từ du khách (${place.reviews.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (place.reviews.isEmpty()) {
                item(key = "reviews_empty", contentType = "empty_state") {
                    EmptyStateView(
                        icon = TravelIcons.Star,
                        title = "Chưa có đánh giá nào",
                        subtitle = "Hãy là người đầu tiên chia sẻ trải nghiệm của bạn tại ${place.name}!"
                    )
                }
            } else {
                items(
                    items = place.reviews,
                    key = { "review_${it.id}" },
                    contentType = { "review_item" }
                ) { review ->
                    ReviewItemCard(
                        review = review,
                        onEdit = { onStartEditReview(review) },
                        onDelete = { onRequestDeleteReview(review) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaceHeroOverviewCard(place: Place) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Image(
                painter = painterResource(id = place.imageResId),
                contentDescription = place.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = TravelIcons.Star,
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f", place.displayRating),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = TravelIcons.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${place.address} (${place.region.displayName})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Thời điểm lý tưởng: ${place.bestSeason}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = place.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ItineraryAndTipsSection(place: Place) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = TravelIcons.Compass,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Lộ trình tham quan gợi ý",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                place.itinerary.forEachIndexed { idx, step ->
                    Text(
                        text = "${idx + 1}. $step",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 3.dp)
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = TravelIcons.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Kinh nghiệm & Bí kíp bỏ túi",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                place.tips.forEach { tip ->
                    Text(
                        text = "• $tip",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingFormCard(
    place: Place,
    form: BookingFormState,
    onCustomerNameChange: (String) -> Unit,
    onServiceSelected: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onIncrementQuantity: () -> Unit,
    onDecrementQuantity: () -> Unit,
    onTravelDateChange: (String) -> Unit,
    onOpenDatePicker: () -> Unit,
    onNoteChange: (String) -> Unit,
    onCancelEditBooking: () -> Unit,
    onSubmitBooking: () -> Unit
) {
    val selectedOffering = place.services.firstOrNull { it.name == form.selectedServiceName }
    val parsedQty = (form.quantityText.toIntOrNull() ?: 1).coerceAtLeast(1)
    val estimatedTotal = (selectedOffering?.unitPriceVnd ?: 0L) * parsedQty

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = TravelIcons.Ticket,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (form.isEditing) {
                        "Chỉnh sửa đơn đặt dịch vụ"
                    } else {
                        "Đặt dịch vụ trải nghiệm"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = form.customerName,
                onValueChange = onCustomerNameChange,
                label = { Text("Họ và tên người đặt") },
                isError = form.customerNameError != null,
                supportingText = form.customerNameError?.let { err -> { Text(err) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Chọn gói dịch vụ:",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))

            place.services.forEach { offering ->
                val isSelected = form.selectedServiceName == offering.name
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onServiceSelected(offering.name) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onServiceSelected(offering.name) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = offering.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${DisplayFormatters.formatVnd(offering.unitPriceVnd)} / ${offering.unitLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = form.quantityText,
                        onValueChange = onQuantityChange,
                        label = { Text("Số lượng") },
                        isError = form.quantityError != null,
                        supportingText = form.quantityError?.let { err -> { Text(err) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FilledTonalIconButton(
                                    onClick = onDecrementQuantity,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = TravelIcons.Remove,
                                        contentDescription = "Giảm số lượng",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(2.dp))
                                FilledTonalIconButton(
                                    onClick = onIncrementQuantity,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = TravelIcons.Add,
                                        contentDescription = "Tăng số lượng",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(modifier = Modifier.weight(1.25f)) {
                    OutlinedTextField(
                        value = form.travelDateText,
                        onValueChange = onTravelDateChange,
                        label = { Text("Ngày đi (DD/MM/YYYY)") },
                        isError = form.dateError != null,
                        supportingText = form.dateError?.let { err -> { Text(err) } },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(onClick = onOpenDatePicker) {
                                Icon(
                                    imageVector = TravelIcons.Calendar,
                                    contentDescription = "Mở lịch chọn ngày",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = form.note,
                onValueChange = onNoteChange,
                label = { Text("Ghi chú yêu cầu thêm (tùy chọn)") },
                isError = form.noteError != null,
                supportingText = form.noteError?.let { err -> { Text(err) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (estimatedTotal > 0L) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tạm tính ($parsedQty ${selectedOffering?.unitLabel ?: "khách"}):",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = DisplayFormatters.formatVnd(estimatedTotal),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onSubmitBooking,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (form.isEditing) "Lưu cập nhật" else "Xác nhận đặt ngay",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (form.isEditing) {
                    OutlinedButton(
                        onClick = onCancelEditBooking,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Hủy sửa")
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingItemCard(
    booking: Booking,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.customerName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f)
                )
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = TravelIcons.Edit,
                            contentDescription = "Chỉnh sửa đơn đặt",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = TravelIcons.Delete,
                            contentDescription = "Hủy đơn đặt",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text(
                text = booking.serviceName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Ngày khởi hành: ${booking.travelDate} • Số lượng: ${booking.quantity}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (booking.totalPriceVnd > 0L) {
                Text(
                    text = "Tổng chi phí: ${DisplayFormatters.formatVnd(booking.totalPriceVnd)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            if (booking.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Ghi chú: ${booking.note}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ReviewFormCard(
    form: ReviewFormState,
    onAuthorChange: (String) -> Unit,
    onRatingChange: (Int) -> Unit,
    onCommentChange: (String) -> Unit,
    onCancelEditReview: () -> Unit,
    onSubmitReview: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (form.isEditing) {
                    "Chỉnh sửa đánh giá của bạn"
                } else {
                    "Viết đánh giá trải nghiệm"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(6.dp))

            InteractiveRatingSelector(
                rating = form.rating,
                onRatingChanged = onRatingChange,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.author,
                onValueChange = onAuthorChange,
                label = { Text("Tên hiển thị của bạn") },
                isError = form.authorError != null,
                supportingText = form.authorError?.let { err -> { Text(err) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = form.comment,
                onValueChange = onCommentChange,
                label = { Text("Chia sẻ cảm nhận thực tế về cảnh quan, dịch vụ...") },
                isError = form.commentError != null,
                supportingText = form.commentError?.let { err -> { Text(err) } },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onSubmitReview,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (form.isEditing) "Lưu đánh giá" else "Gửi đánh giá",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (form.isEditing) {
                    OutlinedButton(
                        onClick = onCancelEditReview,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Hủy")
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewItemCard(
    review: Review,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = review.author,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = DisplayFormatters.formatEpochDate(review.createdAtEpochMillis),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = TravelIcons.Star,
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${review.rating}/5",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = TravelIcons.Edit,
                            contentDescription = "Chỉnh sửa đánh giá",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = TravelIcons.Delete,
                            contentDescription = "Xóa đánh giá",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = review.comment,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
