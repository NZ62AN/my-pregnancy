package com.abidarteam

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.abidarteam.reminder.WeeklyPhotoReminderWorker
import com.abidarteam.ui.AppStrings
import com.abidarteam.ui.BabyAge
import com.abidarteam.ui.EnglishStrings
import com.abidarteam.ui.PersianStrings
import com.abidarteam.ui.PregnancyViewModel
import com.abidarteam.ui.UserMode
import com.abidarteam.ui.VazirmatnFontFamily
import com.abidarteam.ui.calculateBabyAge
import com.abidarteam.ui.components.MarketRatingDialog
import com.abidarteam.ui.components.SettingsDialog
import com.abidarteam.ui.formatLocalizedDate
import com.abidarteam.ui.screens.AlbumScreen
import com.abidarteam.ui.screens.GhostCameraScreen
import com.abidarteam.ui.screens.ModeSelectionScreen
import com.abidarteam.ui.screens.TimeLapsePlayerScreen
import com.abidarteam.ui.theme.BabyPalette
import com.abidarteam.ui.theme.LocalAppPalette
import com.abidarteam.ui.theme.MyApplicationTheme
import com.abidarteam.ui.theme.PregnancyPalette
import com.abidarteam.ui.theme.TelegramBlue
import com.abidarteam.ui.theme.TrackGrey
import com.abidarteam.ui.toPersianNumbers
import com.faridsolgi.persiandatepicker.PersianDatePickerDialog
import org.joda.time.Days
import org.joda.time.LocalDate
import java.util.Calendar
import kotlin.math.roundToInt

