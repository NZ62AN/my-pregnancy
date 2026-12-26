package com.abidarteam.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abidarteam.BuildConfig
import com.abidarteam.R
import com.abidarteam.ui.AppStrings
import com.abidarteam.ui.BabyAge
import com.abidarteam.ui.UserMode
import com.abidarteam.ui.components.ModernDatePickerDialog
import com.abidarteam.ui.formatLocalizedDate
import com.abidarteam.ui.formatNumberLocalized
import com.abidarteam.ui.theme.LocalAppPalette
import com.abidarteam.ui.toPersianNumbers
import java.util.Calendar

private const val TELEGRAM_CHANNEL_URL = "https://telegram.me/bUser_pregnancy/"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiddifyHomeScreen(
    modifier: Modifier = Modifier,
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
    onOpenRating: () -> Unit,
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
    val versionDisplay = remember(isFarsi) {
        if (isFarsi) toPersianNumbers(BuildConfig.VERSION_NAME) else BuildConfig.VERSION_NAME
    }

    var showPrimaryDatePicker by remember { mutableStateOf(false) }
    var showCurrentDatePicker by remember { mutableStateOf(false) }
    var showQuickActionsSheet by remember { mutableStateOf(false) }

    fun openTelegram() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM_CHANNEL_URL))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, strings.telegramError, Toast.LENGTH_SHORT).show()
        }
    }

    fun resetCurrentDateToToday() {
        val now = Calendar.getInstance()
        onCurrentDateUpdated(
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH) + 1,
            now.get(Calendar.DAY_OF_MONTH)
        )
        Toast.makeText(context, strings.resetToTodaySuccess, Toast.LENGTH_SHORT).show()
    }

    if (showPrimaryDatePicker) {
        ModernDatePickerDialog(
            initialGy = primaryGy,
            initialGm = primaryGm,
            initialGd = primaryGd,
            isJalali = isJalali,
            isFarsi = isFarsi,
            strings = strings,
            fontFamily = fontFamily,
            onDateSelected = { gy, gm, gd ->
                showPrimaryDatePicker = false
                onPrimaryDateUpdated(gy, gm, gd)
            },
            onDismiss = { showPrimaryDatePicker = false }
        )
    }

    if (showCurrentDatePicker) {
        ModernDatePickerDialog(
            initialGy = currentGy,
            initialGm = currentGm,
            initialGd = currentGd,
            isJalali = isJalali,
            isFarsi = isFarsi,
            strings = strings,
            fontFamily = fontFamily,
            onDateSelected = { gy, gm, gd ->
                showCurrentDatePicker = false
                onCurrentDateUpdated(gy, gm, gd)
            },
            onDismiss = { showCurrentDatePicker = false }
        )
    }

    LaunchedEffect(autoOpenPrimaryDatePicker) {
        if (autoOpenPrimaryDatePicker) {
            onAutoOpenConsumed()
            showPrimaryDatePicker = true
        }
    }

    if (showQuickActionsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQuickActionsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.quickActionsLabel,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E2929),
                    fontFamily = fontFamily,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                QuickActionSheetItem(
                    icon = {
                        Image(
                            painter = painterResource(id = R.drawable.ic_telegram),
                            contentDescription = strings.telegramChannelTitle,
                            modifier = Modifier.size(26.dp)
                        )
                    },
                    title = strings.telegramChannelTitle,
                    subtitle = strings.telegramChannelSubtitle,
                    fontFamily = fontFamily,
                    onClick = {
                        showQuickActionsSheet = false
                        openTelegram()
                    },
                    testTag = "quick_action_telegram"
                )

                QuickActionSheetItem(
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Today,
                            contentDescription = strings.resetToToday,
                            tint = palette.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    title = strings.resetToToday,
                    subtitle = displayCurrentDateText,
                    fontFamily = fontFamily,
                    onClick = {
                        showQuickActionsSheet = false
                        resetCurrentDateToToday()
                    },
                    testTag = "quick_action_today"
                )

                QuickActionSheetItem(
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = strings.rateDialogTitle,
                            tint = Color(0xFFF5A623),
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    title = strings.rateDialogTitle,
                    subtitle = strings.rateSubtitle,
                    fontFamily = fontFamily,
                    onClick = {
                        showQuickActionsSheet = false
                        onOpenRating()
                    },
                    testTag = "quick_action_rate"
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White,
                        palette.softSurface,
                        Color.White
                    )
                )
            )
    ) {
        // Delicate faint pastel background motif echoing Hiddify's subtle map backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val motifColor = palette.primary.copy(alpha = 0.045f)
            val motifColorSoft = palette.primary.copy(alpha = 0.03f)

            drawCircle(
                color = motifColorSoft,
                radius = w * 0.56f,
                center = Offset(w * 0.5f, h * 0.47f)
            )
            drawCircle(
                color = motifColor,
                radius = w * 0.42f,
                center = Offset(w * 0.5f, h * 0.47f),
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = motifColor,
                radius = w * 0.68f,
                center = Offset(w * 0.12f, h * 0.24f),
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = motifColorSoft,
                radius = w * 0.36f,
                center = Offset(w * 0.92f, h * 0.72f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Minimal Hiddify-style Top Bar (NO hamburger menu, app logo + title + version pill)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(palette.softSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_preg_woman),
                            contentDescription = headerTitle,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Text(
                        text = headerTitle,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B2424),
                        fontFamily = fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Subtle version badge pill matching Hiddify's 5.9.15 pill
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.primary.copy(alpha = 0.12f),
                        modifier = Modifier.testTag("badge_app_version")
                    ) {
                        Text(
                            text = versionDisplay,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.primary,
                            fontFamily = fontFamily,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = ::openTelegram,
                    modifier = Modifier.testTag("btn_telegram")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_telegram),
                        contentDescription = strings.telegramChannelTitle,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                // 2. Top Outlined Summary Card (Hiddify profile card layout)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 72.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Reset current date to Today side button
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .heightIn(min = 72.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = palette.primary)
                                ) { resetCurrentDateToToday() }
                                .testTag("btn_reset_today"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = strings.resetToToday,
                                tint = palette.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        VerticalDivider(
                            modifier = Modifier.height(48.dp),
                            color = palette.primary.copy(alpha = 0.16f)
                        )

                        // Main clickable date selector area
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = palette.primary)
                                ) { showPrimaryDatePicker = true }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("btn_pick_date"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = primaryDateTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF667373),
                                    fontFamily = fontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFF667373),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Pregnancy mode ONLY: sleek thin progress bar inside card
                            if (!isBabyMode) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(palette.primary.copy(alpha = 0.12f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(pregnancyProgress)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(palette.primary)
                                    )
                                }
                            }

                            Text(
                                text = displayPrimaryDateText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B2424),
                                fontFamily = fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(0.55f).heightIn(min = 24.dp))

                // 3. Elevated Central Hero Orb (Hiddify centerpiece)
                Box(
                    modifier = Modifier
                        .size(224.dp)
                        .testTag("hero_age_orb"),
                    contentAlignment = Alignment.Center
                ) {
                    // Outer ring: progress arc in Pregnancy mode, calm uniform halo in Baby mode
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 6.dp.toPx()
                        val inset = strokePx / 2f + 2.dp.toPx()
                        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                        val topLeft = Offset(inset, inset)

                        drawArc(
                            color = palette.primary.copy(alpha = if (isBabyMode) 0.14f else 0.12f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )

                        if (!isBabyMode && pregnancyProgress > 0f) {
                            drawArc(
                                color = palette.primary,
                                startAngle = -90f,
                                sweepAngle = 360f * pregnancyProgress.coerceIn(0f, 1f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                    }

                    // Elevated circular white orb
                    Surface(
                        onClick = { showPrimaryDatePicker = true },
                        modifier = Modifier
                            .size(188.dp)
                            .shadow(
                                elevation = 14.dp,
                                shape = CircleShape,
                                ambientColor = palette.primary.copy(alpha = 0.25f),
                                spotColor = palette.primary.copy(alpha = 0.28f)
                            ),
                        shape = CircleShape,
                        color = Color.White
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (isBabyMode) strings.babyAgeLabel else strings.pregnancyAgeLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.primary,
                                fontFamily = fontFamily,
                                maxLines = 1
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            if (isBabyMode) {
                                val heroLines = formatBabyAgeHeroLines(babyAge, isFarsi)
                                Text(
                                    text = heroLines.first,
                                    fontSize = if (heroLines.first.length > 10) 21.sp else 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A2424),
                                    fontFamily = fontFamily,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                                if (heroLines.second.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = heroLines.second,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF4B5959),
                                        fontFamily = fontFamily,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            } else {
                                val weekStr = formatNumberLocalized(calculatedWeek, isFarsi)
                                val dayStr = formatNumberLocalized(calculatedDays, isFarsi)
                                Text(
                                    text = if (isFarsi) "$weekStr هفته" else "$weekStr weeks",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A2424),
                                    fontFamily = fontFamily,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isFarsi) "و $dayStr روز" else "& $dayStr days",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF4B5959),
                                    fontFamily = fontFamily,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 4. Clickable Current Date caption below orb
                Surface(
                    onClick = { showCurrentDatePicker = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_pick_current_date"),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, Color(0xFFE0E5E5))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${strings.currentDateTitle}: $displayCurrentDateText",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF233030),
                            fontFamily = fontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = strings.changeDateHint,
                            tint = Color(0xFF7D8A8A),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                // 5. Baby Mode ONLY: Growth Movie & Photo Album actions inside Home
                if (isBabyMode) {
                    Spacer(modifier = Modifier.height(22.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                            .padding(horizontal = 8.dp),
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
                                modifier = Modifier.size(19.dp)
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
                                containerColor = Color.White.copy(alpha = 0.9f),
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
                }

                Spacer(modifier = Modifier.weight(0.65f).heightIn(min = 24.dp))

                // 6. Hiddify-style bottom Quick Actions pill chip above NavigationBar
                Surface(
                    onClick = { showQuickActionsSheet = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .padding(bottom = 10.dp)
                        .testTag("btn_quick_actions"),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                    color = palette.primary.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.quickActionsLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.primaryDark,
                            fontFamily = fontFamily,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = null,
                            tint = palette.primaryDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionSheetItem(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    fontFamily: FontFamily,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF7F9F9)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(28.dp),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D2828),
                    fontFamily = fontFamily
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Color(0xFF6B7878),
                    fontFamily = fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun formatBabyAgeHeroLines(age: BabyAge, isFarsi: Boolean): Pair<String, String> {
    return if (isFarsi) {
        when {
            age.years == 0 && age.months == 0 -> toPersianNumbers("${age.days} روز") to ""
            age.years == 0 && age.days == 0 -> toPersianNumbers("${age.months} ماه") to ""
            age.years == 0 -> toPersianNumbers("${age.months} ماه") to toPersianNumbers("و ${age.days} روز")
            age.months == 0 && age.days == 0 -> toPersianNumbers("${age.years} سال") to ""
            age.days == 0 -> toPersianNumbers("${age.years} سال") to toPersianNumbers("و ${age.months} ماه")
            age.months == 0 -> toPersianNumbers("${age.years} سال") to toPersianNumbers("و ${age.days} روز")
            else -> toPersianNumbers("${age.years} سال و ${age.months} ماه") to toPersianNumbers("و ${age.days} روز")
        }
    } else {
        when {
            age.years == 0 && age.months == 0 -> "${age.days} days" to ""
            age.years == 0 && age.days == 0 -> "${age.months} mo" to ""
            age.years == 0 -> "${age.months} mo" to "& ${age.days} days"
            age.months == 0 && age.days == 0 -> "${age.years} yr" to ""
            age.days == 0 -> "${age.years} yr" to "& ${age.months} mo"
            age.months == 0 -> "${age.years} yr" to "& ${age.days} days"
            else -> "${age.years}y ${age.months}m" to "& ${age.days}d"
        }
    }
}
