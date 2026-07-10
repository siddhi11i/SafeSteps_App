package com.example

import android.Manifest
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SafeBackground
import com.example.ui.theme.SafePurple
import com.example.ui.theme.SafeSurface
import com.example.ui.theme.OnSafeTextMuted
import com.example.ui.viewmodel.AuthState
import com.example.ui.viewmodel.SafeStepsViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SafeStepsViewModel by viewModels()

    @android.annotation.SuppressLint("InvalidFragmentVersionForActivityResult")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Launch essential safety permissions at startup
        val permissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val micGranted = permissions[Manifest.permission.RECORD_AUDIO] ?: false
            val gpsGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
            Log.d("SafeSteps", "Permissions Callback - Mic: $micGranted, Location: $gpsGranted")
            
            // Re-fetch location or initialize voice trigger if granted
            if (gpsGranted) {
                viewModel.fetchCurrentLocation()
            }
            if (micGranted && viewModel.userProfile.value.voiceTriggerEnabled) {
                viewModel.startVoiceTrigger()
            }
        }

        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        setContent {
            MyApplicationTheme {
                val authState by viewModel.authState.collectAsState()
                
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SafeBackground
                ) {
                    when (authState) {
                        is AuthState.Success -> {
                            SafeStepsAppMainContainer(viewModel)
                        }
                        is AuthState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(SafeBackground),
                                contentAlignment = androidx.compose.ui.Alignment.Center
                            ) {
                                CircularProgressIndicator(color = SafePurple)
                            }
                        }
                        else -> {
                            var showRegister by remember { mutableStateOf(false) }
                            if (showRegister) {
                                RegisterScreen(
                                    viewModel = viewModel,
                                    onNavigateToLogin = { showRegister = false },
                                    onRegisterSuccess = { showRegister = false }
                                )
                            } else {
                                LoginScreen(
                                    viewModel = viewModel,
                                    onNavigateToRegister = { showRegister = true },
                                    onLoginSuccess = {}
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

enum class SafeStepsTab {
    DASHBOARD,
    MAP,
    CONTACTS,
    PROFILE
}

@Composable
fun SafeStepsAppMainContainer(viewModel: SafeStepsViewModel) {
    var activeTab by remember { mutableStateOf(SafeStepsTab.DASHBOARD) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = SafeSurface,
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                NavigationBarItem(
                    selected = activeTab == SafeStepsTab.DASHBOARD,
                    onClick = { activeTab = SafeStepsTab.DASHBOARD },
                    icon = { Icon(Icons.Default.GppGood, contentDescription = "SOS") },
                    label = { Text("Dashboard") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = SafePurple,
                        unselectedIconColor = OnSafeTextMuted,
                        unselectedTextColor = OnSafeTextMuted
                    ),
                    modifier = Modifier.testTag("nav_dashboard_tab")
                )
                NavigationBarItem(
                    selected = activeTab == SafeStepsTab.MAP,
                    onClick = { activeTab = SafeStepsTab.MAP },
                    icon = { Icon(Icons.Default.Map, contentDescription = "Map") },
                    label = { Text("Safe Route") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = SafePurple,
                        unselectedIconColor = OnSafeTextMuted,
                        unselectedTextColor = OnSafeTextMuted
                    ),
                    modifier = Modifier.testTag("nav_map_tab")
                )
                NavigationBarItem(
                    selected = activeTab == SafeStepsTab.CONTACTS,
                    onClick = { activeTab = SafeStepsTab.CONTACTS },
                    icon = { Icon(Icons.Default.Contacts, contentDescription = "Contacts") },
                    label = { Text("Contacts") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = SafePurple,
                        unselectedIconColor = OnSafeTextMuted,
                        unselectedTextColor = OnSafeTextMuted
                    ),
                    modifier = Modifier.testTag("nav_contacts_tab")
                )
                NavigationBarItem(
                    selected = activeTab == SafeStepsTab.PROFILE,
                    onClick = { activeTab = SafeStepsTab.PROFILE },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = SafePurple,
                        unselectedIconColor = OnSafeTextMuted,
                        unselectedTextColor = OnSafeTextMuted
                    ),
                    modifier = Modifier.testTag("nav_profile_tab")
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                SafeStepsTab.DASHBOARD -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToContacts = { activeTab = SafeStepsTab.CONTACTS }
                )
                SafeStepsTab.MAP -> MapScreen(viewModel = viewModel)
                SafeStepsTab.CONTACTS -> ContactsScreen(viewModel = viewModel)
                SafeStepsTab.PROFILE -> ProfileScreen(
                    viewModel = viewModel,
                    onLogout = { viewModel.logout() }
                )
            }
        }
    }
}
