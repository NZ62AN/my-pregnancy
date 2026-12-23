package com.abidarteam.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.res.ResourcesCompat
import com.abidarteam.R
import com.abidarteam.ui.AppStrings
import com.abidarteam.ui.theme.LocalAppPalette
import com.abidarteam.ui.toPersianNumbers
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val DialBackgroundColor = Color(0xFFEDE8F0)
private val InactiveTileColor = Color(0xFFEDE8F0)
private val InactiveTextColor = Color(0xFF202A2A)

@Composable
fun ModernTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    title: String,
    isFarsi: Boolean,
    strings: AppStrings,
    fontFamily: FontFamily,
    onTimeSelected: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalAppPalette.current
    val layoutDirection = if (isFarsi) LayoutDirection.Rtl else LayoutDirection.Ltr

    var selectedHour by remember { mutableIntStateOf(initialHour.coerceIn(0, 23)) }
    var selectedMinute by remember { mutableIntStateOf(initialMinute.coerceIn(0, 59)) }
    var isPickingHour by remember { mutableStateOf(true) }

    val labelTypeface = remember(isFarsi) {
        if (isFarsi) {
            try {
                ResourcesCompat.getFont(context, R.font.vazirmatn_medium) ?: Typeface.DEFAULT
            } catch (_: Exception) {
                Typeface.DEFAULT
            }
        } else {
            Typeface.DEFAULT
        }
    }

    fun formatTwoDigits(value: Int): String {
        val raw = String.format(Locale.US, "%02d", value)
        return if (isFarsi) toPersianNumbers(raw) else raw
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 352.dp)
                    .testTag("modern_time_picker_dialog"),
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header title
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF424D4D),
                        fontFamily = fontFamily,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Digital HH : MM selector tiles (always LTR order)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TimeDisplayTile(
                                text = formatTwoDigits(selectedHour),
                                active = isPickingHour,
                                activeBackground = palette.softSurface,
                                activeTextColor = palette.primary,
                                fontFamily = fontFamily,
                                onClick = { isPickingHour = true },
                                modifier = Modifier.testTag("time_tile_hour")
                            )

                            Text(
                                text = ":",
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Bold,
                                color = InactiveTextColor,
                                fontFamily = fontFamily,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )

                            TimeDisplayTile(
                                text = formatTwoDigits(selectedMinute),
                                active = !isPickingHour,
                                activeBackground = palette.softSurface,
                                activeTextColor = palette.primary,
                                fontFamily = fontFamily,
                                onClick = { isPickingHour = false },
                                modifier = Modifier.testTag("time_tile_minute")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // 24-Hour Analog Clock Dial
                    ClockDial24Hour(
                        hour = selectedHour,
                        minute = selectedMinute,
                        isPickingHour = isPickingHour,
                        isFarsi = isFarsi,
                        accentColor = palette.primary,
                        typeface = labelTypeface,
                        onHourChanged = { selectedHour = it },
                        onMinuteChanged = { selectedMinute = it },
                        onHourSelectionFinished = { isPickingHour = false },
                        modifier = Modifier.size(256.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Footer Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_time_picker_cancel")
                        ) {
                            Text(
                                text = strings.cancel,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF6B7777),
                                fontFamily = fontFamily
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Button(
                            onClick = { onTimeSelected(selectedHour, selectedMinute) },
                            modifier = Modifier
                                .height(48.dp)
                                .widthIn(min = 84.dp)
                                .testTag("btn_time_picker_confirm"),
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

@Composable
private fun TimeDisplayTile(
    text: String,
    active: Boolean,
    activeBackground: Color,
    activeTextColor: Color,
    fontFamily: FontFamily,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .width(96.dp)
            .height(74.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (active) activeBackground else InactiveTileColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = 42.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                color = if (active) activeTextColor else InactiveTextColor,
                fontFamily = fontFamily,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ClockDial24Hour(
    hour: Int,
    minute: Int,
    isPickingHour: Boolean,
    isFarsi: Boolean,
    accentColor: Color,
    typeface: Typeface,
    onHourChanged: (Int) -> Unit,
    onMinuteChanged: (Int) -> Unit,
    onHourSelectionFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentIsPickingHour by rememberUpdatedState(isPickingHour)
    val currentOnHourChanged by rememberUpdatedState(onHourChanged)
    val currentOnMinuteChanged by rememberUpdatedState(onMinuteChanged)
    val currentOnHourFinished by rememberUpdatedState(onHourSelectionFinished)

    val density = LocalDensity.current
    val outerTextSizePx = with(density) { 15.sp.toPx() }
    val innerTextSizePx = with(density) { 13.sp.toPx() }
    val strokePx = with(density) { 2.dp.toPx() }
    val knobRadiusPx = with(density) { 21.dp.toPx() }
    val centerDotRadiusPx = with(density) { 4.dp.toPx() }
    val subMinuteDotRadiusPx = with(density) { 3.5.dp.toPx() }

    val textPaint = remember(typeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            this.typeface = typeface
        }
    }

    fun formatLabel(raw: String): String = if (isFarsi) toPersianNumbers(raw) else raw

    fun handlePointer(offset: Offset, width: Float, height: Float) {
        val cx = width / 2f
        val cy = height / 2f
        val maxR = minOf(cx, cy)
        val dx = offset.x - cx
        val dy = offset.y - cy
        val dist = hypot(dx, dy)
        val angleDeg = (Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 90.0 + 360.0) % 360.0

        if (currentIsPickingHour) {
            val slot = ((angleDeg + 15.0) / 30.0).toInt() % 12
            val isInnerRing = dist < maxR * 0.63f
            val pickedHour = if (isInnerRing) slot + 12 else slot
            currentOnHourChanged(pickedHour)
        } else {
            val pickedMinute = ((angleDeg + 3.0) / 6.0).toInt() % 60
            currentOnMinuteChanged(pickedMinute)
        }
    }

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        handlePointer(offset, size.width.toFloat(), size.height.toFloat())
                        if (currentIsPickingHour) {
                            currentOnHourFinished()
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            handlePointer(offset, size.width.toFloat(), size.height.toFloat())
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            handlePointer(change.position, size.width.toFloat(), size.height.toFloat())
                        },
                        onDragEnd = {
                            if (currentIsPickingHour) {
                                currentOnHourFinished()
                            }
                        }
                    )
                }
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = minOf(cx, cy)
            val outerR = maxR * 0.80f
            val innerR = maxR * 0.50f

            // Circular dial surface
            drawCircle(
                color = DialBackgroundColor,
                radius = maxR,
                center = Offset(cx, cy)
            )

            // Active selector geometry
            val isInnerSelectedHour = isPickingHour && hour >= 12
            val selectorAngleDeg = if (isPickingHour) {
                (hour % 12) * 30.0 - 90.0
            } else {
                minute * 6.0 - 90.0
            }
            val selectorRadius = if (isInnerSelectedHour) innerR else outerR
            val selectorRad = selectorAngleDeg * PI / 180.0
            val knobCenter = Offset(
                x = cx + (selectorRadius * cos(selectorRad)).toFloat(),
                y = cy + (selectorRadius * sin(selectorRad)).toFloat()
            )

            // Hand line + center dot + knob
            drawLine(
                color = accentColor,
                start = Offset(cx, cy),
                end = knobCenter,
                strokeWidth = strokePx
            )
            drawCircle(
                color = accentColor,
                radius = centerDotRadiusPx,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = accentColor,
                radius = knobRadiusPx,
                center = knobCenter
            )

            if (isPickingHour) {
                // Outer ring: 0 (top), 1..11 clockwise
                textPaint.textSize = outerTextSizePx
                for (h in 0..11) {
                    val rad = (h * 30.0 - 90.0) * PI / 180.0
                    val x = cx + (outerR * cos(rad)).toFloat()
                    val y = cy + (outerR * sin(rad)).toFloat()
                    textPaint.color = if (hour == h) Color.White.toArgb() else InactiveTextColor.toArgb()
                    val baseline = y - (textPaint.ascent() + textPaint.descent()) / 2f
                    drawContext.canvas.nativeCanvas.drawText(formatLabel(h.toString()), x, baseline, textPaint)
                }

                // Inner ring: 12 (top), 13..23 clockwise
                textPaint.textSize = innerTextSizePx
                for (h in 12..23) {
                    val rad = ((h - 12) * 30.0 - 90.0) * PI / 180.0
                    val x = cx + (innerR * cos(rad)).toFloat()
                    val y = cy + (innerR * sin(rad)).toFloat()
                    textPaint.color = if (hour == h) Color.White.toArgb() else InactiveTextColor.toArgb()
                    val baseline = y - (textPaint.ascent() + textPaint.descent()) / 2f
                    drawContext.canvas.nativeCanvas.drawText(formatLabel(h.toString()), x, baseline, textPaint)
                }
            } else {
                // Minute ring: 00, 05, 10, ..., 55
                textPaint.textSize = outerTextSizePx
                val isExactFive = minute % 5 == 0
                if (!isExactFive) {
                    drawCircle(
                        color = Color.White,
                        radius = subMinuteDotRadiusPx,
                        center = knobCenter
                    )
                }
                for (slot in 0..11) {
                    val m = slot * 5
                    val rad = (slot * 30.0 - 90.0) * PI / 180.0
                    val x = cx + (outerR * cos(rad)).toFloat()
                    val y = cy + (outerR * sin(rad)).toFloat()
                    textPaint.color = if (minute == m) Color.White.toArgb() else InactiveTextColor.toArgb()
                    val label = String.format(Locale.US, "%02d", m)
                    val baseline = y - (textPaint.ascent() + textPaint.descent()) / 2f
                    drawContext.canvas.nativeCanvas.drawText(formatLabel(label), x, baseline, textPaint)
                }
            }
        }
    }
}
