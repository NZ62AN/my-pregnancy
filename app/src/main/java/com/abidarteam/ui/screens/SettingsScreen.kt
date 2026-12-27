package com.abidarteam.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChildFriendly
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt
import com.abidarteam.BuildConfig
import com.abidarteam.R
import com.abidarteam.reminder.ReminderFrequency
import com.abidarteam.ui.AppStrings
import com.abidarteam.ui.UserMode
import com.abidarteam.ui.components.ReminderConfigSection
import com.abidarteam.ui.components.getInstallerMarket
import com.abidarteam.ui.components.isPackageInstalled
import com.abidarteam.ui.formatTimeLocalized
import com.abidarteam.ui.theme.BabyTeal
import com.abidarteam.ui.theme.HotPink
import com.abidarteam.ui.theme.LocalAppPalette
import com.abidarteam.ui.toPersianNumbers
import com.abidarteam.update.AppUpdater
import com.abidarteam.update.BAZAAR_PACKAGE
import com.abidarteam.update.MYKET_PACKAGE
import com.abidarteam.update.PreferredUpdateMarket
import com.abidarteam.update.UpdateCheckState

private const val SETTINGS_TELEGRAM_URL = "https://telegram.me/bUser_pregnancy/"
private val BazaarGradientTop = Color(0xFF66C618)
private val BazaarBrandGreen = Color(0xFF30AF35)
private val BazaarGradientBottom = Color(0xFF019D4F)
private val MyketBrandBlue = Color(0xFF0E94EB)

private val FONT_SCALE_PRESETS = listOf(0.90f, 1.00f, 1.08f, 1.16f)

private fun fontScaleLabel(scale: Float, strings: AppStrings): String {
    val idx = closestFontScaleIndex(scale)
    return when (idx) {
        0 -> strings.fontSizeSmall
        1 -> strings.fontSizeNormal
        2 -> strings.fontSizeMediumLarge
        else -> strings.fontSizeLarge
    }
}

