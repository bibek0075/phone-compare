package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.repository.PhoneRepository
import com.example.data.models.PhoneEntity
import com.example.data.models.UserReviewEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class SortOption {
    NAME,
    CPU_SINGLE,
    CPU_MULTI,
    ANTUTU,
    PHOTO_SCORE,
    PRICE_LOW,
    PRICE_HIGH
}

class PhoneViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PhoneRepository

    init {
        val database = AppDatabase.getInstance(application)
        repository = PhoneRepository(database.phoneDao())

        // Background check to pre-seed high-fidelity real phone database
        viewModelScope.launch {
            repository.checkAndSeedData()
        }
    }

    // Search and Sort states
    val searchQuery = MutableStateFlow("")
    val sortBy = MutableStateFlow(SortOption.NAME)

    // All phones from repository query
    private val rawPhones = repository.allPhones

    // Filtered & Sorted phones
    val phonesListState: StateFlow<List<PhoneEntity>> = combine(
        rawPhones,
        searchQuery,
        sortBy
    ) { phones, query, sort ->
        var filtered = if (query.isBlank()) {
            phones
        } else {
            phones.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.brand.contains(query, ignoreCase = true) ||
                        it.cpuName.contains(query, ignoreCase = true)
            }
        }

        filtered = when (sort) {
            SortOption.NAME -> filtered.sortedBy { it.name }
            SortOption.CPU_SINGLE -> filtered.sortedByDescending { it.cpuSingleCore }
            SortOption.CPU_MULTI -> filtered.sortedByDescending { it.cpuMultiCore }
            SortOption.ANTUTU -> filtered.sortedByDescending { it.antutuScore }
            SortOption.PHOTO_SCORE -> filtered.sortedByDescending { it.photoDxoMarkScore }
            SortOption.PRICE_LOW -> filtered.sortedBy { parsePrice(it.priceRange) }
            SortOption.PRICE_HIGH -> filtered.sortedByDescending { parsePrice(it.priceRange) }
        }
        filtered
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current screen state - We use single-screen tabbed navigation
    val currentTab = MutableStateFlow(0) // 0: Browse/Details, 1: Compare, 2: Leaderboards, 3: Add Phone

    // Selected phone for details screen
    val selectedPhoneId = MutableStateFlow<Long?>(null)

    val selectedPhone: StateFlow<PhoneEntity?> = selectedPhoneId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.getPhoneById(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val reviewsForSelectedPhone: StateFlow<List<UserReviewEntity>> = selectedPhoneId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getReviewsForPhone(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val averageRatingForSelectedPhone: StateFlow<Float?> = selectedPhoneId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.getAverageRating(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Slot comparing system (Up to 3 phones)
    private val _selectedComparePhoneIds = MutableStateFlow<List<Long>>(emptyList())
    val selectedComparePhoneIds = _selectedComparePhoneIds.asStateFlow()

    val comparePhonesList: StateFlow<List<PhoneEntity>> = combine(
        rawPhones,
        _selectedComparePhoneIds
    ) { phones, ids ->
        phones.filter { it.id in ids }.sortedBy { ids.indexOf(it.id) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Manipulation Actions
    fun toggleCompareSelection(phoneId: Long) {
        val currentList = _selectedComparePhoneIds.value.toMutableList()
        if (currentList.contains(phoneId)) {
            currentList.remove(phoneId)
        } else {
            if (currentList.size < 3) {
                currentList.add(phoneId)
            }
        }
        _selectedComparePhoneIds.value = currentList
    }

    fun clearComparison() {
        _selectedComparePhoneIds.value = emptyList()
    }

    fun addPhoneToComparison(phoneId: Long) {
        val currentList = _selectedComparePhoneIds.value.toMutableList()
        if (!currentList.contains(phoneId) && currentList.size < 3) {
            currentList.add(phoneId)
            _selectedComparePhoneIds.value = currentList
        }
    }

    fun removePhoneFromComparison(phoneId: Long) {
        val currentList = _selectedComparePhoneIds.value.toMutableList()
        currentList.remove(phoneId)
        _selectedComparePhoneIds.value = currentList
    }

    fun selectPhoneForDetails(id: Long) {
        selectedPhoneId.value = id
        currentTab.value = 0 // Go to browse tab which hosts details view
    }

    fun clearSelectedPhone() {
        selectedPhoneId.value = null
    }

    fun addReview(userName: String, rating: Int, text: String, cpuFeed: String, cameraFeed: String) {
        val pId = selectedPhoneId.value ?: return
        if (userName.isBlank() || text.isBlank()) return

        viewModelScope.launch {
            repository.insertReview(
                UserReviewEntity(
                    phoneId = pId,
                    userName = userName,
                    rating = rating,
                    reviewText = text,
                    cpuFeedback = cpuFeed,
                    cameraFeedback = cameraFeed
                )
            )
        }
    }

    fun addNewPhone(
        name: String, brand: String, releaseDate: String, price: String,
        cpu: String, cpuSingle: Int, cpuMulti: Int, gpu: Int, antutu: Int,
        dxo: Int, noise: Int, dr: Int, lowLight: Int, colAcc: Int,
        cameraSpecs: String, displaySpecs: String, batterySpecs: String,
        weightGrams: Int, osVersion: String
    ) {
        if (name.isBlank() || brand.isBlank()) return

        val photoUrl = when(brand.lowercase()) {
            "apple" -> "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=500&auto=format&fit=crop&q=60"
            "samsung" -> "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500&auto=format&fit=crop&q=60"
            "google" -> "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=500&auto=format&fit=crop&q=60"
            else -> "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500&auto=format&fit=crop&q=60"
        }

        viewModelScope.launch {
            repository.insertPhone(
                PhoneEntity(
                    name = name,
                    brand = brand,
                    releaseDate = releaseDate.ifBlank { "Unknown" },
                    priceRange = price.ifBlank { "Unknown" },
                    imageUrl = photoUrl,
                    cpuName = cpu.ifBlank { "Unknown SoC" },
                    cpuSingleCore = if (cpuSingle > 0) cpuSingle else 1000,
                    cpuMultiCore = if (cpuMulti > 0) cpuMulti else 3000,
                    gpuGflops = if (gpu > 0) gpu else 800,
                    antutuScore = if (antutu > 0) antutu else 500000,
                    photoDxoMarkScore = if (dxo > 0) dxo else 100,
                    photoNoiseLevel = if (noise in 1..100) noise else 75,
                    photoDynamicRange = if (dr in 1..100) dr else 75,
                    photoLowLight = if (lowLight in 1..100) lowLight else 75,
                    photoColorAccuracy = if (colAcc in 1..100) colAcc else 75,
                    cameraSpecs = cameraSpecs.ifBlank { "Standard Triple Camera" },
                    displaySpecs = displaySpecs.ifBlank { "6.5\" 120Hz Display" },
                    batterySpecs = batterySpecs.ifBlank { "5000 mAh, Fast Charging" },
                    weightGrams = if (weightGrams > 0) weightGrams else 200,
                    osVersion = osVersion.ifBlank { "Android 14" }
                )
            )
        }
    }

    private fun parsePrice(priceRange: String): Int {
        // Strip non-numbers from front to extract price number roughly (e.g. "$1,299" -> 1299)
        val clean = priceRange.replace("$", "").replace(",", "")
        val firstNumString = clean.split("-", " ").firstOrNull { it.any { c -> c.isDigit() } } ?: ""
        return firstNumString.filter { it.isDigit() }.toIntOrNull() ?: 0
    }
}
