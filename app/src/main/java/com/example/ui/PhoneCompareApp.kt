package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.R
import com.example.data.models.PhoneEntity
import com.example.data.models.UserReviewEntity
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneCompareApp(
    viewModel: PhoneViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val compareIds by viewModel.selectedComparePhoneIds.collectAsStateWithLifecycle()
    val selectedPhone by viewModel.selectedPhone.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Compare,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Phone Compare",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                actions = {
                    if (compareIds.isNotEmpty()) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .clickable { viewModel.currentTab.value = 1 }
                        ) {
                            Text(
                                "Comparing ${compareIds.size}/3",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = {
                        viewModel.currentTab.value = 0
                        viewModel.clearSelectedPhone()
                    },
                    icon = { Icon(Icons.Outlined.PhoneAndroid, "Browse") },
                    label = { Text("Phones") }
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { viewModel.currentTab.value = 1 },
                    icon = {
                        BadgedBox(badge = {
                            if (compareIds.isNotEmpty()) {
                                Badge { Text(compareIds.size.toString()) }
                            }
                        }) {
                            Icon(Icons.Outlined.CompareArrows, "Compare")
                        }
                    },
                    label = { Text("Compare") }
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { viewModel.currentTab.value = 2 },
                    icon = { Icon(Icons.Outlined.Leaderboard, "Leaderboard") },
                    label = { Text("Ranks") }
                )
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { viewModel.currentTab.value = 3 },
                    icon = { Icon(Icons.Outlined.AddCircleOutline, "Add") },
                    label = { Text("Add Phone") }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                        )
                    )
                )
        ) {
            when (currentTab) {
                0 -> {
                    if (selectedPhone != null) {
                        PhoneDetailsScreen(viewModel = viewModel)
                    } else {
                        BrowseScreen(viewModel = viewModel)
                    }
                }
                1 -> CompareScreen(viewModel = viewModel)
                2 -> LeaderboardScreen(viewModel = viewModel)
                3 -> AddPhoneScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun BrowseScreen(viewModel: PhoneViewModel) {
    val phones by viewModel.phonesListState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val sortBy by viewModel.sortBy.collectAsStateWithLifecycle()
    val compareIds by viewModel.selectedComparePhoneIds.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Search and filter options
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchQuery.value = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("search_input"),
                placeholder = { Text("Search phone, brand or CPU...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Sorting Option Scrollable Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Sort,
                contentDescription = "Sort Icon",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))

            SortOption.values().forEach { option ->
                val isSelected = sortBy == option
                val label = when (option) {
                    SortOption.NAME -> "Name"
                    SortOption.CPU_SINGLE -> "CPU Single"
                    SortOption.CPU_MULTI -> "CPU Multi"
                    SortOption.ANTUTU -> "AnTuTu"
                    SortOption.PHOTO_SCORE -> "Camera Rating"
                    SortOption.PRICE_LOW -> "Price: Low to High"
                    SortOption.PRICE_HIGH -> "Price: High to Low"
                }
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.sortBy.value = option },
                    label = { Text(label, fontSize = 12.sp) },
                    modifier = Modifier.testTag("sort_chip_${option.name.lowercase()}"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (phones.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                    Text(
                        "No phones match your query",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Try standard phrases or clear search",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(phones, key = { it.id }) { phone ->
                    PhoneRowItem(
                        phone = phone,
                        isComparing = compareIds.contains(phone.id),
                        onCompareClick = { viewModel.toggleCompareSelection(phone.id) },
                        onDetailsClick = { viewModel.selectPhoneForDetails(phone.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun PhoneRowItem(
    phone: PhoneEntity,
    isComparing: Boolean,
    onCompareClick: () -> Unit,
    onDetailsClick: () -> Unit
) {
    Card(
        onClick = onDetailsClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("phone_card_${phone.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image with Coil AsyncImage and placeholder fallback
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = phone.imageUrl,
                    contentDescription = phone.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Inside if image is missing representation or we wants a beautiful fallback overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.05f))
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Text Info Columns
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = phone.brand.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = phone.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = phone.cpuName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Benchmarks summary chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BenchmarkMiniChip(
                        icon = Icons.Default.Speed,
                        text = "AnTuTu: ${formatScore(phone.antutuScore)}",
                        color = MaterialTheme.colorScheme.secondaryContainer
                    )
                    BenchmarkMiniChip(
                        icon = Icons.Default.CameraAlt,
                        text = "Photo: ${phone.photoDxoMarkScore}",
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Compare Button Action and Price
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = phone.priceRange.split("-").first().trim(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )

                IconButton(
                    onClick = onCompareClick,
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            if (isComparing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            CircleShape
                        )
                        .testTag("compare_checkbox_${phone.id}")
                ) {
                    Icon(
                        imageVector = if (isComparing) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = "Toggle comparison",
                        tint = if (isComparing) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BenchmarkMiniChip(icon: ImageVector, text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color,
        modifier = Modifier.padding(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(11.dp))
            Text(text = text, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhoneDetailsScreen(viewModel: PhoneViewModel) {
    val phone by viewModel.selectedPhone.collectAsStateWithLifecycle()
    val reviews by viewModel.reviewsForSelectedPhone.collectAsStateWithLifecycle()
    val avgRating by viewModel.averageRatingForSelectedPhone.collectAsStateWithLifecycle()

    if (phone == null) return

    val currentPhone = phone!!

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("phone_details_${currentPhone.id}"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Back Button Hero Header Row
        item {
            IconButton(
                onClick = { viewModel.clearSelectedPhone() },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    .size(40.dp)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Hero Frame
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = currentPhone.imageUrl,
                        contentDescription = currentPhone.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        currentPhone.brand.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        currentPhone.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        currentPhone.priceRange,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompositionLocalProvider(LocalAbsoluteTonalElevation provides 0.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Rating Star",
                                    tint = Color(0xFFFFC107),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    if (avgRating != null) String.format("%.1f", avgRating) else "No reviews",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    " (${reviews.size} reviews)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Action Slots buttons
        item {
            val compareIds by viewModel.selectedComparePhoneIds.collectAsStateWithLifecycle()
            val isInCompare = compareIds.contains(currentPhone.id)

            Button(
                onClick = { viewModel.toggleCompareSelection(currentPhone.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("details_compare_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isInCompare) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary,
                    contentColor = if (isInCompare) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = if (isInCompare) Icons.Default.CheckCircle else Icons.Default.CompareArrows,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (isInCompare) "In Comparison slots (Remove)" else "Add to Compare list"
                )
            }
        }

        // CPU Benchmarks Block
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "CPU & GPU Benchmarks",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        "Processor: ${currentPhone.cpuName}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Benchmark items
                    ProgressMeter(
                        label = "Geekbench Single Core",
                        value = currentPhone.cpuSingleCore,
                        max = 3500,
                        color = MaterialTheme.colorScheme.primary,
                        infoText = currentPhone.cpuSingleCore.toString()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ProgressMeter(
                        label = "Geekbench Multi Core",
                        value = currentPhone.cpuMultiCore,
                        max = 9000,
                        color = MaterialTheme.colorScheme.secondary,
                        infoText = currentPhone.cpuMultiCore.toString()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ProgressMeter(
                        label = "AnTuTu benchmark",
                        value = currentPhone.antutuScore,
                        max = 2400000,
                        color = Color(0xFFEF5350),
                        infoText = formatScore(currentPhone.antutuScore)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ProgressMeter(
                        label = "GPU GFLOPS compute rating",
                        value = currentPhone.gpuGflops,
                        max = 3000,
                        color = MaterialTheme.colorScheme.tertiary,
                        infoText = "${currentPhone.gpuGflops} GFLOPS"
                    )
                }
            }
        }

        // Photo Benchmarks Block
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            "Photo Quality Metrics",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    ProgressMeter(
                        label = "Camera Quality (DXOMARK equivalents)",
                        value = currentPhone.photoDxoMarkScore,
                        max = 170,
                        color = MaterialTheme.colorScheme.primary,
                        infoText = "${currentPhone.photoDxoMarkScore} pts"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "Detailed Photographic parameters",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricParameterBox("Dynamic Range", currentPhone.photoDynamicRange)
                        MetricParameterBox("Color Accuracy", currentPhone.photoColorAccuracy)
                        MetricParameterBox("Low Light performance", currentPhone.photoLowLight)
                        MetricParameterBox("Noise Minimization", currentPhone.photoNoiseLevel)
                    }
                }
            }
        }

        // Specs List Block
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Technical Specifications",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    SpecRow("Camera Layout", currentPhone.cameraSpecs)
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                    SpecRow("Display Properties", currentPhone.displaySpecs)
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                    SpecRow("Battery & Power", currentPhone.batterySpecs)
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                    SpecRow("Form Weight", "${currentPhone.weightGrams} grams")
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                    SpecRow("Operating System", currentPhone.osVersion)
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                    SpecRow("Launch Period", currentPhone.releaseDate)
                }
            }
        }

        // Reviews section
        item {
            Text(
                "User Reviews (${reviews.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (reviews.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Be the first to review this phone!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            items(reviews) { review ->
                ReviewCardItem(review = review)
            }
        }

        // Add Review Section
        item {
            AddReviewForm(onSubmit = { name, rating, comment, cpuFeed, cameraFeed ->
                viewModel.addReview(name, rating, comment, cpuFeed, cameraFeed)
            })
        }
    }
}

@Composable
fun MetricParameterBox(label: String, score: Int) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.padding(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "$score/100",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = when {
                    score >= 90 -> Color(0xFF4CAF50)
                    score >= 80 -> Color(0xFF26A69A)
                    else -> Color(0xFFFF9800)
                }
            )
        }
    }
}

@Composable
fun ProgressMeter(
    label: String,
    value: Int,
    max: Int,
    color: Color,
    infoText: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(infoText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        val fraction = (value.toFloat() / max.toFloat()).coerceIn(0f, 1f)
        LinearProgressIndicator(
            progress = fraction,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = color,
            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    }
}

@Composable
fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(0.35f),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            modifier = Modifier.weight(0.65f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ReviewCardItem(review: UserReviewEntity) {
    val dateString = remember(review.timestamp) {
        val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        sdf.format(Date(review.timestamp))
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(review.userName, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text(dateString, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Star Rating
            Row {
                repeat(5) { index ->
                    Icon(
                        imageVector = if (index < review.rating) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Text
            Text(
                review.reviewText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Dynamic Custom Feedbacks if entered
            if (review.cpuFeedback.isNotBlank() || review.cameraFeedback.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))

                if (review.cpuFeedback.isNotBlank()) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("⚡", fontSize = 11.sp)
                        Text(
                            "CPU: ${review.cpuFeedback}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (review.cameraFeedback.isNotBlank()) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("📸", fontSize = 11.sp)
                        Text(
                            "Camera: ${review.cameraFeedback}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddReviewForm(onSubmit: (String, Int, String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf(5) }
    var reviewText by remember { mutableStateOf("") }
    var cpuFeedback by remember { mutableStateOf("") }
    var cameraFeedback by remember { mutableStateOf("") }
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.RateReview,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Write a Review",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_name_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Star Picker
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Your Rating: ", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    repeat(5) { idx ->
                        IconButton(
                            onClick = { rating = idx + 1 },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (idx < rating) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Star ${idx + 1}",
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = reviewText,
                    onValueChange = { reviewText = it },
                    label = { Text("What did you think of this phone?") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .testTag("review_comment_input"),
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Benchmark Observations (Optional)", fontWeight = FontWeight.Bold, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = cpuFeedback,
                    onValueChange = { cpuFeedback = it },
                    label = { Text("CPU & Speed performance observations") },
                    placeholder = { Text("e.g. gets warm, snappy gaming") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = cameraFeedback,
                    onValueChange = { cameraFeedback = it },
                    label = { Text("Camera & Photo details observations") },
                    placeholder = { Text("e.g. noisy indoors, great dynamic range") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank() && reviewText.isNotBlank()) {
                            onSubmit(name, rating, reviewText, cpuFeedback, cameraFeedback)
                            // Reset state
                            name = ""
                            rating = 5
                            reviewText = ""
                            cpuFeedback = ""
                            cameraFeedback = ""
                            isExpanded = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_review_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    enabled = name.isNotBlank() && reviewText.isNotBlank()
                ) {
                    Text("Submit Review")
                }
            }
        }
    }
}

@Composable
fun CompareScreen(viewModel: PhoneViewModel) {
    val phonesToCompare by viewModel.comparePhonesList.collectAsStateWithLifecycle()
    var selectedSubTab by remember { mutableStateOf(0) } // 0: Bento head-to-head, 1: Detailed Spec Columns

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Phone Comparison",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            if (phonesToCompare.isNotEmpty()) {
                TextButton(
                    onClick = { viewModel.clearComparison() },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.DeleteSweep, "Clear")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear Slots")
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (phonesToCompare.size < 2) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.5f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Compare,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                    )
                    Text(
                        "Compare side-by-side spec arrays",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "Please select at least 2 phones from the Browse list. Currently selected: ${phonesToCompare.size}/3",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { viewModel.currentTab.value = 0 },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Search, "Search")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Select and Browse Phones")
                    }
                }
            }
        } else {
            // Bento styled selector toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xFFE7E0EC))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Option 0: Head-to-Head Bento Grid
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(30.dp))
                        .background(if (selectedSubTab == 0) Color.White else Color.Transparent)
                        .clickable { selectedSubTab = 0 }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Head-to-Head",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedSubTab == 0) Color(0xFF21005D) else Color(0xFF49454F)
                    )
                }

                // Option 1: Detailed Spec Columns
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(30.dp))
                        .background(if (selectedSubTab == 1) Color.White else Color.Transparent)
                        .clickable { selectedSubTab = 1 }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Detailed Specs",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedSubTab == 1) Color(0xFF21005D) else Color(0xFF49454F)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (selectedSubTab == 0) {
                // Render beautiful, distinctive Bento Grid Comparative Dashboard
                BentoOverviewView(
                    phone1 = phonesToCompare[0],
                    phone2 = phonesToCompare[1],
                    onClosePhone1 = { viewModel.removePhoneFromComparison(phonesToCompare[0].id) },
                    onClosePhone2 = { viewModel.removePhoneFromComparison(phonesToCompare[1].id) }
                )
            } else {
                // Comparisons list side by side scrollable viewport
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Table Columns (Horizontal scrolling row containing comparison columns)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        phonesToCompare.forEach { phone ->
                            CompareColumn(
                                phone = phone,
                                onCloseClick = { viewModel.removePhoneFromComparison(phone.id) },
                                // Identify winner parameters across other items
                                isCpuWinner = phone.antutuScore == phonesToCompare.maxOf { it.antutuScore },
                                isCameraWinner = phone.photoDxoMarkScore == phonesToCompare.maxOf { it.photoDxoMarkScore }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BentoOverviewView(
    phone1: PhoneEntity,
    phone2: PhoneEntity,
    onClosePhone1: () -> Unit,
    onClosePhone2: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Device Identity Row (Slot 1 and Slot 2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Slot 1: Primary
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD0BCFF)),
                modifier = Modifier
                    .weight(1f)
                    .height(115.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Small decorative background circle
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .align(Alignment.BottomEnd)
                            .offset(x = 16.dp, y = 16.dp)
                            .background(Color.White.copy(alpha = 0.15f), CircleShape)
                    )
                    
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "PRIMARY",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D).copy(alpha = 0.7f),
                                letterSpacing = 0.8.sp
                            )
                            IconButton(
                                onClick = onClosePhone1,
                                modifier = Modifier.size(18.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove Phone 1",
                                    tint = Color(0xFF21005D).copy(alpha = 0.6f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                        
                        Column {
                            Text(
                                text = phone1.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = phone1.cpuName,
                                fontSize = 11.sp,
                                color = Color(0xFF21005D).copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Slot 2: Challenger
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEADDFF)),
                modifier = Modifier
                    .weight(1f)
                    .height(115.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Small decorative background circle
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .align(Alignment.TopStart)
                            .offset(x = (-12).dp, y = (-12).dp)
                            .background(Color.Black.copy(alpha = 0.05f), CircleShape)
                    )
                    
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "CHALLENGER",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D).copy(alpha = 0.7f),
                                letterSpacing = 0.8.sp
                            )
                            IconButton(
                                onClick = onClosePhone2,
                                modifier = Modifier.size(18.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove Phone 2",
                                    tint = Color(0xFF21005D).copy(alpha = 0.6f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                        
                        Column {
                            Text(
                                text = phone2.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = phone2.cpuName,
                                fontSize = 11.sp,
                                color = Color(0xFF21005D).copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // CPU Performance Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        "CPU PERFORMANCE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6750A4),
                        letterSpacing = 1.sp
                    )
                    
                    val score1 = formatScore(phone1.antutuScore)
                    val score2 = formatScore(phone2.antutuScore)
                    Text(
                        text = "$score1 vs $score2",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1D1B20)
                    )
                    
                    val percentageDiff = if (phone2.antutuScore > 0) {
                        val diff = (phone1.antutuScore - phone2.antutuScore).toFloat() / phone2.antutuScore * 100
                        diff
                    } else 0f
                    
                    val textLead = when {
                        percentageDiff > 1f -> "${phone1.name} leads in speed performance (+${String.format("%.1f", percentageDiff)}%)"
                        percentageDiff < -1f -> "${phone2.name} leads in speed performance (+${String.format("%.1f", -percentageDiff)}%)"
                        else -> "Both devices are extremely close in performance metrics"
                    }
                    
                    Text(
                        text = textLead,
                        fontSize = 11.sp,
                        color = Color.Gray,
                        lineHeight = 14.sp
                    )
                }
                
                // Graphical circle indicators
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFFEADDFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "TOP",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF21005D)
                    )
                }
            }
        }

        // Row of Camera and reviews summaries
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Camera Card (Left)
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF21005D)),
                modifier = Modifier
                    .weight(1.1f)
                    .height(130.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Camera Icon",
                            tint = Color(0xFFFFD166),
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "DXO CAMERA",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                    }
                    
                    Column {
                        Text(
                            text = "${phone1.photoDxoMarkScore} vs ${phone2.photoDxoMarkScore}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color.White
                        )
                        
                        val cameraWinner = when {
                            phone1.photoDxoMarkScore > phone2.photoDxoMarkScore -> phone1.name
                            phone1.photoDxoMarkScore < phone2.photoDxoMarkScore -> phone2.name
                            else -> "Tie"
                        }
                        
                        Text(
                            text = if (cameraWinner == "Tie") "Perfect camera tie" else "$cameraWinner excels in image quality",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.7f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 12.sp
                        )
                    }
                }
            }

            // User Reviews Summary Card (Right)
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD8E4)),
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Small Avatar Overlaps Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        repeat(3) { index ->
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .offset(x = (index * -6).dp)
                                    .background(
                                        when (index) {
                                            0 -> Color(0xFFCCC2DC); 1 -> Color(0xFFCCC2DC); else -> Color(0xFFEFB8C8)
                                        },
                                        CircleShape
                                    )
                                    .border(1.5.dp, Color(0xFFFFD8E4), CircleShape)
                            )
                        }
                    }
                    
                    Column {
                        val reviewQuotes = listOf(
                            "\"Stunning display and photos...\"",
                            "\"Perfect performance on both sides...\"",
                            "\"Extremely highly recommended...\""
                        )
                        val quote = reviewQuotes[(phone1.id + phone2.id).toInt() % reviewQuotes.size]
                        
                        Text(
                            text = quote,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1D1B20),
                            lineHeight = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        
                        Text(
                            text = "Verified reviews active",
                            fontSize = 9.sp,
                            color = Color(0xFF850A44),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }

        // Quick Stats
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Battery
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "BATTERY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${extractBatteryNumber(phone1.batterySpecs)} vs ${extractBatteryNumber(phone2.batterySpecs)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1D1B20)
                    )
                }

                // Vertical Divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(Color(0xFFCAC4D0))
                )

                // Weight
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "WEIGHT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${phone1.weightGrams}g vs ${phone2.weightGrams}g",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1D1B20)
                    )
                }

                // Vertical Divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(Color(0xFFCAC4D0))
                )

                // OS
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "OS SYSTEM",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${phone1.osVersion.split(" ").lastOrNull() ?: ""} vs ${phone2.osVersion.split(" ").lastOrNull() ?: ""}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1D1B20)
                    )
                }
            }
        }
    }
}

