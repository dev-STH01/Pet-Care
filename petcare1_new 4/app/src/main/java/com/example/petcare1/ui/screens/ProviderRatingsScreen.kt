package com.example.petcare1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.petcare1.model.Rating
import com.example.petcare1.repository.RatingRepository
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch

private val PrimaryColor = Color(0xFFF3AFBD)
private val BackgroundColor = Color(0xFFF5F5F5)
private val CardColor = Color.White
private val StarColor = Color(0xFFFFB300)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderRatingsScreen(
    navController: NavController,
    providerId: String = "current_provider"
) {
    val repository = remember { RatingRepository() }
    var ratings by remember { mutableStateOf<List<Rating>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var averageRating by remember { mutableStateOf(0.0) }
    var totalRatings by remember { mutableStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var selectedFilter by remember { mutableStateOf("All") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val ratingsResult = repository.getAllRatings()
                val avgResult = repository.getAverageRating()

                if (ratingsResult.isSuccess && avgResult.isSuccess) {
                    ratings = ratingsResult.getOrDefault(emptyList())
                    totalRatings = ratings.size
                    averageRating = avgResult.getOrDefault(0.0)
                    isLoading = false
                } else {
                    errorMessage = "Failed to load ratings"
                    isLoading = false
                }
            } catch (e: Exception) {
                errorMessage = e.message
                isLoading = false
            }
        }
    }

    val filteredRatings = remember(ratings, selectedFilter) {
        when (selectedFilter) {
            "5 Stars" -> ratings.filter { it.rating == 5 }
            "4 Stars" -> ratings.filter { it.rating == 4 }
            "3 Stars" -> ratings.filter { it.rating == 3 }
            "1-2 Stars" -> ratings.filter { it.rating <= 2 }
            else -> ratings
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "My Ratings",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            isLoading = true
                            errorMessage = null
                            scope.launch {
                                try {
                                    val ratingsResult = repository.getAllRatings()
                                    val avgResult = repository.getAverageRating()

                                    if (ratingsResult.isSuccess && avgResult.isSuccess) {
                                        ratings = ratingsResult.getOrDefault(emptyList())
                                        totalRatings = ratings.size
                                        averageRating = avgResult.getOrDefault(0.0)
                                        isLoading = false
                                    } else {
                                        errorMessage = "Failed to load ratings"
                                        isLoading = false
                                    }
                                } catch (e: Exception) {
                                    errorMessage = e.message
                                    isLoading = false
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Filled.Refresh, "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryColor,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundColor)
                .padding(paddingValues)
        ) {
            when {
                isLoading -> LoadingState()
                errorMessage != null -> ErrorState(
                    errorMessage = errorMessage ?: "Unknown error",
                    onRetry = {
                        isLoading = true
                        errorMessage = null
                        scope.launch {
                            try {
                                val ratingsResult = repository.getAllRatings()
                                val avgResult = repository.getAverageRating()

                                if (ratingsResult.isSuccess && avgResult.isSuccess) {
                                    ratings = ratingsResult.getOrDefault(emptyList())
                                    totalRatings = ratings.size
                                    averageRating = avgResult.getOrDefault(0.0)
                                    isLoading = false
                                }
                            } catch (e: Exception) {
                                errorMessage = e.message
                                isLoading = false
                            }
                        }
                    }
                )
                ratings.isEmpty() -> EmptyRatingsState()
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            StatisticsCard(
                                averageRating = averageRating,
                                totalRatings = totalRatings,
                                ratings = ratings
                            )
                        }

                        item {
                            RatingFilters(
                                selectedFilter = selectedFilter,
                                onFilterSelected = { selectedFilter = it },
                                ratings = ratings
                            )
                        }

                        item {
                            Text(
                                text = "Recent Reviews (${filteredRatings.size})",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        items(filteredRatings) { rating ->
                            ProviderRatingCard(rating = rating)
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatisticsCard(
    averageRating: Double,
    totalRatings: Int,
    ratings: List<Rating>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = String.format("%.1f", averageRating),
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryColor
            )

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(5) { index ->
                    Icon(
                        imageVector = if (index < averageRating.toInt())
                            Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = null,
                        tint = StarColor,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Based on $totalRatings reviews",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(20.dp))

            HorizontalDivider(
                thickness = 1.dp,
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(16.dp))

            RatingDistribution(ratings = ratings)
        }
    }
}

@Composable
fun RatingDistribution(ratings: List<Rating>) {
    val ratingCounts = (1..5).reversed().map { star ->
        star to ratings.count { it.rating == star }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ratingCounts.forEach { (star, count) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "$star★",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.width(30.dp)
                )

                val progress = if (ratings.isNotEmpty()) {
                    count.toFloat() / ratings.size.toFloat()
                } else {
                    0f
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = StarColor,
                    trackColor = Color(0xFFEEEEEE)
                )

                Text(
                    text = "$count",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.width(30.dp),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
fun RatingFilters(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    ratings: List<Rating>
) {
    val filters = listOf(
        "All" to ratings.size,
        "5 Stars" to ratings.count { it.rating == 5 },
        "4 Stars" to ratings.count { it.rating == 4 },
        "3 Stars" to ratings.count { it.rating == 3 },
        "1-2 Stars" to ratings.count { it.rating <= 2 }
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filters.forEach { (filter, count) ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onFilterSelected(filter) },
                label = {
                    Text(
                        "$filter ($count)",
                        fontSize = 13.sp
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = PrimaryColor,
                    selectedLabelColor = Color.White,
                    containerColor = Color.White,
                    labelColor = Color.Black
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedFilter == filter,
                    borderColor = PrimaryColor,
                    selectedBorderColor = PrimaryColor
                )
            )
        }
    }
}

@Composable
fun ProviderRatingCard(rating: Rating) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PrimaryColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        val initial = rating.userName.firstOrNull()?.toString()?.uppercase() ?: "?"
                        Text(
                            text = initial,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryColor
                        )
                    }

                    Column {
                        Text(
                            text = if (rating.userName.isEmpty()) "Anonymous" else rating.userName,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = formatTimestamp(rating.timestamp?.toDate()),
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(rating.rating) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = StarColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (rating.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rating.tags.forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFE3F2FD)
                        ) {
                            Text(
                                text = tag,
                                fontSize = 12.sp,
                                color = Color(0xFF1976D2),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (rating.reviewText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = rating.reviewText,
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun LoadingState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = PrimaryColor)
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Loading your ratings...",
            color = Color.Gray
        )
    }
}

@Composable
fun ErrorState(errorMessage: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.ErrorOutline,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color.Red
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Oops! Something went wrong",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = errorMessage,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
        ) {
            Icon(Icons.Filled.Refresh, "Retry")
            Spacer(Modifier.width(8.dp))
            Text("Try Again")
        }
    }
}

@Composable
fun EmptyRatingsState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.StarOutline,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = Color.Gray
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "No ratings yet",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "You'll see customer ratings here\nonce they start reviewing your services",
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
    }
}

private fun formatTimestamp(date: Date?): String {
    return if (date != null) {
        val now = Date()
        val diff = now.time - date.time
        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24

        when {
            days > 7 -> SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(date)
            days > 0 -> "$days day${if (days > 1) "s" else ""} ago"
            hours > 0 -> "$hours hour${if (hours > 1) "s" else ""} ago"
            minutes > 0 -> "$minutes min${if (minutes > 1) "s" else ""} ago"
            else -> "Just now"
        }
    } else {
        "Unknown date"
    }
}