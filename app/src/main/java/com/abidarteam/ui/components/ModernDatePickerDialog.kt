package com.abidarteam.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.abidarteam.JalaliCalendar
import com.abidarteam.ui.AppStrings
import com.abidarteam.ui.formatNumberLocalized
import com.abidarteam.ui.getGregorianMonthName
import com.abidarteam.ui.getShamsiMonthName
import com.abidarteam.ui.theme.LocalAppPalette
import java.util.Calendar

private data class PickerDate(val year: Int, val month: Int, val day: Int)

@Composable
fun ModernDatePickerDialog(
    initialGy: Int,
    initialGm: Int,
    initialGd: Int,
    isJalali: Boolean,
    isFarsi: Boolean,
    strings: AppStrings,
    fontFamily: FontFamily,
    onDateSelected: (gy: Int, gm: Int, gd: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAppPalette.current
    val layoutDirection = if (isFarsi) LayoutDirection.Rtl else LayoutDirection.Ltr

    val todayCal = remember { Calendar.getInstance() }
    val todayDate = remember(isJalali) {
        val ty = todayCal.get(Calendar.YEAR)
        val tm = todayCal.get(Calendar.MONTH) + 1
        val td = todayCal.get(Calendar.DAY_OF_MONTH)
        if (isJalali) {
            val j = JalaliCalendar.gregorianToJalali(ty, tm, td)
            PickerDate(j.year, j.month, j.day)
        } else {
            PickerDate(ty, tm, td)
        }
    }

    val initialDate = remember(initialGy, initialGm, initialGd, isJalali) {
        if (isJalali) {
            val j = JalaliCalendar.gregorianToJalali(initialGy, initialGm, initialGd)
            PickerDate(j.year, j.month, j.day)
        } else {
            PickerDate(initialGy, initialGm, initialGd)
        }
    }

    var selectedDate by remember { mutableStateOf(initialDate) }
    var visibleYear by remember { mutableIntStateOf(initialDate.year) }
    var visibleMonth by remember { mutableIntStateOf(initialDate.month) }
    var isYearPickerOpen by remember { mutableStateOf(false) }

    val yearRange = remember(isJalali, todayDate.year) {
        val start = (todayDate.year - 60).coerceAtLeast(if (isJalali) 1340 else 1960)
        val end = todayDate.year + 10
        (start..end).toList()
    }

    val selectedWeekdayName = remember(selectedDate, isJalali, isFarsi) {
        val cal = toGregorianCalendar(selectedDate, isJalali)
        getWeekdayFullName(cal.get(Calendar.DAY_OF_WEEK), isFarsi)
    }

    val selectedMonthName = if (isJalali) {
        getShamsiMonthName(selectedDate.month, isFarsi)
    } else {
        getGregorianMonthName(selectedDate.month, isFarsi)
    }

    val visibleMonthName = if (isJalali) {
        getShamsiMonthName(visibleMonth, isFarsi)
    } else {
        getGregorianMonthName(visibleMonth, isFarsi)
    }

    val dayCount = remember(visibleYear, visibleMonth, isJalali) {
        getDaysInMonth(visibleYear, visibleMonth, isJalali)
    }

    val leadingBlanks = remember(visibleYear, visibleMonth, isJalali) {
        val firstDayCal = toGregorianCalendar(PickerDate(visibleYear, visibleMonth, 1), isJalali)
        val dow = firstDayCal.get(Calendar.DAY_OF_WEEK)
        if (isJalali) {
            // Week starts Saturday (7 -> 0, Sun 1 -> 1, ..., Fri 6 -> 6)
            dow % 7
        } else {
            // Week starts Sunday (1 -> 0, ..., Sat 7 -> 6)
            dow - Calendar.SUNDAY
        }
    }

    val weekdayHeaders = remember(isJalali, isFarsi) {
        if (isJalali) {
            if (isFarsi) listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
            else listOf("Sa", "Su", "Mo", "Tu", "We", "Th", "Fr")
        } else {
            if (isFarsi) listOf("ی", "د", "س", "چ", "پ", "ج", "ش")
            else listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
        }
    }

    fun goPrevMonth() {
        if (visibleMonth == 1) {
            visibleMonth = 12
            visibleYear = (visibleYear - 1).coerceAtLeast(yearRange.first())
        } else {
            visibleMonth -= 1
        }
    }

    fun goNextMonth() {
        if (visibleMonth == 12) {
            visibleMonth = 1
            visibleYear = (visibleYear + 1).coerceAtMost(yearRange.last())
        } else {
            visibleMonth += 1
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .widthIn(max = 380.dp)
                    .testTag("modern_date_picker_dialog"),
                shape = RoundedCornerShape(28.dp),
                color = palette.softSurface,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // 1. Colored header matching reference screenshot
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.primary)
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = selectedWeekdayName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontFamily = fontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${formatNumberLocalized(selectedDate.day, isFarsi)} $selectedMonthName",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontFamily = fontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Surface(
                                onClick = { isYearPickerOpen = !isYearPickerOpen },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 44.dp)
                                    .testTag("btn_date_picker_year"),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.22f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = formatNumberLocalized(visibleYear, isFarsi),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontFamily = fontFamily,
                                        maxLines = 1
                                    )
                                    Icon(
                                        imageVector = if (isYearPickerOpen) {
                                            Icons.Default.KeyboardArrowUp
                                        } else {
                                            Icons.Default.KeyboardArrowDown
                                        },
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 2. Animated body: Calendar Grid OR Year Selector Grid
                    AnimatedContent(
                        targetState = isYearPickerOpen,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "date_picker_body"
                    ) { showYears ->
                        if (showYears) {
                            val gridState = rememberLazyGridState()
                            LaunchedEffect(showYears) {
                                val targetIndex = yearRange.indexOf(visibleYear).coerceAtLeast(0)
                                gridState.scrollToItem((targetIndex - 3).coerceAtLeast(0))
                            }

                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                state = gridState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(312.dp)
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(yearRange) { year ->
                                    val isCurrent = year == visibleYear
                                    Surface(
                                        onClick = {
                                            visibleYear = year
                                            val maxDay = getDaysInMonth(year, selectedDate.month, isJalali)
                                            selectedDate = selectedDate.copy(
                                                year = year,
                                                day = selectedDate.day.coerceAtMost(maxDay)
                                            )
                                            isYearPickerOpen = false
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("year_item_$year"),
                                        shape = RoundedCornerShape(24.dp),
                                        color = if (isCurrent) palette.primary else Color.Transparent,
                                        border = if (year == todayDate.year && !isCurrent) {
                                            BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f))
                                        } else {
                                            null
                                        }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = formatNumberLocalized(year, isFarsi),
                                                fontSize = 15.sp,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isCurrent) Color.White else Color(0xFF1F2B2B),
                                                fontFamily = fontFamily
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                // Month navigation row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IconButton(
                                        onClick = { goPrevMonth() },
                                        modifier = Modifier.testTag("btn_prev_month")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = "Previous month",
                                            tint = Color(0xFF1F2B2B)
                                        )
                                    }

                                    Text(
                                        text = "$visibleMonthName ${formatNumberLocalized(visibleYear, isFarsi)}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1F2B2B),
                                        fontFamily = fontFamily,
                                        textAlign = TextAlign.Center
                                    )

                                    IconButton(
                                        onClick = { goNextMonth() },
                                        modifier = Modifier.testTag("btn_next_month")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "Next month",
                                            tint = Color(0xFF1F2B2B)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Weekday headers row
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    weekdayHeaders.forEach { label ->
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF839191),
                                            fontFamily = fontFamily,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(vertical = 6.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                // Calendar days grid (fixed 6 rows so dialog height never jumps)
                                val totalCells = 42
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    for (week in 0 until 6) {
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            for (col in 0 until 7) {
                                                val cellIndex = week * 7 + col
                                                val dayNumber = cellIndex - leadingBlanks + 1
                                                if (dayNumber in 1..dayCount) {
                                                    val isSelected = selectedDate.year == visibleYear &&
                                                        selectedDate.month == visibleMonth &&
                                                        selectedDate.day == dayNumber
                                                    val isToday = todayDate.year == visibleYear &&
                                                        todayDate.month == visibleMonth &&
                                                        todayDate.day == dayNumber

                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .aspectRatio(1f)
                                                            .padding(2.dp)
                                                            .clip(CircleShape)
                                                            .then(
                                                                if (isSelected) {
                                                                    Modifier.background(palette.primary, CircleShape)
                                                                } else if (isToday) {
                                                                    Modifier.border(1.2.dp, palette.primary, CircleShape)
                                                                } else {
                                                                    Modifier
                                                                }
                                                            )
                                                            .clickable(
                                                                interactionSource = remember { MutableInteractionSource() },
                                                                indication = ripple(bounded = true, color = palette.primary)
                                                            ) {
                                                                selectedDate = PickerDate(visibleYear, visibleMonth, dayNumber)
                                                            }
                                                            .testTag("day_cell_$dayNumber"),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = formatNumberLocalized(dayNumber, isFarsi),
                                                            fontSize = 14.sp,
                                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                            color = when {
                                                                isSelected -> Color.White
                                                                isToday -> palette.primary
                                                                else -> Color(0xFF1F2B2B)
                                                            },
                                                            fontFamily = fontFamily,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                } else if (cellIndex < totalCells) {
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .aspectRatio(1f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Footer actions: Today on start, Cancel + Confirm pill on end
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = {
                                selectedDate = todayDate
                                visibleYear = todayDate.year
                                visibleMonth = todayDate.month
                                isYearPickerOpen = false
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_date_picker_today")
                        ) {
                            Text(
                                text = strings.today,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.primary,
                                fontFamily = fontFamily
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TextButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_date_picker_cancel")
                            ) {
                                Text(
                                    text = strings.cancel,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF6B7777),
                                    fontFamily = fontFamily
                                )
                            }

                            Button(
                                onClick = {
                                    val cal = toGregorianCalendar(selectedDate, isJalali)
                                    onDateSelected(
                                        cal.get(Calendar.YEAR),
                                        cal.get(Calendar.MONTH) + 1,
                                        cal.get(Calendar.DAY_OF_MONTH)
                                    )
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .widthIn(min = 84.dp)
                                    .testTag("btn_date_picker_confirm"),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.primary,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp)
                            ) {
                                Text(
                                    text = strings.confirm,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = fontFamily
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun toGregorianCalendar(date: PickerDate, isJalali: Boolean): Calendar {
    return if (isJalali) {
        JalaliCalendar.jalaliToGregorian(date.year, date.month, date.day)
    } else {
        Calendar.getInstance().apply {
            set(date.year, date.month - 1, date.day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
}

private fun getDaysInMonth(year: Int, month: Int, isJalali: Boolean): Int {
    return if (isJalali) {
        when (month) {
            in 1..6 -> 31
            in 7..11 -> 30
            12 -> {
                val cal = JalaliCalendar.jalaliToGregorian(year, 12, 30)
                val back = JalaliCalendar.gregorianToJalali(
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH)
                )
                if (back.month == 12 && back.day == 30) 30 else 29
            }
            else -> 30
        }
    } else {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
}

private fun getWeekdayFullName(calendarDayOfWeek: Int, isFarsi: Boolean): String {
    return if (isFarsi) {
        when (calendarDayOfWeek) {
            Calendar.SATURDAY -> "شنبه"
            Calendar.SUNDAY -> "یک‌شنبه"
            Calendar.MONDAY -> "دوشنبه"
            Calendar.TUESDAY -> "سه‌شنبه"
            Calendar.WEDNESDAY -> "چهارشنبه"
            Calendar.THURSDAY -> "پنج‌شنبه"
            Calendar.FRIDAY -> "جمعه"
            else -> ""
        }
    } else {
        when (calendarDayOfWeek) {
            Calendar.SATURDAY -> "Saturday"
            Calendar.SUNDAY -> "Sunday"
            Calendar.MONDAY -> "Monday"
            Calendar.TUESDAY -> "Tuesday"
            Calendar.WEDNESDAY -> "Wednesday"
            Calendar.THURSDAY -> "Thursday"
            Calendar.FRIDAY -> "Friday"
            else -> ""
        }
    }
}
