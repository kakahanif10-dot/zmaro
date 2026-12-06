package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.ZmaroUiEvent
import com.example.ui.ZmaroViewModel
import com.example.ui.components.CityPickerModalSheet
import com.example.ui.components.MainTab
import com.example.ui.components.ZmaroFloatingBottomBar
import com.example.ui.components.ZmaroTopHeader
import com.example.ui.screens.CircleChatScreen
import com.example.ui.screens.CreateCircleSheet
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.MyCirclesScreen
import com.example.ui.screens.ProfileWalletScreen
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ZmaroTheme
import com.google.android.gms.location.LocationServices

private const val ROUTE_CHAT = "circle_chat/{circleId}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZmaroTheme {
                ZmaroAppRoot()
            }
        }
    }
}

@Composable
fun ZmaroAppRoot(viewModel: ZmaroViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showCityModal by remember { mutableStateOf(false) }
    var showCreateSheet by remember { mutableStateOf(false) }

    val detectLocationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            try {
                LocationServices.getFusedLocationProviderClient(context)
                    .lastLocation
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            viewModel.autoDetectCity(loc.latitude, loc.longitude)
                        } else {
                            viewModel.selectCity("Batu")
                        }
                    }
                    .addOnFailureListener { viewModel.selectCity("Batu") }
            } catch (_: SecurityException) {
                viewModel.selectCity("Batu")
            }
        } else {
            viewModel.selectCity("Batu")
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ZmaroUiEvent.NavigateToChat -> {
                    navController.navigate("circle_chat/${event.circleId}") {
                        launchSingleTop = true
                    }
                }
                is ZmaroUiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    if (state.isBooting) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ElectricCoral)
        }
        return
    }

    val isChatScreen = currentRoute == ROUTE_CHAT
    val selectedTab = when (currentRoute) {
        MainTab.MY_CIRCLES.route -> MainTab.MY_CIRCLES
        MainTab.PROFILE.route -> MainTab.PROFILE
        else -> MainTab.DISCOVER
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (!isChatScreen) {
                ZmaroFloatingBottomBar(
                    selectedTab = selectedTab,
                    joinedCount = state.myCircles.size,
                    onTabSelected = { tab ->
                        if (tab == MainTab.CREATE) {
                            showCreateSheet = true
                        } else {
                            navController.navigate(tab.route) {
                                popUpTo(MainTab.DISCOVER.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { _ ->
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            if (!isChatScreen) {
                ZmaroTopHeader(
                    selectedCity = state.selectedCity,
                    currentUser = state.currentUser,
                    onCityClick = { showCityModal = true },
                    onProfileClick = {
                        navController.navigate(MainTab.PROFILE.route) {
                            popUpTo(MainTab.DISCOVER.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            NavHost(
                navController = navController,
                startDestination = MainTab.DISCOVER.route,
                modifier = Modifier.weight(1f)
            ) {
                composable(MainTab.DISCOVER.route) {
                    DiscoverScreen(
                        selectedCity = state.selectedCity,
                        selectedCategory = state.selectedCategory,
                        circles = state.discoverCircles,
                        isRefreshing = state.isRefreshing,
                        onSelectCity = viewModel::selectCity,
                        onSelectCategory = viewModel::selectCategory,
                        onOpenCityModal = { showCityModal = true },
                        onRefresh = viewModel::refreshFeed,
                        onJoinOrOpenCircle = viewModel::joinCircleAndOpenChat,
                        onCreateCircleClick = { showCreateSheet = true }
                    )
                }

                composable(MainTab.MY_CIRCLES.route) {
                    MyCirclesScreen(
                        myCircles = state.myCircles,
                        onOpenCircleChat = { circleId ->
                            navController.navigate("circle_chat/$circleId")
                        },
                        onExploreDiscover = {
                            navController.navigate(MainTab.DISCOVER.route) {
                                popUpTo(MainTab.DISCOVER.route) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(MainTab.PROFILE.route) {
                    ProfileWalletScreen(
                        currentUser = state.currentUser,
                        transactions = state.userTransactions,
                        joinedCount = state.myCircles.size,
                        onUpdateProfile = viewModel::updateProfile,
                        onUpgradeVerification = viewModel::upgradeVerification
                    )
                }

                composable(
                    route = ROUTE_CHAT,
                    arguments = listOf(navArgument("circleId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val circleId = backStackEntry.arguments?.getString("circleId") ?: ""
                    val circleWithMembers = state.allCircles.firstOrNull { it.circle.id == circleId }
                    val messages by viewModel.observeMessagesForCircle(circleId)
                        .collectAsStateWithLifecycle(initialValue = emptyList())

                    CircleChatScreen(
                        circleWithMembers = circleWithMembers,
                        currentUser = state.currentUser,
                        messages = messages,
                        onBack = { navController.popBackStack() },
                        onSendMessage = { text, type ->
                            viewModel.sendChatMessage(circleId, text, type)
                        },
                        onReactMessage = viewModel::reactToMessage,
                        onCheckIn = { note -> viewModel.checkInToCircle(circleId, note) },
                        onSettlePatungan = { method -> viewModel.settlePatungan(circleId, method) },
                        onReportMessage = { msg, reason ->
                            viewModel.reportMessage(circleId, msg, reason)
                        },
                        onLeaveCircle = { viewModel.leaveCircle(circleId) }
                    )
                }
            }
        }
    }

    if (showCityModal) {
        CityPickerModalSheet(
            selectedCity = state.selectedCity,
            onSelectCity = viewModel::selectCity,
            onAutoDetectClick = {
                val hasPerm = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPerm) {
                    try {
                        LocationServices.getFusedLocationProviderClient(context)
                            .lastLocation
                            .addOnSuccessListener { loc ->
                                if (loc != null) {
                                    viewModel.autoDetectCity(loc.latitude, loc.longitude)
                                } else {
                                    viewModel.selectCity("Batu")
                                }
                            }
                            .addOnFailureListener { viewModel.selectCity("Batu") }
                    } catch (_: SecurityException) {
                        viewModel.selectCity("Batu")
                    }
                } else {
                    detectLocationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            },
            onDismiss = { showCityModal = false }
        )
    }

    if (showCreateSheet) {
        CreateCircleSheet(
            currentUser = state.currentUser,
            initialCity = state.selectedCity,
            onDismiss = { showCreateSheet = false },
            onPublish = { emoji, title, desc, city, loc, timeLabel, mins, cat, maxSpots, patungan, patunganLabel ->
                viewModel.createCircle(
                    emoji = emoji,
                    title = title,
                    description = desc,
                    cityName = city,
                    microLocation = loc,
                    timeLabel = timeLabel,
                    startsInMinutes = mins,
                    categoryId = cat,
                    maxSpots = maxSpots,
                    patunganPerPersonIdr = patungan,
                    patunganLabel = patunganLabel
                ) { newCircleId ->
                    showCreateSheet = false
                    navController.navigate("circle_chat/$newCircleId")
                }
            }
        )
    }
}
