package com.abidarteam.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.abidarteam.reminder.ReminderFrequency
import com.abidarteam.ui.AppStrings
import com.abidarteam.ui.UserMode
import com.abidarteam.ui.formatTimeLocalized
import com.abidarteam.ui.theme.BabyTeal
import com.abidarteam.ui.theme.HotPink
import com.abidarteam.ui.theme.LocalAppPalette

@Composable
fun ReminderConfigSection(
    reminderEnabled: Boolean,
    reminderFrequency: ReminderFrequency,
    reminderHour: Int,
    reminderMinute: Int,
    onReminderChanged: (enabled: Boolean, frequency: ReminderFrequency, hour: Int, minute: Int) -> Unit,
    strings: AppStrings,
    isFarsi: Boolean,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val context = LocalContext.current
    val palette = LocalAppPalette.current
    var showTimePicker by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onReminderChanged(true, reminderFrequency, reminderHour, reminderMinute)
        } else {
            onReminderChanged(false, reminderFrequency, reminderHour, reminderMinute)
            Toast.makeText(context, strings.notificationPermissionDeniedToast, Toast.LENGTH_SHORT).show()
        }
    }

    fun handleToggle(desiredEnabled: Boolean) {
        if (!desiredEnabled) {
            onReminderChanged(false, reminderFrequency, reminderHour, reminderMinute)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                onReminderChanged(true, reminderFrequency, reminderHour, reminderMinute)
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            onReminderChanged(true, reminderFrequency, reminderHour, reminderMinute)
        }
    }

    if (showTimePicker) {
        ModernTimePickerDialog(
            initialHour = reminderHour,
            initialMinute = reminderMinute,
            title = strings.reminderTimeTitle,
            isFarsi = isFarsi,
            strings = strings,
            fontFamily = fontFamily,
            onTimeSelected = { newHour, newMinute ->
                showTimePicker = false
                onReminderChanged(reminderEnabled, reminderFrequency, newHour, newMinute)
            },
            onDismiss = { showTimePicker = false }
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.softSurface,
        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = if (compact) 10.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = strings.reminderTitle,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            fontFamily = fontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!compact) {
                            Text(
                                text = strings.reminderSubtitle,
                                fontSize = 12.sp,
                                color = Color(0xFF757575),
                                fontFamily = fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = ::handleToggle,
                    modifier = Modifier.testTag("switch_reminder_enabled"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = palette.primary,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFBDBDBD)
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReminderFrequency.entries.forEach { cadence ->
                    val selected = reminderFrequency == cadence
                    Surface(
                        onClick = {
                            if (reminderEnabled) {
                                onReminderChanged(true, cadence, reminderHour, reminderMinute)
                            } else {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    onReminderChanged(false, cadence, reminderHour, reminderMinute)
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onReminderChanged(true, cadence, reminderHour, reminderMinute)
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("chip_cadence_${cadence.prefValue}"),
                        shape = RoundedCornerShape(24.dp),
                        color = if (selected) palette.primary else Color.White,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) palette.primary else palette.primary.copy(alpha = 0.35f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.cadenceLabel(cadence),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else Color.Black,
                                fontFamily = fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Reminder time selector row opening the 24h analog clock dialog
            Surface(
                onClick = { showTimePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_reminder_time_picker"),
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.reminderTimeLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333),
                            fontFamily = fontFamily
                        )
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = formatTimeLocalized(reminderHour, reminderMinute, isFarsi),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.primary,
                            fontFamily = fontFamily
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsDialog(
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
    onDismiss: () -> Unit,
    strings: AppStrings,
    isFarsi: Boolean,
    fontFamily: FontFamily
) {
    val palette = LocalAppPalette.current

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_settings_confirm")
            ) {
                Text(
                    text = strings.confirm,
                    color = palette.primary,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily
                )
            }
        },
        title = {
            Text(
                text = strings.settingsTitle,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.fillMaxWidth(),
                textAlign = if (isFarsi) TextAlign.Right else TextAlign.Left,
                fontFamily = fontFamily
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Mother Mode Selector (allows switching between Pregnancy & Baby mode anytime)
                Text(
                    text = strings.modeLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF757575),
                    fontFamily = fontFamily
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val pregSelected = userMode == UserMode.PREGNANT
                    Button(
                        onClick = { onModeSelected(UserMode.PREGNANT) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (pregSelected) HotPink else Color(0xFFF3F3F3),
                            contentColor = if (pregSelected) Color.White else Color.Black
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_mode_pregnant"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = strings.pregnantModeLabel,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            fontFamily = fontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val babySelected = userMode == UserMode.BABY
                    Button(
                        onClick = { onModeSelected(UserMode.BABY) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (babySelected) BabyTeal else Color(0xFFF3F3F3),
                            contentColor = if (babySelected) Color.White else Color.Black
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_mode_baby"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = strings.babyModeLabel,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            fontFamily = fontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = strings.languageLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF757575),
                    fontFamily = fontFamily
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val faSelected = languageSetting == "fa"
                        Button(
                            onClick = { onLanguageSelected("fa") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (faSelected) palette.primary else Color(0xFFF3F3F3),
                                contentColor = if (faSelected) Color.White else Color.Black
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_lang_fa"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "فارسی",
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamily,
                                maxLines = 1
                            )
                        }

                        val enSelected = languageSetting == "en"
                        Button(
                            onClick = { onLanguageSelected("en") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (enSelected) palette.primary else Color(0xFFF3F3F3),
                                contentColor = if (enSelected) Color.White else Color.Black
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_lang_en"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "English",
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamily,
                                maxLines = 1
                            )
                        }
                    }
                }

                Text(
                    text = strings.calendarTypeLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF757575),
                    fontFamily = fontFamily
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val shamsiSelected = calendarTypeSetting == "jalali"
                        Button(
                            onClick = { onCalendarSelected("jalali") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (shamsiSelected) palette.primary else Color(0xFFF3F3F3),
                                contentColor = if (shamsiSelected) Color.White else Color.Black
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_cal_jalali"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = strings.shamsiCalendar,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                fontFamily = fontFamily,
                                maxLines = 1
                            )
                        }

                        val gregSelected = calendarTypeSetting == "gregorian"
                        Button(
                            onClick = { onCalendarSelected("gregorian") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (gregSelected) palette.primary else Color(0xFFF3F3F3),
                                contentColor = if (gregSelected) Color.White else Color.Black
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_cal_gregorian"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = strings.gregorianCalendar,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                fontFamily = fontFamily,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Photo reminder settings ONLY appear in Baby Mode (hidden in Pregnancy Mode)
                if (userMode == UserMode.BABY) {
                    HorizontalDivider(color = Color(0xFFEEEEEE))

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
                }
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White
    )
}
