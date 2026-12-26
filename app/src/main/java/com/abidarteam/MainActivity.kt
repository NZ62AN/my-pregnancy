package com.abidarteam

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.abidarteam.reminder.WeeklyPhotoReminderWorker
import com.abidarteam.ui.EnglishStrings
import com.abidarteam.ui.PersianStrings
import com.abidarteam.ui.PregnancyViewModel
import com.abidarteam.ui.UserMode
import com.abidarteam.ui.VazirmatnFontFamily
import com.abidarteam.ui.calculateBabyAge
import com.abidarteam.ui.components.MarketRatingDialog
import com.abidarteam.ui.screens.AlbumScreen
import com.abidarteam.ui.screens.GhostCameraScreen
import com.abidarteam.ui.screens.HiddifyHomeScreen
import com.abidarteam.ui.screens.ModeSelectionScreen
import com.abidarteam.ui.screens.SettingsScreen
import com.abidarteam.ui.screens.TimeLapsePlayerScreen
import com.abidarteam.ui.theme.BabyPalette
import com.abidarteam.ui.theme.LocalAppPalette
import com.abidarteam.ui.theme.MyApplicationTheme
import com.abidarteam.ui.theme.PregnancyPalette
import org.joda.time.Days
import org.joda.time.LocalDate
import java.util.Calendar

enum class AppRoute {
    HOME,
    ALBUM,
    CAMERA,
    TIMELAPSE
}

enum class MainTab {
    HOME,
    SETTINGS
}

class MainActivity : ComponentActivity() {

    private var deepLinkRoute = mutableStateOf<AppRoute?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            val pref = getSharedPreferences("prefs", Context.MODE_PRIVATE)
            val currentCount = pref.getInt("app_launch_count", 0) + 1
            pref.edit().putInt("app_launch_count", currentCount).apply()
            handleDeepLinkIntent(intent)
        }
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    PregnancyTrackerApp(
                        modifier = Modifier.padding(innerPadding),
                        pendingDeepLink = deepLinkRoute.value,
                        onDeepLinkConsumed = { deepLinkRoute.value = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        val target = intent?.getStringExtra(WeeklyPhotoReminderWorker.EXTRA_OPEN_SCREEN)
        if (target == WeeklyPhotoReminderWorker.SCREEN_CAMERA) {
            deepLinkRoute.value = AppRoute.CAMERA
            intent.removeExtra(WeeklyPhotoReminderWorker.EXTRA_OPEN_SCREEN)
        }
    }
}

