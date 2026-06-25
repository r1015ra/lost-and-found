package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.data.local.AppDatabase
import com.example.data.repository.CampusRepository
import com.example.data.repository.SyncStatus
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CampusViewModel
import com.example.ui.viewmodel.Screen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize SQLite Room database & synchronization repository
        val database = AppDatabase.getInstance(applicationContext, lifecycleScope)
        val repository = CampusRepository(database.campusDao())
        
        // Retrieve SharedPreferences for dark mode persistence
        val sharedPrefs = getSharedPreferences("campus_found_prefs", android.content.Context.MODE_PRIVATE)

        // Construct ViewModel via Simple Constructor Factory
        val viewModel = ViewModelProvider(
            this, 
            CampusViewModel.Factory(repository, sharedPrefs)
        )[CampusViewModel::class.java]

        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
            val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
            val syncState by viewModel.syncStatus.collectAsStateWithLifecycle()

            MyApplicationTheme(darkTheme = isDarkMode) {
                Scaffold(
                    topBar = {
                        CampusTopAppBar(
                            viewModel = viewModel,
                            syncState = syncState,
                            isDarkMode = isDarkMode,
                            onSyncClick = { viewModel.triggerSync() },
                            onDarkModeToggle = { viewModel.toggleDarkMode() }
                        )
                    },
                    bottomBar = {
                        CampusBottomNavigationBar(
                            currentScreen = currentScreen,
                            onTabSelected = { viewModel.navigateTo(it) }
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentScreen) {
                            is Screen.Home -> HomeScreen(viewModel = viewModel)
                            is Screen.Search -> SearchScreen(viewModel = viewModel)
                            is Screen.Dashboard -> StudentDashboard(viewModel = viewModel)
                            is Screen.Report -> ReportScreen(viewModel = viewModel)
                            is Screen.AdminDashboard -> AdminDashboard(viewModel = viewModel)
                            is Screen.AdminAnalytics -> AdminAnalytics()
                            is Screen.ClaimManagement -> ClaimManagement(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusTopAppBar(
    viewModel: CampusViewModel? = null,
    syncState: SyncStatus,
    isDarkMode: Boolean,
    onSyncClick: () -> Unit,
    onDarkModeToggle: () -> Unit
) {
    var isSearchExpanded by remember { mutableStateOf(false) }
    
    val searchQuery = viewModel?.searchQuery?.collectAsStateWithLifecycle()?.value ?: ""
    val selectedCategory = viewModel?.selectedCategory?.collectAsStateWithLifecycle()?.value ?: "All"
    val selectedLocation = viewModel?.selectedLocation?.collectAsStateWithLifecycle()?.value ?: "All"

    var showCategoryMenu by remember { mutableStateOf(false) }
    var showLocationMenu by remember { mutableStateOf(false) }

    val categories = listOf("All", "Wallet", "Keys", "Laptop", "Audio", "Eyewear")
    val locations = listOf("All", "Library", "Parking", "Student Union", "Cafe")

    if (isSearchExpanded && viewModel != null) {
        TopAppBar(
            navigationIcon = {
                IconButton(
                    onClick = { 
                        isSearchExpanded = false 
                        viewModel.searchQuery.value = ""
                    },
                    modifier = Modifier.testTag("app_bar_search_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            },
            title = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            viewModel.searchQuery.value = it
                            if (viewModel.currentScreen.value !is Screen.Search) {
                                viewModel.navigateTo(Screen.Search)
                            }
                        },
                        placeholder = { Text("Search lost items...", fontSize = 13.sp) },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier
                            .testTag("app_bar_search_input")
                            .fillMaxWidth()
                            .height(42.dp)
                    )
                }
            },
            actions = {
                // Category Filter Dropdown
                Box {
                    IconButton(
                        onClick = { showCategoryMenu = true },
                        modifier = Modifier.testTag("app_bar_category_filter_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Category,
                            contentDescription = "Category Filter",
                            tint = if (selectedCategory == "All") MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary
                        )
                    }
                    DropdownMenu(
                        expanded = showCategoryMenu,
                        onDismissRequest = { showCategoryMenu = false }
                    ) {
                        Text(
                            text = "Filter Category",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { 
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(cat, fontSize = 13.sp)
                                        if (selectedCategory == cat) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                },
                                onClick = {
                                    viewModel.selectedCategory.value = cat
                                    showCategoryMenu = false
                                    if (viewModel.currentScreen.value !is Screen.Search) {
                                        viewModel.navigateTo(Screen.Search)
                                    }
                                }
                            )
                        }
                    }
                }

                // Location Filter Dropdown
                Box {
                    IconButton(
                        onClick = { showLocationMenu = true },
                        modifier = Modifier.testTag("app_bar_location_filter_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location Filter",
                            tint = if (selectedLocation == "All") MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary
                        )
                    }
                    DropdownMenu(
                        expanded = showLocationMenu,
                        onDismissRequest = { showLocationMenu = false }
                    ) {
                        Text(
                            text = "Filter Location",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        locations.forEach { loc ->
                            DropdownMenuItem(
                                text = { 
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(loc, fontSize = 13.sp)
                                        if (selectedLocation == loc) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                },
                                onClick = {
                                    viewModel.selectedLocation.value = loc
                                    showLocationMenu = false
                                    if (viewModel.currentScreen.value !is Screen.Search) {
                                        viewModel.navigateTo(Screen.Search)
                                    }
                                }
                            )
                        }
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.primary
            )
        )
    } else {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(MaterialTheme.colorScheme.secondary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ConnectWithoutContact,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "CampusFound",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Reclaiming Belongings",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            },
            actions = {
                if (viewModel != null) {
                    IconButton(
                        onClick = { isSearchExpanded = true },
                        modifier = Modifier.testTag("app_bar_search_trigger_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search Items",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Synchronization Status Badge & Action
                when (syncState) {
                    is SyncStatus.Syncing -> {
                        val infiniteTransition = rememberInfiniteTransition(label = "syncRotation")
                        val angle by infiniteTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1200, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            ),
                            label = "syncRotation"
                        )
                        IconButton(onClick = {}) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Syncing",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.rotate(angle)
                            )
                        }
                    }
                    is SyncStatus.Synced -> {
                        IconButton(onClick = onSyncClick) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = "Synced successfully",
                                tint = Color(0xFF2E7D32)
                            )
                        }
                    }
                    else -> {
                        IconButton(
                            onClick = onSyncClick,
                            modifier = Modifier.testTag("sync_action_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Sync Now",
                                tint = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                // Dark Mode switch for accessibility
                IconButton(
                    onClick = onDarkModeToggle,
                    modifier = Modifier.testTag("dark_mode_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Toggle Dark Mode",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
fun CampusBottomNavigationBar(
    currentScreen: Screen,
    onTabSelected: (Screen) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.height(64.dp)
    ) {
        NavigationBarItem(
            selected = currentScreen is Screen.Home,
            onClick = { onTabSelected(Screen.Home) },
            icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home", fontSize = 9.sp) },
            modifier = Modifier.testTag("nav_home_tab")
        )

        NavigationBarItem(
            selected = currentScreen is Screen.Search,
            onClick = { onTabSelected(Screen.Search) },
            icon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
            label = { Text("Browse", fontSize = 9.sp) },
            modifier = Modifier.testTag("nav_browse_tab")
        )

        NavigationBarItem(
            selected = currentScreen is Screen.Dashboard,
            onClick = { onTabSelected(Screen.Dashboard) },
            icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Student Portal") },
            label = { Text("Portal", fontSize = 9.sp) },
            modifier = Modifier.testTag("nav_portal_tab")
        )

        NavigationBarItem(
            selected = currentScreen is Screen.AdminAnalytics,
            onClick = { onTabSelected(Screen.AdminAnalytics) },
            icon = { Icon(imageVector = Icons.Default.Assessment, contentDescription = "Analytics") },
            label = { Text("Analytics", fontSize = 9.sp) },
            modifier = Modifier.testTag("nav_analytics_tab")
        )

        NavigationBarItem(
            selected = currentScreen is Screen.AdminDashboard || currentScreen is Screen.ClaimManagement,
            onClick = { onTabSelected(Screen.AdminDashboard) },
            icon = { Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = "Admin") },
            label = { Text("Admin", fontSize = 9.sp) },
            modifier = Modifier.testTag("nav_admin_tab")
        )
    }
}