private fun closestFontScaleIndex(scale: Float): Int {
    return FONT_SCALE_PRESETS.indices.minByOrNull { abs(FONT_SCALE_PRESETS[it] - scale) } ?: 1
}

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    userMode: UserMode,
    languageSetting: String,
    calendarTypeSetting: String,
    fontScale: Float,
    reminderEnabled: Boolean,
    reminderFrequency: ReminderFrequency,
    reminderHour: Int,
    reminderMinute: Int,
    onModeSelected: (UserMode) -> Unit,
    onLanguageSelected: (String) -> Unit,
    onCalendarSelected: (String) -> Unit,
    onFontScaleSelected: (Float) -> Unit,
    onReminderChanged: (Boolean, ReminderFrequency, Int, Int) -> Unit,
    onOpenRating: () -> Unit,
    strings: AppStrings,
    isFarsi: Boolean,
    fontFamily: FontFamily
) {
    val context = LocalContext.current
    val palette = LocalAppPalette.current
    val versionDisplay = remember(isFarsi) {
        if (isFarsi) toPersianNumbers(BuildConfig.VERSION_NAME) else BuildConfig.VERSION_NAME
    }
    val updateIconTint = remember(palette.primary) {
        when (getInstallerMarket(context)) {
            "bazaar" -> BazaarBrandGreen
            "myket" -> MyketBrandBlue
            else -> {
                val hasBazaar = isPackageInstalled(context, BAZAAR_PACKAGE)
                val hasMyket = isPackageInstalled(context, MYKET_PACKAGE)
                when {
                    hasBazaar && !hasMyket -> BazaarBrandGreen
                    hasMyket && !hasBazaar -> MyketBrandBlue
                    else -> palette.primary
                }
            }
        }
    }

    var showModeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showCalendarDialog by remember { mutableStateOf(false) }
    var showFontSizeDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var updateState by remember { mutableStateOf<UpdateCheckState>(UpdateCheckState.Idle) }

    val reminderSummary = if (reminderEnabled) {
        "${strings.reminderEnabledShort} • ${strings.cadenceLabel(reminderFrequency)} • ${formatTimeLocalized(reminderHour, reminderMinute, isFarsi)}"
    } else {
        strings.reminderDisabledShort
    }

    fun triggerUpdateCheck(preferred: PreferredUpdateMarket = PreferredUpdateMarket.AUTO) {
        AppUpdater.checkForUpdate(
            context = context,
            preferredMarket = preferred,
            onState = { newState -> updateState = newState },
            onMyketLaunched = {
                Toast.makeText(context, strings.updateMyketLaunchedToast, Toast.LENGTH_SHORT).show()
            },
            onNoMarketFound = {
                Toast.makeText(context, strings.marketNotFoundError, Toast.LENGTH_SHORT).show()
            }
        )
    }

    fun openTelegram() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(SETTINGS_TELEGRAM_URL))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, strings.telegramError, Toast.LENGTH_SHORT).show()
        }
    }

    // Focused per-setting dialogs
    if (showModeDialog) {
        OptionPickerDialog(
            title = strings.modeLabel,
            fontFamily = fontFamily,
            cancelText = strings.cancel,
            options = listOf(
                Triple(strings.pregnantModeLabel, userMode == UserMode.PREGNANT, HotPink) to {
                    showModeDialog = false
                    onModeSelected(UserMode.PREGNANT)
                },
                Triple(strings.babyModeLabel, userMode == UserMode.BABY, BabyTeal) to {
                    showModeDialog = false
                    onModeSelected(UserMode.BABY)
                }
            ),
            onDismiss = { showModeDialog = false }
        )
    }

    if (showLanguageDialog) {
        OptionPickerDialog(
            title = strings.languageLabel,
            fontFamily = fontFamily,
            cancelText = strings.cancel,
            options = listOf(
                Triple("فارسی", languageSetting == "fa", palette.primary) to {
                    showLanguageDialog = false
                    onLanguageSelected("fa")
                },
                Triple("English", languageSetting == "en", palette.primary) to {
                    showLanguageDialog = false
                    onLanguageSelected("en")
                }
            ),
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showCalendarDialog) {
        OptionPickerDialog(
            title = strings.calendarTypeLabel,
            fontFamily = fontFamily,
            cancelText = strings.cancel,
            options = listOf(
                Triple(strings.shamsiCalendar, calendarTypeSetting == "jalali", palette.primary) to {
                    showCalendarDialog = false
                    onCalendarSelected("jalali")
                },
                Triple(strings.gregorianCalendar, calendarTypeSetting == "gregorian", palette.primary) to {
                    showCalendarDialog = false
                    onCalendarSelected("gregorian")
                }
            ),
            onDismiss = { showCalendarDialog = false }
        )
    }

    if (showFontSizeDialog) {
        FontSizePickerDialog(
            initialScale = fontScale,
            accentColor = palette.primary,
            softSurface = palette.softSurface,
            strings = strings,
            isFarsi = isFarsi,
            fontFamily = fontFamily,
            onConfirm = { chosenScale ->
                showFontSizeDialog = false
                onFontScaleSelected(chosenScale)
            },
            onDismiss = { showFontSizeDialog = false }
        )
    }

    if (showReminderDialog && userMode == UserMode.BABY) {
        AlertDialog(
            onDismissRequest = { showReminderDialog = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = strings.reminderTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B2424),
                    fontFamily = fontFamily
                )
            },
            text = {
                ReminderConfigSection(
                    reminderEnabled = reminderEnabled,
                    reminderFrequency = reminderFrequency,
                    reminderHour = reminderHour,
                    reminderMinute = reminderMinute,
                    onReminderChanged = onReminderChanged,
                    strings = strings,
                    isFarsi = isFarsi,
                    fontFamily = fontFamily,
                    compact = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showReminderDialog = false },
                    modifier = Modifier.testTag("btn_reminder_dialog_done")
                ) {
                    Text(
                        text = strings.confirm,
                        color = palette.primary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily
                    )
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(palette.softSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_preg_woman),
                            contentDescription = strings.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Column {
                        Text(
                            text = if (userMode == UserMode.BABY) strings.babyTitle else strings.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B2424),
                            fontFamily = fontFamily
                        )
                        Text(
                            text = "${strings.versionLabel} $versionDisplay",
                            fontSize = 13.sp,
                            color = palette.primary,
                            fontWeight = FontWeight.Medium,
                            fontFamily = fontFamily
                        )
                    }
                }
            },
            text = {
                Text(
                    text = strings.aboutDescription,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = Color(0xFF424D4D),
                    fontFamily = fontFamily
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showAboutDialog = false },
                    modifier = Modifier.testTag("btn_about_done")
                ) {
                    Text(
                        text = strings.doneShort,
                        color = palette.primary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily
                    )
                }
            }
        )
    }

    // Update status & store selection dialogs (Cafe Bazaar SDK + Myket Intent)
    when (val currentUpdateState = updateState) {
        UpdateCheckState.Idle -> Unit

        UpdateCheckState.Checking -> {
            AlertDialog(
                onDismissRequest = {},
                containerColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                text = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = palette.primary,
                            strokeWidth = 3.dp
                        )
                        Text(
                            text = strings.updateChecking,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1B2424),
                            fontFamily = fontFamily
                        )
                    }
                },
                confirmButton = {}
            )
        }

        UpdateCheckState.ChooseMarket -> {
            AlertDialog(
                onDismissRequest = { updateState = UpdateCheckState.Idle },
                containerColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = strings.updateChooseMarketTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B2424),
                        fontFamily = fontFamily
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = strings.updateChooseMarketMessage,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = Color(0xFF424D4D),
                            fontFamily = fontFamily
                        )
                        Button(
                            onClick = { triggerUpdateCheck(PreferredUpdateMarket.BAZAAR) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_update_bazaar")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                BazaarGradientTop,
                                                BazaarBrandGreen,
                                                BazaarGradientBottom
                                            )
                                        ),
                                        shape = RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SystemUpdate,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.updateFromBazaarButton,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = fontFamily
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = { triggerUpdateCheck(PreferredUpdateMarket.MYKET) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MyketBrandBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_update_myket")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.updateFromMyketButton,
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamily
                            )
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(
                        onClick = { updateState = UpdateCheckState.Idle },
                        modifier = Modifier.testTag("btn_update_choose_cancel")
                    ) {
                        Text(
                            text = strings.cancel,
                            color = Color(0xFF6B7777),
                            fontFamily = fontFamily
                        )
                    }
                }
            )
        }

        is UpdateCheckState.UpToDate -> {
            val installedVer = if (isFarsi) {
                toPersianNumbers("${currentUpdateState.installedVersionName} (${currentUpdateState.installedVersionCode})")
            } else {
                "${currentUpdateState.installedVersionName} (${currentUpdateState.installedVersionCode})"
            }
            AlertDialog(
                onDismissRequest = { updateState = UpdateCheckState.Idle },
                containerColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = strings.updateUpToDateTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B2424),
                        fontFamily = fontFamily
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = strings.updateUpToDateMessage,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = Color(0xFF424D4D),
                            fontFamily = fontFamily
                        )
                        Text(
                            text = "${strings.versionLabel}: $installedVer",
                            fontSize = 12.sp,
                            color = Color(0xFF6B7777),
                            fontFamily = fontFamily
                        )
                    }
                },
                confirmButton = {
                    if (currentUpdateState.canOpenBazaarPage) {
                        TextButton(
                            onClick = {
                                updateState = UpdateCheckState.Idle
                                if (!AppUpdater.openBazaarDetailsPage(context)) {
                                    Toast.makeText(context, strings.marketNotFoundError, Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.testTag("btn_update_uptodate_bazaar")
                        ) {
                            Text(
                                text = strings.updateOpenBazaarPageButton,
                                color = BazaarBrandGreen,
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamily
                            )
                        }
                    } else {
                        TextButton(
                            onClick = { updateState = UpdateCheckState.Idle },
                            modifier = Modifier.testTag("btn_update_uptodate_done")
                        ) {
                            Text(
                                text = strings.doneShort,
                                color = palette.primary,
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamily
                            )
                        }
                    }
                },
                dismissButton = if (currentUpdateState.canOpenBazaarPage) {
                    {
                        TextButton(
                            onClick = { updateState = UpdateCheckState.Idle },
                            modifier = Modifier.testTag("btn_update_uptodate_done")
                        ) {
                            Text(
                                text = strings.doneShort,
                                color = Color(0xFF6B7777),
                                fontFamily = fontFamily
                            )
                        }
                    }
                } else {
                    null
                }
            )
        }

        is UpdateCheckState.UpdateAvailable -> {
            AlertDialog(
                onDismissRequest = { updateState = UpdateCheckState.Idle },
                containerColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = strings.updateAvailableTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B2424),
                        fontFamily = fontFamily
                    )
                },
                text = {
                    Text(
                        text = strings.updateAvailableMessage,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = Color(0xFF424D4D),
                        fontFamily = fontFamily
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            updateState = UpdateCheckState.Idle
                            if (!AppUpdater.launchBazaarUpdate(context)) {
                                Toast.makeText(context, strings.marketNotFoundError, Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.testTag("btn_update_now")
                    ) {
                        Text(
                            text = strings.updateNowButton,
                            color = BazaarBrandGreen,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { updateState = UpdateCheckState.Idle },
                        modifier = Modifier.testTag("btn_update_available_cancel")
                    ) {
                        Text(
                            text = strings.cancel,
                            color = Color(0xFF6B7777),
                            fontFamily = fontFamily
                        )
                    }
                }
            )
        }

        is UpdateCheckState.DownloadedReadyToInstall -> {
            AlertDialog(
                onDismissRequest = { updateState = UpdateCheckState.Idle },
                containerColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = strings.updateDownloadedTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B2424),
                        fontFamily = fontFamily
                    )
                },
                text = {
                    Text(
                        text = strings.updateDownloadedMessage,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = Color(0xFF424D4D),
                        fontFamily = fontFamily
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            updateState = UpdateCheckState.Idle
                            AppUpdater.installBazaarDownloadedUpdate(context)
                        },
                        modifier = Modifier.testTag("btn_update_install")
                    ) {
                        Text(
                            text = strings.installUpdateButton,
                            color = BazaarBrandGreen,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { updateState = UpdateCheckState.Idle },
                        modifier = Modifier.testTag("btn_update_install_cancel")
                    ) {
                        Text(
                            text = strings.cancel,
                            color = Color(0xFF6B7777),
                            fontFamily = fontFamily
                        )
                    }
                }
            )
        }

        is UpdateCheckState.Error -> {
            AlertDialog(
                onDismissRequest = { updateState = UpdateCheckState.Idle },
                containerColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = strings.updateErrorTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B2424),
                        fontFamily = fontFamily
                    )
                },
                text = {
                    Text(
                        text = strings.updateErrorMessage,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = Color(0xFF424D4D),
                        fontFamily = fontFamily
                    )
                },
                confirmButton = {
                    if (currentUpdateState.canOpenBazaarPage) {
                        TextButton(
                            onClick = {
                                updateState = UpdateCheckState.Idle
                                if (!AppUpdater.openBazaarDetailsPage(context)) {
                                    Toast.makeText(context, strings.marketNotFoundError, Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.testTag("btn_update_open_bazaar")
                        ) {
                            Text(
                                text = strings.updateOpenBazaarPageButton,
                                color = BazaarBrandGreen,
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamily
                            )
                        }
                    } else {
                        TextButton(
                            onClick = { updateState = UpdateCheckState.Idle },
                            modifier = Modifier.testTag("btn_update_error_done")
                        ) {
                            Text(
                                text = strings.doneShort,
                                color = palette.primary,
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamily
                            )
                        }
                    }
                },
                dismissButton = if (currentUpdateState.canOpenBazaarPage) {
                    {
                        TextButton(
                            onClick = { updateState = UpdateCheckState.Idle },
                            modifier = Modifier.testTag("btn_update_error_cancel")
                        ) {
                            Text(
                                text = strings.doneShort,
                                color = Color(0xFF6B7777),
                                fontFamily = fontFamily
                            )
                        }
                    }
                } else {
                    null
                }
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        // Minimal Hiddify-style Settings Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.settingsTitle,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B2424),
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 4.dp)
        ) {
            SettingsListRow(
                icon = {
                    Icon(
                        imageVector = Icons.Default.ChildFriendly,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(24.dp)
                    )
                },
                title = strings.modeLabel,
                subtitle = if (userMode == UserMode.BABY) strings.babyModeLabel else strings.pregnantModeLabel,
                fontFamily = fontFamily,
                onClick = { showModeDialog = true },
                testTag = "settings_row_mode"
            )

            SettingsListRow(
                icon = {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = Color(0xFF424E4E),
                        modifier = Modifier.size(24.dp)
                    )
                },
                title = strings.languageLabel,
                subtitle = if (isFarsi) "فارسی" else "English",
                fontFamily = fontFamily,
                onClick = { showLanguageDialog = true },
                testTag = "settings_row_language"
            )

            SettingsListRow(
                icon = {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = Color(0xFF424E4E),
                        modifier = Modifier.size(24.dp)
                    )
                },
                title = strings.calendarTypeLabel,
                subtitle = if (calendarTypeSetting == "jalali") strings.shamsiCalendar else strings.gregorianCalendar,
                fontFamily = fontFamily,
                onClick = { showCalendarDialog = true },
                testTag = "settings_row_calendar"
            )

            SettingsListRow(
                icon = {
                    Icon(
                        imageVector = Icons.Default.FormatSize,
                        contentDescription = null,
                        tint = Color(0xFF424E4E),
                        modifier = Modifier.size(24.dp)
                    )
                },
                title = strings.fontSizeLabel,
                subtitle = fontScaleLabel(fontScale, strings),
                fontFamily = fontFamily,
                onClick = { showFontSizeDialog = true },
                testTag = "settings_row_font_size"
            )

            // Photo Reminder ONLY appears in Baby Mode (hidden in Pregnancy Mode)
            if (userMode == UserMode.BABY) {
                SettingsListRow(
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    title = strings.reminderTitle,
                    subtitle = reminderSummary,
                    fontFamily = fontFamily,
                    onClick = { showReminderDialog = true },
                    testTag = "settings_row_reminder"
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                color = Color(0xFFECEFEF)
            )

            SettingsListRow(
                icon = {
                    Image(
                        painter = painterResource(id = R.drawable.ic_telegram),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                title = strings.telegramChannelTitle,
                subtitle = strings.telegramChannelSubtitle,
                fontFamily = fontFamily,
                onClick = ::openTelegram,
                testTag = "settings_row_telegram"
            )

            SettingsListRow(
                icon = {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFF424E4E),
                        modifier = Modifier.size(24.dp)
                    )
                },
                title = strings.rateDialogTitle,
                subtitle = strings.rateSubtitle,
                fontFamily = fontFamily,
                onClick = onOpenRating,
                testTag = "settings_row_rate"
            )

            SettingsListRow(
                icon = {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = null,
                        tint = updateIconTint,
                        modifier = Modifier.size(24.dp)
                    )
                },
                title = strings.updateTitle,
                subtitle = strings.updateRowSubtitle,
                fontFamily = fontFamily,
                onClick = { triggerUpdateCheck() },
                testTag = "settings_row_update"
            )

            SettingsListRow(
                icon = {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFF424E4E),
                        modifier = Modifier.size(24.dp)
                    )
                },
                title = strings.aboutTitle,
                subtitle = "${strings.versionLabel} $versionDisplay",
                fontFamily = fontFamily,
                onClick = { showAboutDialog = true },
                testTag = "settings_row_about"
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsListRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String? = null,
    fontFamily: FontFamily,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple()
            ) { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier.size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1D2828),
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = Color(0xFF6B7777),
                    fontFamily = fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Auto-mirrors cleanly between RTL (< in Persian) and LTR (> in English)
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color(0xFF6E7A7A),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun OptionPickerDialog(
    title: String,
    fontFamily: FontFamily,
    cancelText: String,
    options: List<Pair<Triple<String, Boolean, Color>, () -> Unit>>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B2424),
                fontFamily = fontFamily
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                options.forEach { (meta, action) ->
                    val (label, selected, accent) = meta
                    Surface(
                        onClick = action,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) accent.copy(alpha = 0.12f) else Color(0xFFF6F8F8),
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) accent else Color(0xFFE5E9E9)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = label,
                                fontSize = 15.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) accent else Color(0xFF1D2828),
                                fontFamily = fontFamily
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = cancelText,
                    color = Color(0xFF6B7777),
                    fontFamily = fontFamily
                )
            }
        }
    )
}