enum class AppRoute {
    HOME,
    ALBUM,
    CAMERA,
    TIMELAPSE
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
fun CalendarClockIcon() {
    val palette = LocalAppPalette.current
    Box(
        modifier = Modifier
            .size(64.dp)
            .background(palette.primary, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(36.dp)) {
            val strokeWidth = 3.dp.toPx()
            val primaryColor = Color.White

            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(0f, 6.dp.toPx()),
                size = Size(size.width, size.height - 6.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                style = Stroke(width = strokeWidth)
            )

            drawLine(
                color = primaryColor,
                start = Offset(6.dp.toPx(), 0f),
                end = Offset(6.dp.toPx(), 9.dp.toPx()),
                strokeWidth = strokeWidth * 1.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = primaryColor,
                start = Offset(size.width - 6.dp.toPx(), 0f),
                end = Offset(size.width - 6.dp.toPx(), 9.dp.toPx()),
                strokeWidth = strokeWidth * 1.5f,
                cap = StrokeCap.Round
            )

            drawLine(
                color = primaryColor,
                start = Offset(0f, 14.dp.toPx()),
                end = Offset(size.width, 14.dp.toPx()),
                strokeWidth = strokeWidth
            )

            drawRect(
                color = primaryColor,
                topLeft = Offset(6.dp.toPx(), 20.dp.toPx()),
                size = Size(4.dp.toPx(), 4.dp.toPx())
            )
            drawRect(
                color = primaryColor,
                topLeft = Offset(14.dp.toPx(), 20.dp.toPx()),
                size = Size(4.dp.toPx(), 4.dp.toPx())
            )
            drawRect(
                color = primaryColor,
                topLeft = Offset(6.dp.toPx(), 28.dp.toPx()),
                size = Size(4.dp.toPx(), 4.dp.toPx())
            )

            val clockRadius = 8.dp.toPx()
            val clockCenter = Offset(size.width - 2.dp.toPx(), size.height - 2.dp.toPx())
            drawCircle(
                color = palette.primary,
                radius = clockRadius + 2.dp.toPx(),
                center = clockCenter
            )
            drawCircle(
                color = primaryColor,
                radius = clockRadius,
                center = clockCenter,
                style = Stroke(width = strokeWidth)
            )
            drawLine(
                color = primaryColor,
                start = clockCenter,
                end = Offset(clockCenter.x, clockCenter.y - clockRadius * 0.6f),
                strokeWidth = strokeWidth * 0.8f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = primaryColor,
                start = clockCenter,
                end = Offset(clockCenter.x + clockRadius * 0.4f, clockCenter.y),
                strokeWidth = strokeWidth * 0.8f,
                cap = StrokeCap.Round
            )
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

    var showSettingsDialog by remember { mutableStateOf(false) }
    var hasRated by remember { mutableStateOf(pref.getBoolean("has_rated", false)) }
    val appLaunchCount = remember { pref.getInt("app_launch_count", 1) }
    var showRatingDialog by remember { mutableStateOf(false) }

    val backStack = remember { mutableStateListOf(AppRoute.HOME) }
    val currentRoute = backStack.lastOrNull() ?: AppRoute.HOME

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
            // Reset stack to HOME since Album/Camera/TimeLapse are only for Baby mode
            backStack.clear()
            backStack.add(AppRoute.HOME)
        } else if (isInitialSelection || !hadBabyDate) {
            promptBabyBirthDatePicker = true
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

    // First-launch Mode Selection Screen
    val activeMode = userMode
    if (activeMode == null) {
        CompositionLocalProvider(
            LocalLayoutDirection provides layoutDirection,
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

    BackHandler(
        enabled = currentRoute == AppRoute.HOME &&
            !hasRated &&
            appLaunchCount >= 3 &&
            !showRatingDialog &&
            !showSettingsDialog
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

            if (showSettingsDialog) {
                SettingsDialog(
                    userMode = activeMode,
                    languageSetting = languageSetting,
                    calendarTypeSetting = calendarTypeSetting,
                    reminderEnabled = reminderEnabled,
                    reminderFrequency = reminderFrequency,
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
                    onReminderChanged = { enabled, cadence ->
                        viewModel.updateReminderSettings(enabled, cadence)
                    },
                    onDismiss = { showSettingsDialog = false },
                    strings = strings,
                    isFarsi = isFarsi,
                    fontFamily = currentFontFamily
                )
            }

            when (if (activeMode == UserMode.BABY) currentRoute else AppRoute.HOME) {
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

                AppRoute.ALBUM -> {
                    AlbumScreen(
                        frames = frames,
                        babyBirthGy = babyGy,
                        babyBirthGm = babyGm,
                        babyBirthGd = babyGd,
                        reminderEnabled = reminderEnabled,
                        reminderFrequency = reminderFrequency,
                        isJalali = isJalali,
                        isFarsi = isFarsi,
                        strings = strings,
                        fontFamily = currentFontFamily,
                        onReminderChanged = { enabled, cadence ->
                            viewModel.updateReminderSettings(enabled, cadence)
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

                AppRoute.HOME -> {
                    HomeScreenContent(
                        modifier = modifier,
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
                        onOpenSettings = { showSettingsDialog = true },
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
            }
        }
    }
}

@Composable
private fun HomeScreenContent(
    modifier: Modifier,
    userMode: UserMode,
    primaryGy: Int,
    primaryGm: Int,
    primaryGd: Int,
    currentGy: Int,
    currentGm: Int,
    currentGd: Int,
    calculatedWeek: Int,
    calculatedDays: Int,
    pregnancyProgress: Float,
    babyAge: BabyAge,
    isJalali: Boolean,
    isFarsi: Boolean,
    strings: AppStrings,
    fontFamily: FontFamily,
    autoOpenPrimaryDatePicker: Boolean,
    onAutoOpenConsumed: () -> Unit,
    onPrimaryDateUpdated: (Int, Int, Int) -> Unit,
    onCurrentDateUpdated: (Int, Int, Int) -> Unit,
    onOpenSettings: () -> Unit,
    onPlayTimeLapseClick: () -> Unit,
    onOpenAlbumClick: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalAppPalette.current
    val isBabyMode = userMode == UserMode.BABY

    val headerTitle = if (isBabyMode) strings.babyTitle else strings.title
    val primaryDateTitle = if (isBabyMode) strings.babyBirthDateTitle else strings.startDateTitle
    val displayPrimaryDateText = formatLocalizedDate(primaryGy, primaryGm, primaryGd, isJalali, isFarsi)
    val displayCurrentDateText = formatLocalizedDate(currentGy, currentGm, currentGd, isJalali, isFarsi)

    fun openPrimaryDatePicker() {
        if (isJalali) {
            try {
                val initialPersian = JalaliCalendar.gregorianToJalali(primaryGy, primaryGm, primaryGd)
                PersianDatePickerDialog(context)
                    .setTitle(primaryDateTitle)
                    .setInitialDate(initialPersian.year, initialPersian.month, initialPersian.day)
                    .setPositiveButtonString(strings.confirm)
                    .setNegativeButton(strings.cancel)
                    .setTodayButton(strings.today)
                    .setTodayButtonVisible(true)
                    .setEnglish(!isFarsi)
                    .setListener(object : PersianDatePickerDialog.Listener {
                        override fun onDateSelected(date: com.faridsolgi.persiandatepicker.PersianDate) {
                            val cal = JalaliCalendar.jalaliToGregorian(date.year, date.month, date.day)
                            onPrimaryDateUpdated(
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH) + 1,
                                cal.get(Calendar.DAY_OF_MONTH)
                            )
                        }

                        override fun onDismissed() {}
                    })
                    .show()
            } catch (e: Exception) {
                Log.e("MainActivity", "DatePicker open error", e)
            }
        } else {
            android.app.DatePickerDialog(
                context,
                { _, year, month, day ->
                    onPrimaryDateUpdated(year, month + 1, day)
                },
                primaryGy,
                primaryGm - 1,
                primaryGd
            ).show()
        }
    }

    LaunchedEffect(autoOpenPrimaryDatePicker) {
        if (autoOpenPrimaryDatePicker) {
            onAutoOpenConsumed()
            openPrimaryDatePicker()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .navigationBarsPadding()
    ) {
        // 1. Header themed dynamically (Pink for Pregnant, Teal for Baby)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.primary)
                .statusBarsPadding()
                .height(64.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .testTag("btn_open_settings")
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = strings.settingsTitle,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = headerTitle,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                fontFamily = fontFamily
            )

            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(42.dp)
                    .background(Color.White, shape = CircleShape)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_preg_woman),
                    contentDescription = headerTitle,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // 2. Primary Date Row (Pregnancy Start Date OR Baby's Birth Date)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { openPrimaryDatePicker() }
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .testTag("btn_pick_date"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalendarClockIcon()
            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 20.dp)
            ) {
                Text(
                    text = primaryDateTitle,
                    fontSize = 17.sp,
                    color = Color(0xFF757575),
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Start,
                    fontFamily = fontFamily
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = displayPrimaryDateText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    textAlign = TextAlign.Start,
                    fontFamily = fontFamily
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 3. Current Date Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (isJalali) {
                        try {
                            val currentPersian = JalaliCalendar.gregorianToJalali(currentGy, currentGm, currentGd)
                            PersianDatePickerDialog(context)
                                .setTitle(strings.currentDateTitle)
                                .setInitialDate(currentPersian.year, currentPersian.month, currentPersian.day)
                                .setPositiveButtonString(strings.confirm)
                                .setNegativeButton(strings.cancel)
                                .setTodayButton(strings.today)
                                .setTodayButtonVisible(true)
                                .setEnglish(!isFarsi)
                                .setListener(object : PersianDatePickerDialog.Listener {
                                    override fun onDateSelected(date: com.faridsolgi.persiandatepicker.PersianDate) {
                                        val cal = JalaliCalendar.jalaliToGregorian(date.year, date.month, date.day)
                                        onCurrentDateUpdated(
                                            cal.get(Calendar.YEAR),
                                            cal.get(Calendar.MONTH) + 1,
                                            cal.get(Calendar.DAY_OF_MONTH)
                                        )
                                    }

                                    override fun onDismissed() {}
                                })
                                .show()
                        } catch (e: Exception) {
                            Log.e("MainActivity", "DatePicker open error", e)
                        }
                    } else {
                        android.app.DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                onCurrentDateUpdated(year, month + 1, day)
                            },
                            currentGy,
                            currentGm - 1,
                            currentGd
                        ).show()
                    }
                }
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .testTag("btn_pick_current_date"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalendarClockIcon()
            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 20.dp)
            ) {
                Text(
                    text = strings.currentDateTitle,
                    fontSize = 17.sp,
                    color = Color(0xFF757575),
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Start,
                    fontFamily = fontFamily
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = displayCurrentDateText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    textAlign = TextAlign.Start,
                    fontFamily = fontFamily
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.4f))

        // 4. Age Title (Pregnancy Age OR Baby's Age)
        val ageText = if (isBabyMode) {
            strings.babyAgeFormat(babyAge)
        } else {
            val raw = strings.pregnancyAgeFormat(calculatedWeek, calculatedDays)
            if (isFarsi) toPersianNumbers(raw) else raw
        }

        Text(
            text = ageText,
            fontSize = if (isBabyMode && ageText.length > 26) 23.sp else 27.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            fontFamily = fontFamily
        )

        Spacer(modifier = Modifier.height(22.dp))

        // 5. Progress Bar (280-day pregnancy OR baby's year milestone progress)
        val barProgress = if (isBabyMode) babyAge.progressFraction else pregnancyProgress
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .height(18.dp)
                .background(TrackGrey, shape = RoundedCornerShape(9.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(barProgress)
                    .fillMaxHeight()
                    .background(palette.primary, shape = RoundedCornerShape(9.dp))
            )
        }

        if (isBabyMode) {
            Spacer(modifier = Modifier.height(8.dp))
            val pct = (babyAge.progressFraction * 100f).roundToInt()
            Text(
                text = strings.babyYearProgressFormat(babyAge.currentYearNumber, pct),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = palette.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                fontFamily = fontFamily
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 6. Baby Mode ONLY: Time-Lapse & Photo Album action row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPlayTimeLapseClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_play_timelapse"),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.playTimeLapseButton,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onOpenAlbumClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_open_album"),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.2.dp, palette.primary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.softSurface,
                        contentColor = palette.primary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.photoAlbumButton,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        } else {
            Spacer(modifier = Modifier.height(36.dp))
        }

        // 7. Centered Circular Telegram Button
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(TelegramBlue, shape = CircleShape)
                    .clickable {
                        try {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://telegram.me/bUser_pregnancy/")
                            )
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            Toast.makeText(context, strings.telegramError, Toast.LENGTH_SHORT).show()
                        }
                    }
                    .testTag("btn_telegram"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Telegram Link",
                    modifier = Modifier
                        .size(28.dp)
                        .graphicsLayer(rotationZ = -35f),
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.6f))
    }
}