@Composable
fun PregnancyTrackerApp(
    modifier: Modifier = Modifier,
    pendingDeepLink: AppRoute? = null,
    onDeepLinkConsumed: () -> Unit = {},
    viewModel: PregnancyViewModel = viewModel()
) {
    val context = LocalContext.current
    val pref = remember { context.getSharedPreferences("prefs", Context.MODE_PRIVATE) }

    var languageSetting by remember { mutableStateOf(pref.getString("language", "fa") ?: "fa") }
    var calendarTypeSetting by remember { mutableStateOf(pref.getString("calendar_type", "jalali") ?: "jalali") }
    var fontScaleSetting by remember {
        mutableFloatStateOf(pref.getFloat("font_scale", 1.0f).coerceIn(0.90f, 1.16f))
    }
    var userMode by remember { mutableStateOf(UserMode.fromPref(pref.getString(UserMode.KEY_USER_MODE, null))) }
    var promptBabyBirthDatePicker by remember { mutableStateOf(false) }

    val isFarsi = languageSetting == "fa"
    val isJalali = calendarTypeSetting == "jalali"
    val strings = if (isFarsi) PersianStrings else EnglishStrings
    val currentFontFamily = if (isFarsi) VazirmatnFontFamily else FontFamily.SansSerif

    // Legacy pregnancy date migration
    if (pref.contains("myYear") && !pref.contains("g_year")) {
        val oldJy = pref.getInt("myYear", 1402)
        val oldJm = pref.getInt("myMonth", 3)
        val oldJd = pref.getInt("myDay", 3)
        try {
            val oldCal = JalaliCalendar.jalaliToGregorian(oldJy, oldJm, oldJd)
            pref.edit().apply {
                putInt("g_year", oldCal.get(Calendar.YEAR))
                putInt("g_month", oldCal.get(Calendar.MONTH) + 1)
                putInt("g_day", oldCal.get(Calendar.DAY_OF_MONTH))
                apply()
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Conversion error", e)
        }
    }

    if (!pref.contains("g_year")) {
        val defaultCal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -86)
        }
        pref.edit().apply {
            putInt("g_year", defaultCal.get(Calendar.YEAR))
            putInt("g_month", defaultCal.get(Calendar.MONTH) + 1)
            putInt("g_day", defaultCal.get(Calendar.DAY_OF_MONTH))
            apply()
        }
    }

    // Default baby birth date to 60 days ago if never set
    if (!pref.contains(UserMode.KEY_BABY_G_YEAR)) {
        val defaultBabyCal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -60)
        }
        pref.edit().apply {
            putInt(UserMode.KEY_BABY_G_YEAR, defaultBabyCal.get(Calendar.YEAR))
            putInt(UserMode.KEY_BABY_G_MONTH, defaultBabyCal.get(Calendar.MONTH) + 1)
            putInt(UserMode.KEY_BABY_G_DAY, defaultBabyCal.get(Calendar.DAY_OF_MONTH))
            apply()
        }
    }

    var startGy by remember { mutableIntStateOf(pref.getInt("g_year", 2026)) }
    var startGm by remember { mutableIntStateOf(pref.getInt("g_month", 6)) }
    var startGd by remember { mutableIntStateOf(pref.getInt("g_day", 1)) }

    var babyGy by remember { mutableIntStateOf(pref.getInt(UserMode.KEY_BABY_G_YEAR, 2026)) }
    var babyGm by remember { mutableIntStateOf(pref.getInt(UserMode.KEY_BABY_G_MONTH, 10)) }
    var babyGd by remember { mutableIntStateOf(pref.getInt(UserMode.KEY_BABY_G_DAY, 1)) }

    val todayCal = remember { Calendar.getInstance() }
    var currentGy by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var currentGm by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH) + 1) }
    var currentGd by remember { mutableIntStateOf(todayCal.get(Calendar.DAY_OF_MONTH)) }

    var hasRated by remember { mutableStateOf(pref.getBoolean("has_rated", false)) }
    val appLaunchCount = remember { pref.getInt("app_launch_count", 1) }
    var showRatingDialog by remember { mutableStateOf(false) }

    val backStack = remember { mutableStateListOf(AppRoute.HOME) }
    val currentRoute = backStack.lastOrNull() ?: AppRoute.HOME
    var selectedTab by remember { mutableStateOf(MainTab.HOME) }

    fun navigateTo(route: AppRoute) {
        if (backStack.lastOrNull() != route) {
            backStack.add(route)
        }
    }

    fun popBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun applyUserMode(selected: UserMode, isInitialSelection: Boolean) {
        val hadBabyDate = pref.contains("${UserMode.KEY_BABY_G_YEAR}_user_set")
        userMode = selected
        pref.edit().putString(UserMode.KEY_USER_MODE, selected.prefValue).apply()
        viewModel.syncReminderForMode(selected)

        if (selected == UserMode.PREGNANT) {
            backStack.clear()
            backStack.add(AppRoute.HOME)
        } else if (isInitialSelection || !hadBabyDate) {
            promptBabyBirthDatePicker = true
            selectedTab = MainTab.HOME
        }
    }

    LaunchedEffect(pendingDeepLink) {
        if (pendingDeepLink != null) {
            if (userMode != UserMode.BABY) {
                userMode = UserMode.BABY
                pref.edit().putString(UserMode.KEY_USER_MODE, UserMode.BABY.prefValue).apply()
            }
            backStack.clear()
            backStack.add(AppRoute.HOME)
            selectedTab = MainTab.HOME
            if (pendingDeepLink != AppRoute.HOME) {
                backStack.add(pendingDeepLink)
            }
            onDeepLinkConsumed()
        }
    }

    val frames by viewModel.frames.collectAsStateWithLifecycle()
    val latestFrame by viewModel.latestFrame.collectAsStateWithLifecycle()
    val reminderEnabled by viewModel.reminderEnabled.collectAsStateWithLifecycle()
    val reminderFrequency by viewModel.reminderFrequency.collectAsStateWithLifecycle()
    val reminderHour by viewModel.reminderHour.collectAsStateWithLifecycle()
    val reminderMinute by viewModel.reminderMinute.collectAsStateWithLifecycle()
    val videoExportState by viewModel.videoExportState.collectAsStateWithLifecycle()

    val layoutDirection = if (isFarsi) LayoutDirection.Rtl else LayoutDirection.Ltr
    val defaultTypography = MaterialTheme.typography
    val customTypography = remember(isFarsi) {
        if (isFarsi) {
            androidx.compose.material3.Typography(
                displayLarge = defaultTypography.displayLarge.copy(fontFamily = VazirmatnFontFamily),
                displayMedium = defaultTypography.displayMedium.copy(fontFamily = VazirmatnFontFamily),
                displaySmall = defaultTypography.displaySmall.copy(fontFamily = VazirmatnFontFamily),
                headlineLarge = defaultTypography.headlineLarge.copy(fontFamily = VazirmatnFontFamily),
                headlineMedium = defaultTypography.headlineMedium.copy(fontFamily = VazirmatnFontFamily),
                headlineSmall = defaultTypography.headlineSmall.copy(fontFamily = VazirmatnFontFamily),
                titleLarge = defaultTypography.titleLarge.copy(fontFamily = VazirmatnFontFamily),
                titleMedium = defaultTypography.titleMedium.copy(fontFamily = VazirmatnFontFamily),
                titleSmall = defaultTypography.titleSmall.copy(fontFamily = VazirmatnFontFamily),
                bodyLarge = defaultTypography.bodyLarge.copy(fontFamily = VazirmatnFontFamily),
                bodyMedium = defaultTypography.bodyMedium.copy(fontFamily = VazirmatnFontFamily),
                bodySmall = defaultTypography.bodySmall.copy(fontFamily = VazirmatnFontFamily),
                labelLarge = defaultTypography.labelLarge.copy(fontFamily = VazirmatnFontFamily),
                labelMedium = defaultTypography.labelMedium.copy(fontFamily = VazirmatnFontFamily),
                labelSmall = defaultTypography.labelSmall.copy(fontFamily = VazirmatnFontFamily)
            )
        } else {
            defaultTypography
        }
    }

    val baseDensity = LocalDensity.current
    val effectiveFontScale = (baseDensity.fontScale * fontScaleSetting).coerceIn(0.85f, 1.25f)
    val scaledDensity = remember(baseDensity.density, effectiveFontScale) {
        Density(density = baseDensity.density, fontScale = effectiveFontScale)
    }

    // First-launch Mode Selection Screen
    val activeMode = userMode
    if (activeMode == null) {
        CompositionLocalProvider(
            LocalLayoutDirection provides layoutDirection,
            LocalDensity provides scaledDensity,
            LocalAppPalette provides PregnancyPalette
        ) {
            MaterialTheme(typography = customTypography) {
                ModeSelectionScreen(
                    isFarsi = isFarsi,
                    strings = strings,
                    fontFamily = currentFontFamily,
                    onToggleLanguage = {
                        val nextLang = if (isFarsi) "en" else "fa"
                        languageSetting = nextLang
                        pref.edit().putString("language", nextLang).apply()
                    },
                    onSelectMode = { chosen ->
                        applyUserMode(chosen, isInitialSelection = true)
                    }
                )
            }
        }
        return
    }

    val activePalette = if (activeMode == UserMode.BABY) BabyPalette else PregnancyPalette

    // Back press on Settings tab returns to Home tab
    BackHandler(enabled = currentRoute == AppRoute.HOME && selectedTab == MainTab.SETTINGS) {
        selectedTab = MainTab.HOME
    }

    // Back press on Home tab triggers exit rating dialog on 3rd+ launch
    BackHandler(
        enabled = currentRoute == AppRoute.HOME &&
            selectedTab == MainTab.HOME &&
            !hasRated &&
            appLaunchCount >= 3 &&
            !showRatingDialog
    ) {
        showRatingDialog = true
    }

    val calculatedWeekAndDay = remember(startGy, startGm, startGd, currentGy, currentGm, currentGd) {
        try {
            val startDate = LocalDate(startGy, startGm, startGd)
            val endDate = LocalDate(currentGy, currentGm, currentGd)
            val totalDays = Days.daysBetween(startDate, endDate).days
            if (totalDays >= 0) {
                val inclusiveDays = totalDays + 1
                Triple(inclusiveDays / 7, inclusiveDays % 7, (inclusiveDays / 280.0f).coerceIn(0f, 1f))
            } else {
                Triple(0, 0, 0f)
            }
        } catch (_: Exception) {
            Triple(0, 0, 0f)
        }
    }

    val babyAge = remember(babyGy, babyGm, babyGd, currentGy, currentGm, currentGd) {
        calculateBabyAge(babyGy, babyGm, babyGd, currentGy, currentGm, currentGd)
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalDensity provides scaledDensity,
        LocalAppPalette provides activePalette
    ) {
        MaterialTheme(typography = customTypography) {
            if (showRatingDialog) {
                MarketRatingDialog(
                    strings = strings,
                    fontFamily = currentFontFamily,
                    onRated = {
                        hasRated = true
                        pref.edit().putBoolean("has_rated", true).apply()
                        showRatingDialog = false
                    },
                    onExitApp = {
                        pref.edit().putInt("app_launch_count", 0).apply()
                        showRatingDialog = false
                    },
                    onDismiss = { showRatingDialog = false }
                )
            }

            val effectiveRoute = if (activeMode == UserMode.BABY) currentRoute else AppRoute.HOME
            when (effectiveRoute) {
                AppRoute.CAMERA -> {
                    GhostCameraScreen(
                        latestFrame = latestFrame,
                        captureGy = currentGy,
                        captureGm = currentGm,
                        captureGd = currentGd,
                        babyAge = babyAge,
                        isJalali = isJalali,
                        isFarsi = isFarsi,
                        strings = strings,
                        fontFamily = currentFontFamily,
                        onSaveCapturedFile = { tempFile, note, onDone ->
                            viewModel.saveCapturedPhoto(
                                sourceFile = tempFile,
                                birthGy = babyGy,
                                birthGm = babyGm,
                                birthGd = babyGd,
                                captureGy = currentGy,
                                captureGm = currentGm,
                                captureGd = currentGd,
                                note = note
                            ) { result ->
                                onDone()
                                if (result.isSuccess) {
                                    Toast.makeText(context, strings.photoSavedToast, Toast.LENGTH_SHORT).show()
                                    popBack()
                                    if (backStack.lastOrNull() == AppRoute.HOME) {
                                        navigateTo(AppRoute.ALBUM)
                                    }
                                } else {
                                    Toast.makeText(context, strings.captureErrorToast, Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onBack = { popBack() }
                    )
                }

                AppRoute.TIMELAPSE -> {
                    TimeLapsePlayerScreen(
                        frames = frames,
                        babyBirthGy = babyGy,
                        babyBirthGm = babyGm,
                        babyBirthGd = babyGd,
                        exportState = videoExportState,
                        isJalali = isJalali,
                        isFarsi = isFarsi,
                        strings = strings,
                        fontFamily = currentFontFamily,
                        onExportVideo = { speed, showWatermark ->
                            viewModel.exportTimeLapseVideo(
                                framesList = frames,
                                babyBirthGy = babyGy,
                                babyBirthGm = babyGm,
                                babyBirthGd = babyGd,
                                speedMultiplier = speed,
                                showWatermark = showWatermark,
                                isJalali = isJalali,
                                isFarsi = isFarsi,
                                strings = strings
                            )
                        },
                        onSaveTempVideoToUri = { tempFile, uri ->
                            viewModel.saveExportedVideoToUri(tempFile, uri)
                        },
                        onResetExportState = { viewModel.resetVideoExportState() },
                        onBack = { popBack() }
                    )
                }

                AppRoute.HOME, AppRoute.ALBUM -> {
                    val isHomeActive = effectiveRoute == AppRoute.ALBUM || selectedTab == MainTab.HOME
                    val isSettingsActive = effectiveRoute == AppRoute.HOME && selectedTab == MainTab.SETTINGS

                    Scaffold(
                        modifier = modifier.fillMaxSize(),
                        containerColor = Color.White,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            NavigationBar(
                                containerColor = Color(0xFFF4F6F7),
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                val navItemColors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = activePalette.primaryDark,
                                    selectedTextColor = Color(0xFF1B2424),
                                    indicatorColor = activePalette.primary.copy(alpha = 0.16f),
                                    unselectedIconColor = Color(0xFF4D5858),
                                    unselectedTextColor = Color(0xFF4D5858)
                                )

                                NavigationBarItem(
                                    selected = isHomeActive,
                                    onClick = {
                                        if (effectiveRoute == AppRoute.ALBUM) {
                                            backStack.clear()
                                            backStack.add(AppRoute.HOME)
                                        }
                                        selectedTab = MainTab.HOME
                                    },
                                    modifier = Modifier.testTag("nav_tab_home"),
                                    icon = {
                                        Icon(
                                            imageVector = if (isHomeActive) {
                                                Icons.Filled.Home
                                            } else {
                                                Icons.Outlined.Home
                                            },
                                            contentDescription = strings.navHome
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = strings.navHome,
                                            fontFamily = currentFontFamily,
                                            fontWeight = if (isHomeActive) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Medium
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = navItemColors
                                )

                                NavigationBarItem(
                                    selected = isSettingsActive,
                                    onClick = {
                                        if (effectiveRoute == AppRoute.ALBUM) {
                                            backStack.clear()
                                            backStack.add(AppRoute.HOME)
                                        }
                                        selectedTab = MainTab.SETTINGS
                                    },
                                    modifier = Modifier.testTag("nav_tab_settings"),
                                    icon = {
                                        Icon(
                                            imageVector = if (isSettingsActive) {
                                                Icons.Filled.Settings
                                            } else {
                                                Icons.Outlined.Settings
                                            },
                                            contentDescription = strings.navSettings
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = strings.navSettings,
                                            fontFamily = currentFontFamily,
                                            fontWeight = if (isSettingsActive) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Medium
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = navItemColors
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (effectiveRoute == AppRoute.ALBUM) {
                                AlbumScreen(
                                    frames = frames,
                                    babyBirthGy = babyGy,
                                    babyBirthGm = babyGm,
                                    babyBirthGd = babyGd,
                                    reminderEnabled = reminderEnabled,
                                    reminderFrequency = reminderFrequency,
                                    reminderHour = reminderHour,
                                    reminderMinute = reminderMinute,
                                    isJalali = isJalali,
                                    isFarsi = isFarsi,
                                    strings = strings,
                                    fontFamily = currentFontFamily,
                                    onReminderChanged = { enabled, cadence, hour, minute ->
                                        viewModel.updateReminderSettings(enabled, cadence, hour, minute)
                                    },
                                    onOpenCamera = { navigateTo(AppRoute.CAMERA) },
                                    onImportGalleryUri = { uri ->
                                        viewModel.importGalleryPhoto(
                                            sourceUri = uri,
                                            birthGy = babyGy,
                                            birthGm = babyGm,
                                            birthGd = babyGd,
                                            captureGy = currentGy,
                                            captureGm = currentGm,
                                            captureGd = currentGd
                                        ) { result ->
                                            Toast.makeText(
                                                context,
                                                if (result.isSuccess) strings.photoImportedToast else strings.photoImportErrorToast,
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    onOpenTimeLapse = { navigateTo(AppRoute.TIMELAPSE) },
                                    onUpdateNote = { frame, newNote ->
                                        viewModel.updateFrameNote(frame, newNote) {
                                            Toast.makeText(context, strings.noteUpdatedToast, Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onExportToGallery = { frame ->
                                        viewModel.exportFrameToGallery(frame) { result ->
                                            Toast.makeText(
                                                context,
                                                if (result.isSuccess) strings.savedToGalleryToast else strings.exportGalleryErrorToast,
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    onDeleteFrame = { frame ->
                                        viewModel.deleteFrame(frame) {
                                            Toast.makeText(context, strings.frameDeletedToast, Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onBack = { popBack() }
                                )
                            } else {
                                AnimatedContent(
                                    targetState = selectedTab,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "main_tab_transition"
                                ) { tab ->
                                when (tab) {
                                    MainTab.HOME -> {
                                        HiddifyHomeScreen(
                                            userMode = activeMode,
                                            primaryGy = if (activeMode == UserMode.BABY) babyGy else startGy,
                                            primaryGm = if (activeMode == UserMode.BABY) babyGm else startGm,
                                            primaryGd = if (activeMode == UserMode.BABY) babyGd else startGd,
                                            currentGy = currentGy,
                                            currentGm = currentGm,
                                            currentGd = currentGd,
                                            calculatedWeek = calculatedWeekAndDay.first,
                                            calculatedDays = calculatedWeekAndDay.second,
                                            pregnancyProgress = calculatedWeekAndDay.third,
                                            babyAge = babyAge,
                                            isJalali = isJalali,
                                            isFarsi = isFarsi,
                                            strings = strings,
                                            fontFamily = currentFontFamily,
                                            autoOpenPrimaryDatePicker = promptBabyBirthDatePicker && activeMode == UserMode.BABY,
                                            onAutoOpenConsumed = { promptBabyBirthDatePicker = false },
                                            onPrimaryDateUpdated = { gy, gm, gd ->
                                                if (activeMode == UserMode.BABY) {
                                                    babyGy = gy
                                                    babyGm = gm
                                                    babyGd = gd
                                                    val babyPersian = JalaliCalendar.gregorianToJalali(gy, gm, gd)
                                                    pref.edit().apply {
                                                        putInt(UserMode.KEY_BABY_G_YEAR, gy)
                                                        putInt(UserMode.KEY_BABY_G_MONTH, gm)
                                                        putInt(UserMode.KEY_BABY_G_DAY, gd)
                                                        putInt(UserMode.KEY_BABY_MY_YEAR, babyPersian.year)
                                                        putInt(UserMode.KEY_BABY_MY_MONTH, babyPersian.month)
                                                        putInt(UserMode.KEY_BABY_MY_DAY, babyPersian.day)
                                                        putBoolean("${UserMode.KEY_BABY_G_YEAR}_user_set", true)
                                                        apply()
                                                    }
                                                    Toast.makeText(context, strings.babyBirthDateChangedSuccess, Toast.LENGTH_SHORT).show()
                                                } else {
                                                    startGy = gy
                                                    startGm = gm
                                                    startGd = gd
                                                    val startPersian = JalaliCalendar.gregorianToJalali(gy, gm, gd)
                                                    pref.edit().apply {
                                                        putInt("g_year", gy)
                                                        putInt("g_month", gm)
                                                        putInt("g_day", gd)
                                                        putInt("myYear", startPersian.year)
                                                        putInt("myMonth", startPersian.month)
                                                        putInt("myDay", startPersian.day)
                                                        apply()
                                                    }
                                                    Toast.makeText(context, strings.dateChangedSuccess, Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            onCurrentDateUpdated = { gy, gm, gd ->
                                                currentGy = gy
                                                currentGm = gm
                                                currentGd = gd
                                                Toast.makeText(context, strings.currentDateChangedSuccess, Toast.LENGTH_SHORT).show()
                                            },
                                            onOpenRating = { showRatingDialog = true },
                                            onPlayTimeLapseClick = {
                                                if (frames.isNotEmpty()) {
                                                    navigateTo(AppRoute.TIMELAPSE)
                                                } else {
                                                    Toast.makeText(context, strings.noFramesYetToast, Toast.LENGTH_SHORT).show()
                                                    navigateTo(AppRoute.CAMERA)
                                                }
                                            },
                                            onOpenAlbumClick = { navigateTo(AppRoute.ALBUM) }
                                        )
                                    }

                                    MainTab.SETTINGS -> {
                                        SettingsScreen(
                                            userMode = activeMode,
                                            languageSetting = languageSetting,
                                            calendarTypeSetting = calendarTypeSetting,
                                            fontScale = fontScaleSetting,
                                            reminderEnabled = reminderEnabled,
                                            reminderFrequency = reminderFrequency,
                                            reminderHour = reminderHour,
                                            reminderMinute = reminderMinute,
                                            onModeSelected = { chosenMode ->
                                                if (chosenMode != activeMode) {
                                                    applyUserMode(chosenMode, isInitialSelection = false)
                                                }
                                            },
                                            onLanguageSelected = { lang ->
                                                languageSetting = lang
                                                pref.edit().putString("language", lang).apply()
                                            },
                                            onCalendarSelected = { cal ->
                                                calendarTypeSetting = cal
                                                pref.edit().putString("calendar_type", cal).apply()
                                            },
                                            onFontScaleSelected = { scale ->
                                                val safeScale = scale.coerceIn(0.90f, 1.16f)
                                                fontScaleSetting = safeScale
                                                pref.edit().putFloat("font_scale", safeScale).apply()
                                            },
                                            onReminderChanged = { enabled, cadence, hour, minute ->
                                                viewModel.updateReminderSettings(enabled, cadence, hour, minute)
                                            },
                                            onOpenRating = { showRatingDialog = true },
                                            strings = strings,
                                            isFarsi = isFarsi,
                                            fontFamily = currentFontFamily
                                        )
                                    }
                                }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
