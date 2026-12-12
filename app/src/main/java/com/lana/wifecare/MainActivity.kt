package com.lana.wifecare

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lana.wifecare.navigation.AppRoute
import com.lana.wifecare.navigation.NavItem
import com.lana.wifecare.navigation.navItems
import com.lana.wifecare.theme.CardBackground
import com.lana.wifecare.theme.RosePrimary
import com.lana.wifecare.theme.RoseSoft
import com.lana.wifecare.theme.SurfaceBackground
import com.lana.wifecare.theme.TextMuted
import com.lana.wifecare.theme.TextPrimary
import com.lana.wifecare.theme.WifeCareTheme
import com.lana.wifecare.ui.AnniversaryScreen
import com.lana.wifecare.ui.CycleTrackerScreen
import com.lana.wifecare.ui.DashboardScreen
import com.lana.wifecare.ui.OnboardingScreen
import com.lana.wifecare.ui.RomanticToolkitScreen
import com.lana.wifecare.ui.SettingsScreen
import com.lana.wifecare.ui.WifeProfileScreen
import com.lana.wifecare.viewmodel.MainViewModel
import com.lana.wifecare.viewmodel.ThemeMode
import com.lana.wifecare.security.AppLockManager
import com.lana.wifecare.security.PrivacyPreferences

class MainActivity : FragmentActivity() {
    private var backgroundAtMillis = 0L
    private var promptShowing = false
    private var unlockAction: (() -> Unit)? = null
    private var lockAction: (() -> Unit)? = null

    private fun applySecureFlag(enabled: Boolean) {
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    private fun isLockedBySetting(): Boolean = PrivacyPreferences.isAppLockEnabled(this)

    private fun showBiometricPrompt(onUnlocked: () -> Unit) {
        if (promptShowing) return
        promptShowing = true
        unlockAction = onUnlocked
        val authenticators = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        } else {
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        }
        val promptInfoBuilder = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Mở khóa Lana")
            .setSubtitle("Xác thực sinh trắc học hoặc mã PIN thiết bị")
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            promptInfoBuilder.setAllowedAuthenticators(authenticators)
        } else {
            promptInfoBuilder.setDeviceCredentialAllowed(true)
        }
        val prompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    promptShowing = false
                    backgroundAtMillis = 0L
                    unlockAction?.invoke()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    promptShowing = false
                }

                override fun onAuthenticationFailed() {
                    // Keep the prompt available for another attempt.
                }
            }
        )
        prompt.authenticate(promptInfoBuilder.build())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        applySecureFlag(PrivacyPreferences.isFlagSecureEnabled(this))

        setContent {
            val locked = remember { mutableStateOf(isLockedBySetting()) }
            unlockAction = { locked.value = false }
            lockAction = { locked.value = true }
            val mainViewModel: MainViewModel = viewModel()
            val themeMode by mainViewModel.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            WifeCareTheme(darkTheme = darkTheme) {
                if (locked.value) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("🔒 Lana đã khóa", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { showBiometricPrompt { locked.value = false } }) {
                                Text("Mở khóa")
                            }
                        }
                    }
                } else {
                    WifeCareApp(
                        mainViewModel = mainViewModel,
                        onSecureFlagChanged = ::applySecureFlag
                    )
                }
            }
        }

        if (isLockedBySetting()) {
            backgroundAtMillis = 0L
        }
    }

    override fun onResume() {
        super.onResume()
        if (isLockedBySetting()) {
            val now = System.currentTimeMillis()
            val shouldLock = AppLockManager.shouldLock(
                enabled = true,
                backgroundAtMillis = backgroundAtMillis,
                resumedAtMillis = now,
                timeoutSeconds = PrivacyPreferences.lockTimeoutSeconds(this)
            )
            if (shouldLock) {
                // The state is set by Compose; trigger prompt when UI is ready.
                window.decorView.post {
                    val lockedEnabled = PrivacyPreferences.isAppLockEnabled(this)
                    if (lockedEnabled) {
                        lockAction?.invoke()
                        showBiometricPrompt { unlockAction?.invoke() }
                    }
                }
            }
        }
    }

    override fun onStop() {
        if (isLockedBySetting()) backgroundAtMillis = System.currentTimeMillis()
        super.onStop()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifeCareApp(mainViewModel: MainViewModel = viewModel(), onSecureFlagChanged: (Boolean) -> Unit = {}) {
    val isOnboardingDone by mainViewModel.isOnboardingDone.collectAsStateWithLifecycle()
    if (!isOnboardingDone) {
        OnboardingScreen(onFinish = { mainViewModel.completeOnboarding() })
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoute.DASHBOARD
    val profile by mainViewModel.profile.collectAsStateWithLifecycle()

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val screenTitle = when (currentRoute) {
        AppRoute.DASHBOARD   -> "Trang chủ"
        AppRoute.PROFILE     -> "Vợ yêu"
        AppRoute.CYCLE       -> "Chu kỳ"
        AppRoute.ANNIVERSARY -> "Kỷ niệm"
        AppRoute.TOOLKIT     -> "Bí kíp"
        AppRoute.SETTINGS    -> "Cài đặt"
        else                 -> "Lana"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = screenTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Trợ thủ yêu vợ của bạn ❤️",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    IconButton(onClick = { navigateTo(AppRoute.SETTINGS) }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Cài đặt",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("♥", fontSize = 16.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            )
        },
        bottomBar = {
            WifeCareBottomBar(
                currentRoute = currentRoute,
                onNavigate = { route -> navigateTo(route) }
            )
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.DASHBOARD,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            composable(AppRoute.DASHBOARD) {
                DashboardScreen(
                    profile = profile,
                    onNavigateToCycle = { navigateTo(AppRoute.CYCLE) },
                    onNavigateToProfile = { navigateTo(AppRoute.PROFILE) },
                    onNavigateToAnniversary = { navigateTo(AppRoute.ANNIVERSARY) },
                    onNavigateToToolkit = { navigateTo(AppRoute.TOOLKIT) }
                )
            }
            composable(AppRoute.PROFILE) {
                WifeProfileScreen(
                    profile = profile,
                    onProfileUpdated = { updated -> mainViewModel.updateProfile(updated) }
                )
            }
            composable(AppRoute.CYCLE) {
                CycleTrackerScreen(profile = profile)
            }
            composable(AppRoute.ANNIVERSARY) {
                AnniversaryScreen(profile = profile)
            }
            composable(AppRoute.TOOLKIT) {
                RomanticToolkitScreen(profile = profile)
            }
            composable(AppRoute.SETTINGS) {
                SettingsScreen(
                    onThemeChanged = { mode -> mainViewModel.setThemeMode(mode) },
                    onDataChanged = { mainViewModel.reloadAll() },
                    onSecureFlagChanged = onSecureFlagChanged
                )
            }
        }
    }
}

@Composable
fun WifeCareBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp
    ) {
        navItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = {
                    if (selected) {
                        Icon(
                            imageVector = item.iconSelected,
                            contentDescription = item.label
                        )
                    } else {
                        Icon(
                            imageVector = item.iconUnselected,
                            contentDescription = item.label
                        )
                    }
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