// Helpers to extract numbers from string for comparison (e.g. "5000 mAh, 45W Charging" -> "5000")
fun extractBatteryNumber(specs: String): String {
    val regex = "\\d+".toRegex()
    val match = regex.find(specs)
    return match?.value?.let { "${it}mAh" } ?: "Power"
}

@Composable
fun CompareColumn(
    phone: PhoneEntity,
    onCloseClick: () -> Unit,
    isCpuWinner: Boolean,
    isCameraWinner: Boolean
) {
    Card(
        modifier = Modifier
            .width(280.dp)
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Close button and device name
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        phone.brand.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        phone.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onCloseClick,
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f),
                            CircleShape
                        )
                        .size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Phone Picture inside slot
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = phone.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Winner highlights or standard specs listing
            CompareSpecHeading("Aesthetic Specs")
            CompareItemLabelValue("Price range", phone.priceRange)
            CompareItemLabelValue("Release date", phone.releaseDate)

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // COMPARE BENCHMARKS
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CompareSpecHeading("CPU Benchmarks")
                if (isCpuWinner) {
                    Badge(
                        containerColor = Color(0xFF4CAF50),
                        contentColor = Color.White
                    ) {
                        Text("Winner", fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
                    }
                }
            }
            CompareBenchmarkItem("AnTuTu Overall", phone.antutuScore, 2400000) { formatScore(phone.antutuScore) }
            CompareBenchmarkItem("GB Single Core", phone.cpuSingleCore, 3500) { phone.cpuSingleCore.toString() }
            CompareBenchmarkItem("GB Multi Core", phone.cpuMultiCore, 9000) { phone.cpuMultiCore.toString() }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CompareSpecHeading("Photo Quality Metrics")
                if (isCameraWinner) {
                    Badge(
                        containerColor = Color(0xFFE91E63),
                        contentColor = Color.White
                    ) {
                        Text("Winner", fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
                    }
                }
            }
            CompareBenchmarkItem("Camera Equivalent", phone.photoDxoMarkScore, 170) { "${phone.photoDxoMarkScore} pts" }
            CompareBenchmarkItem("Dynamic Range", phone.photoDynamicRange, 100) { "${phone.photoDynamicRange}/100" }
            CompareBenchmarkItem("Minimizes Noise", phone.photoNoiseLevel, 100) { "${phone.photoNoiseLevel}/100" }
            CompareBenchmarkItem("Low Light rating", phone.photoLowLight, 100) { "${phone.photoLowLight}/100" }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            CompareSpecHeading("Hardware Specifications")
            CompareItemLabelValue("SoC details", phone.cpuName)
            CompareItemLabelValue("Camera sensor", phone.cameraSpecs)
            CompareItemLabelValue("Display technology", phone.displaySpecs)
            CompareItemLabelValue("Battery specs", phone.batterySpecs)
            CompareItemLabelValue("Grams weight", "${phone.weightGrams}g")
            CompareItemLabelValue("OS Base", phone.osVersion)
        }
    }
}

