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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChildFriendly
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abidarteam.BuildConfig
import com.abidarteam.R
import com.abidarteam.reminder.ReminderFrequency
import com.abidarteam.ui.AppStrings
import com.abidarteam.ui.UserMode
import com.abidarteam.ui.components.ReminderConfigSection
import com.abidarteam.ui.formatTimeLocalized
import com.abidarteam.ui.theme.BabyTeal
import com.abidarteam.ui.theme.HotPink
import com.abidarteam.ui.theme.LocalAppPalette
import com.abidarteam.ui.toPersianNumbers

private const val SETTINGS_TELEGRAM_URL = "https://telegram.me/bUser_pregnancy/"

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    userMode: UserMode,
    languageSetting: String,
    calendarTypeSetting: String,
    reminderEnabled: Boolean,
    reminderFrequency: ReminderFrequency,
    reminderHour: Int,
    reminderMinute: Int,
    onModeSelected: (UserMode) -> Unit,
    onLanguageSelected: (String) -> Unit,
    onCalendarSelected: (String) -> Unit,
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

    var showOverflowMenu by remember { mutableStateOf(false) }
    var showModeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showCalendarDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val reminderSummary = if (reminderEnabled) {
        "${strings.reminderEnabledShort} • ${strings.cadenceLabel(reminderFrequency)} • ${formatTimeLocalized(reminderHour, reminderMinute, isFarsi)}"
    } else {
        strings.reminderDisabledShort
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = strings.settingsTitle,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B2424),
                fontFamily = fontFamily
            )

            Box {
                IconButton(
                    onClick = { showOverflowMenu = true },
                    modifier = Modifier.testTag("btn_settings_more")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = strings.aboutTitle,
                        tint = Color(0xFF3E4A4A)
                    )
                }

                DropdownMenu(
                    expanded = showOverflowMenu,
                    onDismissRequest = { showOverflowMenu = false }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = strings.rateDialogTitle,
                                fontFamily = fontFamily
                            )
                        },
                        onClick = {
                            showOverflowMenu = false
                            onOpenRating()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = strings.aboutTitle,
                                fontFamily = fontFamily
                            )
                        },
                        onClick = {
                            showOverflowMenu = false
                            showAboutDialog = true
                        }
                    )
                }
            }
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
