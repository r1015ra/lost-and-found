package com.example.ui.viewmodel

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Claim
import com.example.data.model.LostItem
import com.example.data.repository.CampusRepository
import com.example.data.repository.SyncStatus
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface Screen {
    object Home : Screen
    object Search : Screen
    object Dashboard : Screen
    object Report : Screen
    object AdminDashboard : Screen
    object AdminAnalytics : Screen
    object ClaimManagement : Screen
}

class CampusViewModel(
    private val repository: CampusRepository,
    private val sharedPrefs: SharedPreferences
) : ViewModel() {

    // Theme state persistently loaded from SharedPreferences
    private val _isDarkMode = MutableStateFlow(sharedPrefs.getBoolean("is_dark_mode", false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Navigation state
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Sync State
    val syncStatus: StateFlow<SyncStatus> = repository.syncStatus

    // Filter flows
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All")
    val selectedLocation = MutableStateFlow("All")
    val selectedStatus = MutableStateFlow("All") // "All", "LOST", "FOUND"
    val sortBy = MutableStateFlow("Newest First") // "Newest First", "Oldest First"

    // Raw sources from Room database
    val rawItems: StateFlow<List<LostItem>> = repository.allItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val claims: StateFlow<List<Claim>> = repository.allClaims
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Reactively filtered items
    val filteredItems: StateFlow<List<LostItem>> = combine(
        rawItems,
        searchQuery,
        selectedCategory,
        selectedLocation,
        combine(selectedStatus, sortBy) { status, sort -> status to sort }
    ) { items, query, category, location, statusAndSort ->
        val (status, sort) = statusAndSort
        var result = items

        // Search text matching
        if (query.isNotEmpty()) {
            result = result.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true) ||
                it.location.contains(query, ignoreCase = true)
            }
        }

        // Category filter
        if (category != "All") {
            result = result.filter { it.category.contains(category, ignoreCase = true) }
        }

        // Location filter
        if (location != "All") {
            result = result.filter { it.location.contains(location, ignoreCase = true) }
        }

        // Status filter
        if (status != "All") {
            result = result.filter { it.status.equals(status, ignoreCase = true) }
        }

        // Sorting
        if (sort == "Newest First") {
            result = result.sortedByDescending { it.timestamp }
        } else if (sort == "Oldest First") {
            result = result.sortedBy { it.timestamp }
        }

        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Action - Dark Mode Toggle
    fun toggleDarkMode() {
        val newValue = !_isDarkMode.value
        _isDarkMode.value = newValue
        sharedPrefs.edit().putBoolean("is_dark_mode", newValue).apply()
    }

    // UI Action - Screen transition
    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    // UI Action - Submit Lost Item Report
    fun reportLostItem(title: String, description: String, category: String, location: String, date: String, status: String) {
        viewModelScope.launch {
            val item = LostItem(
                title = title,
                description = description,
                category = category,
                location = location,
                dateString = date,
                imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXu BayDF8-otyP86cgOphmzfyUk4N0s46fLiLHWOfKgNlDmHVoLb2wDrdEXyTby-8iY7bRl34vhb9jkv801DOSXLitBgcjeTc93oLWYThYzpCaDBi0czlrtYWfH6eSmoAdgzptE5vATsVD4hah4qEogjjLnhi2G3yFrFY7JPTpowlHLRa25J3QjeaZG3aXREZrrApDRBkWwu8F827JhCDXodJ5S6bmF1J3AWi7-pEAC6K1xXLTMAeVuszOouHhIuYMM7UEUPDxcSSZ74", // Standard default placeholder
                status = status,
                isSynced = false // Mark unsynced to show robust sync simulation!
            )
            repository.insertItem(item)
            // Auto navigate back to Search to see the item
            _currentScreen.value = Screen.Search
        }
    }

    // UI Action - Claim Management Approvals
    fun reviewClaim(claimId: Int, approve: Boolean) {
        viewModelScope.launch {
            val newStatus = if (approve) "Approved" else "Rejected"
            repository.updateClaimStatus(claimId, newStatus)
        }
    }

    // UI Action - Start syncing
    fun triggerSync() {
        viewModelScope.launch {
            repository.syncWithBackend()
        }
    }

    // ViewModel Factory
    class Factory(
        private val repository: CampusRepository,
        private val sharedPrefs: SharedPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CampusViewModel::class.java)) {
                return CampusViewModel(repository, sharedPrefs) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