@Composable
private fun FontSizePickerDialog(
    initialScale: Float,
    accentColor: Color,
    softSurface: Color,
    strings: AppStrings,
    isFarsi: Boolean,
    fontFamily: FontFamily,
    onConfirm: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedIndex by remember(initialScale) {
        mutableIntStateOf(closestFontScaleIndex(initialScale))
    }
    val selectedScale = FONT_SCALE_PRESETS[selectedIndex]
    val baseDensity = LocalDensity.current
    val currentRatio = if (initialScale > 0f) baseDensity.fontScale / initialScale else 1f
    val previewFontScale = (currentRatio * selectedScale).coerceIn(0.85f, 1.25f)
    val previewDensity = remember(baseDensity.density, previewFontScale) {
        Density(density = baseDensity.density, fontScale = previewFontScale)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = strings.fontSizeDialogTitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B2424),
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Live preview card at the chosen (clamped) font scale
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = softSurface,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f))
                ) {
                    CompositionLocalProvider(LocalDensity provides previewDensity) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strings.fontSizePreviewTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B2424),
                                fontFamily = fontFamily,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.fontSizePreviewBody,
                                fontSize = 13.sp,
                                color = Color(0xFF4A5555),
                                fontFamily = fontFamily,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Active preset badge
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accentColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = fontScaleLabel(selectedScale, strings),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        fontFamily = fontFamily,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Step slider with A- / A+ accessible buttons (48.dp touch targets)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (selectedIndex > 0) selectedIndex--
                        },
                        enabled = selectedIndex > 0,
                        modifier = Modifier.testTag("btn_font_size_decrease")
                    ) {
                        Text(
                            text = if (isFarsi) "آ" else "A",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedIndex > 0) Color(0xFF1B2424) else Color(0xFFB4BCBC),
                            fontFamily = fontFamily
                        )
                    }

                    Slider(
                        value = selectedIndex.toFloat(),
                        onValueChange = { raw ->
                            selectedIndex = raw.roundToInt().coerceIn(0, FONT_SCALE_PRESETS.lastIndex)
                        },
                        valueRange = 0f..FONT_SCALE_PRESETS.lastIndex.toFloat(),
                        steps = FONT_SCALE_PRESETS.size - 2,
                        colors = SliderDefaults.colors(
                            thumbColor = accentColor,
                            activeTrackColor = accentColor,
                            inactiveTrackColor = accentColor.copy(alpha = 0.2f),
                            activeTickColor = Color.White,
                            inactiveTickColor = accentColor.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("slider_font_size")
                    )

                    IconButton(
                        onClick = {
                            if (selectedIndex < FONT_SCALE_PRESETS.lastIndex) selectedIndex++
                        },
                        enabled = selectedIndex < FONT_SCALE_PRESETS.lastIndex,
                        modifier = Modifier.testTag("btn_font_size_increase")
                    ) {
                        Text(
                            text = if (isFarsi) "آ" else "A",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedIndex < FONT_SCALE_PRESETS.lastIndex) Color(0xFF1B2424) else Color(0xFFB4BCBC),
                            fontFamily = fontFamily
                        )
                    }
                }

                Text(
                    text = strings.fontSizeLimitHint,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = Color(0xFF6B7777),
                    fontFamily = fontFamily
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(selectedScale) },
                modifier = Modifier.testTag("btn_font_size_confirm")
            ) {
                Text(
                    text = strings.confirm,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_font_size_cancel")
            ) {
                Text(
                    text = strings.cancel,
                    color = Color(0xFF6B7777),
                    fontFamily = fontFamily
                )
            }
        }
    )
}