@Composable
fun CompareSpecHeading(label: String) {
    Text(
        text = label,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
fun CompareItemLabelValue(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = label, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CompareBenchmarkItem(label: String, value: Int, max: Int, formatted: () -> String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatted(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
        val pct = (value.toFloat() / max.toFloat()).coerceIn(0f, 1f)
        Spacer(modifier = Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = pct,
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape),
            color = if (label.contains("Camera") || label.contains("Range") || label.contains("Low") || label.contains("Noise")) Color(0xFFE91E63) else Color(0xFF3F51B5),
            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
        )
    }
}

@Composable
fun LeaderboardScreen(viewModel: PhoneViewModel) {
    val phones by viewModel.phonesListState.collectAsStateWithLifecycle()
    var selectedRankCategory by remember { mutableStateOf(0) } // 0: Antutu Power, 1: DXO Camera, 2: Geekbench Multi

    val sortedPhones = remember(phones, selectedRankCategory) {
        when (selectedRankCategory) {
            0 -> phones.sortedByDescending { it.antutuScore }
            1 -> phones.sortedByDescending { it.photoDxoMarkScore }
            2 -> phones.sortedByDescending { it.cpuMultiCore }
            else -> phones
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Rankings & Leaderboards",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Tab switches inside Rankings Screen
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InputChip(
                selected = selectedRankCategory == 0,
                onClick = { selectedRankCategory = 0 },
                label = { Text("AnTuTu Power") },
                modifier = Modifier.testTag("rank_tab_antutu")
            )
            InputChip(
                selected = selectedRankCategory == 1,
                onClick = { selectedRankCategory = 1 },
                label = { Text("Camera Rings") },
                modifier = Modifier.testTag("rank_tab_camera")
            )
            InputChip(
                selected = selectedRankCategory == 2,
                onClick = { selectedRankCategory = 2 },
                label = { Text("Multi Core") },
                modifier = Modifier.testTag("rank_tab_geekbench")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (sortedPhones.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No device registers inside database", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(sortedPhones) { index, phone ->
                    RankedItemRow(
                        rankNumber = index + 1,
                        phone = phone,
                        scoreText = when (selectedRankCategory) {
                            0 -> "AnTuTu: " + formatScore(phone.antutuScore)
                            1 -> "Camera rating: ${phone.photoDxoMarkScore} pts"
                            2 -> "GB Multi: ${phone.cpuMultiCore}"
                            else -> ""
                        },
                        onItemClick = { viewModel.selectPhoneForDetails(phone.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun RankedItemRow(
    rankNumber: Int,
    phone: PhoneEntity,
    scoreText: String,
    onItemClick: () -> Unit
) {
    val rankBadgeBg = when (rankNumber) {
        1 -> Color(0xFFFFD700) // Gold
        2 -> Color(0xFFC0C0C0) // Silver
        3 -> Color(0xFFCD7F32) // Bronze
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val rankContentColor = when (rankNumber) {
        1, 2, 3 -> Color.Black
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        onClick = onItemClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank Circle
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(rankBadgeBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = rankNumber.toString(),
                    fontWeight = FontWeight.ExtraBold,
                    color = rankContentColor,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(phone.brand.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                Text(phone.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(phone.cpuName, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = scoreText,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun AddPhoneScreen(viewModel: PhoneViewModel) {
    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var launchDate by remember { mutableStateOf("") }
    var priceRange by remember { mutableStateOf("") }

    var cpuSoC by remember { mutableStateOf("") }
    var singleCore by remember { mutableStateOf(2000) }
    var multiCore by remember { mutableStateOf(6000) }
    var gpuGflops by remember { mutableStateOf(1800) }
    var antutu by remember { mutableStateOf(1500000) }

    var cameraRating by remember { mutableStateOf(140) }
    var noiseLevel by remember { mutableStateOf(85) }
    var dynamicRange by remember { mutableStateOf(85) }
    var lowLight by remember { mutableStateOf(85) }
    var colorAcc by remember { mutableStateOf(85) }

    var cameraHard by remember { mutableStateOf("") }
    var screenSpecs by remember { mutableStateOf("") }
    var batteryPower by remember { mutableStateOf("") }
    var gramsWeight by remember { mutableStateOf("") }
    var osVers by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
            .testTag("add_phone_screen_panel")
    ) {
        Text(
            "Add Custom Device",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Expand database with custom devices to compare directly",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // GROUP 1: Core Fields
        FormSectionHeader("Device Identity")

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Model Name * (e.g. Pixel 9 Pro)") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_phone_name"),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = brand,
            onValueChange = { brand = it },
            label = { Text("Manufacturer Brand * (e.g. Google)") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_phone_brand"),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = launchDate,
                onValueChange = { launchDate = it },
                label = { Text("Release period") },
                placeholder = { Text("Jan 2026") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = priceRange,
                onValueChange = { priceRange = it },
                label = { Text("Price level") },
                placeholder = { Text("$999") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // GROUP 2: CPU and Computing Benchmarks
        FormSectionHeader("CPU & Speed performance Benchmarks")

        OutlinedTextField(
            value = cpuSoC,
            onValueChange = { cpuSoC = it },
            label = { Text("Processor / SoC Name") },
            placeholder = { Text("Snapdragon 8 Gen 4") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        SliderInputRow(
            label = "AnTuTu Overall Score",
            value = antutu.toFloat(),
            onValueChange = { antutu = it.roundToInt() },
            valueRange = 100000f..2500000f,
            displayValue = formatScore(antutu)
        )

        SliderInputRow(
            label = "Geekbench Single-Core",
            value = singleCore.toFloat(),
            onValueChange = { singleCore = it.roundToInt() },
            valueRange = 500f..4000f,
            displayValue = singleCore.toString()
        )

        SliderInputRow(
            label = "Geekbench Multi-Core",
            value = multiCore.toFloat(),
            onValueChange = { multiCore = it.roundToInt() },
            valueRange = 1000f..12000f,
            displayValue = multiCore.toString()
        )

        SliderInputRow(
            label = "GPU Compute Rating",
            value = gpuGflops.toFloat(),
            onValueChange = { gpuGflops = it.roundToInt() },
            valueRange = 100f..4000f,
            displayValue = "$gpuGflops GFLOPS"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // GROUP 3: Photo Benchmarks
        FormSectionHeader("Photo & Detail Quality Benchmarks")

        SliderInputRow(
            label = "Camera Quality equivalent rating",
            value = cameraRating.toFloat(),
            onValueChange = { cameraRating = it.roundToInt() },
            valueRange = 50f..180f,
            displayValue = "$cameraRating pts"
        )

        SliderInputRow(
            label = "Dynamic Range score",
            value = dynamicRange.toFloat(),
            onValueChange = { dynamicRange = it.roundToInt() },
            valueRange = 10f..100f,
            displayValue = "$dynamicRange/100"
        )

        SliderInputRow(
            label = "Photo Noise elimination",
            value = noiseLevel.toFloat(),
            onValueChange = { noiseLevel = it.roundToInt() },
            valueRange = 10f..100f,
            displayValue = "$noiseLevel/100"
        )

        SliderInputRow(
            label = "Low Light camera details",
            value = lowLight.toFloat(),
            onValueChange = { lowLight = it.roundToInt() },
            valueRange = 10f..100f,
            displayValue = "$lowLight/100"
        )

        SliderInputRow(
            label = "Color Accuracy rating",
            value = colorAcc.toFloat(),
            onValueChange = { colorAcc = it.roundToInt() },
            valueRange = 10f..100f,
            displayValue = "$colorAcc/100"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // GROUP 4: Hardware specs
        FormSectionHeader("Hardware Technical Details")

        OutlinedTextField(
            value = cameraHard,
            onValueChange = { cameraHard = it },
            label = { Text("Sensor details (e.g. 50MP Main, 12MP zoom)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = screenSpecs,
            onValueChange = { screenSpecs = it },
            label = { Text("Display specs (e.g. 6.7\" QHD+ OLED, 120Hz)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = batteryPower,
            onValueChange = { batteryPower = it },
            label = { Text("Battery details (e.g. 5000 mAh, 100W Charging)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        _OutlinedTextFieldWeightOS(
            weight = gramsWeight,
            os = osVers,
            onWeightChange = { gramsWeight = it },
            onOSChange = { osVers = it }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (name.isNotBlank() && brand.isNotBlank()) {
                    viewModel.addNewPhone(
                        name = name,
                        brand = brand,
                        releaseDate = launchDate,
                        price = priceRange,
                        cpu = cpuSoC,
                        cpuSingle = singleCore,
                        cpuMulti = multiCore,
                        gpu = gpuGflops,
                        antutu = antutu,
                        dxo = cameraRating,
                        noise = noiseLevel,
                        dr = dynamicRange,
                        lowLight = lowLight,
                        colAcc = colorAcc,
                        cameraSpecs = cameraHard,
                        displaySpecs = screenSpecs,
                        batterySpecs = batteryPower,
                        weightGrams = gramsWeight.toIntOrNull() ?: 195,
                        osVersion = osVers
                    )
                    // Clear state
                    name = ""
                    brand = ""
                    launchDate = ""
                    priceRange = ""
                    cpuSoC = ""
                    singleCore = 2000
                    multiCore = 6000
                    gpuGflops = 1800
                    antutu = 1500000
                    cameraRating = 140
                    noiseLevel = 85
                    dynamicRange = 85
                    lowLight = 85
                    colorAcc = 85
                    cameraHard = ""
                    screenSpecs = ""
                    batteryPower = ""
                    gramsWeight = ""
                    osVers = ""

                    // Switch back to Browse list
                    viewModel.currentTab.value = 0
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("submit_phone_btn"),
            shape = RoundedCornerShape(12.dp),
            enabled = name.isNotBlank() && brand.isNotBlank()
        ) {
            Text("Register Device", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun _OutlinedTextFieldWeightOS(
    weight: String,
    os: String,
    onWeightChange: (String) -> Unit,
    onOSChange: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = weight,
            onValueChange = onWeightChange,
            label = { Text("Weight in Grams") },
            placeholder = { Text("221") },
            modifier = Modifier.weight(1.0f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )
        OutlinedTextField(
            value = os,
            onValueChange = onOSChange,
            label = { Text("Operating System") },
            placeholder = { Text("Android 14") },
            modifier = Modifier.weight(1.0f),
            singleLine = true
        )
    }
}

@Composable
fun FormSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 8.dp, top = 12.dp)
    )
}

@Composable
fun SliderInputRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    displayValue: String
) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(displayValue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.height(24.dp)
        )
    }
}

// Helper to format large AnTuTu scores visually (e.g. 1950000 -> 1.95M)
fun formatScore(score: Int): String {
    return if (score >= 1000000) {
        String.format("%.2fM", score.toFloat() / 1000000)
    } else if (score >= 1000) {
        String.format("%.1fK", score.toFloat() / 1000)
    } else {
        score.toString()
    }
}
