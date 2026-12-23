package com.abidarteam.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.abidarteam.data.PhotoFrameEntity
import com.abidarteam.timelapse.VideoExportState
import com.abidarteam.ui.AppStrings
import com.abidarteam.ui.calculateBabyAge
import com.abidarteam.ui.formatLocalizedDate
import com.abidarteam.ui.theme.LocalAppPalette
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun TimeLapsePlayerScreen(
    frames: List<PhotoFrameEntity>,
    babyBirthGy: Int,
    babyBirthGm: Int,
    babyBirthGd: Int,
    exportState: VideoExportState,
    isJalali: Boolean,
    isFarsi: Boolean,
    strings: AppStrings,
    fontFamily: FontFamily,
    onExportVideo: (speedMultiplier: Float, showWatermark: Boolean) -> Unit,
    onSaveTempVideoToUri: (tempFile: File, uri: Uri) -> Unit,
    onResetExportState: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalAppPalette.current
    var currentIndex by remember(frames.size) { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(frames.size > 1) }
    var speedMultiplier by remember { mutableFloatStateOf(1f) }
    var showBottomWatermark by remember { mutableStateOf(true) }

    val speedOptions = remember { listOf(0.5f, 1f, 2f, 4f) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("video/mp4")
    ) { uri: Uri? ->
        val current = exportState
        if (uri != null && current is VideoExportState.NeedsSaveLocation) {
            onSaveTempVideoToUri(current.tempFile, uri)
        } else {
            onResetExportState()
        }
    }

    LaunchedEffect(exportState) {
        if (exportState is VideoExportState.NeedsSaveLocation) {
            createDocumentLauncher.launch("MyBaby_TimeLapse.mp4")
        } else if (exportState is VideoExportState.Success) {
            Toast.makeText(context, strings.videoSavedToast, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(isPlaying, currentIndex, speedMultiplier, frames.size) {
        if (isPlaying && frames.size > 1) {
            val stepDelayMs = (1000L / speedMultiplier).toLong().coerceAtLeast(180L)
            delay(stepDelayMs)
            if (currentIndex < frames.lastIndex) {
                currentIndex++
            } else {
                isPlaying = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onResetExportState()
        }
    }

    BackHandler {
        onResetExportState()
        onBack()
    }

    val safeIndex = currentIndex.coerceIn(0, (frames.size - 1).coerceAtLeast(0))
    val activeFrame = frames.getOrNull(safeIndex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.darkBackdrop)
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.primary)
                .statusBarsPadding()
                .height(60.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    onResetExportState()
                    onBack()
                },
                modifier = Modifier.testTag("btn_player_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.doneShort,
                    tint = Color.White
                )
            }
            Text(
                text = strings.playerTitle,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontFamily = fontFamily,
                modifier = Modifier.weight(1f)
            )
            if (frames.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = strings.frameCounterFormat(safeIndex + 1, frames.size),
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Frame Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(14.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color.Black)
        ) {
            if (activeFrame != null) {
                Crossfade(
                    targetState = activeFrame,
                    animationSpec = tween(durationMillis = 220),
                    label = "timelapse_crossfade"
                ) { frameToShow ->
                    AsyncImage(
                        model = File(frameToShow.filePath),
                        contentDescription = strings.frameCounterFormat(safeIndex + 1, frames.size),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }

                val captureDateText = formatLocalizedDate(
                    gYear = activeFrame.gYear,
                    gMonth = activeFrame.gMonth,
                    gDay = activeFrame.gDay,
                    isJalali = isJalali,
                    isFarsi = isFarsi
                )
                val activeAge = calculateBabyAge(
                    birthGy = babyBirthGy,
                    birthGm = babyBirthGm,
                    birthGd = babyBirthGd,
                    currentGy = activeFrame.gYear,
                    currentGm = activeFrame.gMonth,
                    currentGd = activeFrame.gDay
                )
                val activeAgeShort = strings.babyAgeShortFormat(activeAge)

                // Dedicated always-visible Capture Date Pill at top-start
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .testTag("pill_capture_date"),
                    shape = RoundedCornerShape(20.dp),
                    color = palette.primary.copy(alpha = 0.92f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = captureDateText,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                            maxLines = 1
                        )
                    }
                }

                // Watermark toggle button at top-end
                IconButton(
                    onClick = { showBottomWatermark = !showBottomWatermark },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .testTag("btn_toggle_watermark")
                ) {
                    Icon(
                        imageVector = if (showBottomWatermark) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = strings.watermarkToggleLabel,
                        tint = if (showBottomWatermark) palette.accentLight else Color.White
                    )
                }

                // Toggleable Bottom Watermark Pill (baby age, date, and note)
                if (showBottomWatermark) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("pill_bottom_watermark"),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Black.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$activeAgeShort • $captureDateText",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamily,
                                textAlign = TextAlign.Center
                            )
                            if (activeFrame.note.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = activeFrame.note,
                                    color = palette.accentTextSoft,
                                    fontSize = 12.sp,
                                    fontFamily = fontFamily,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Playback & Export Controls Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (frames.size > 1) {
                    Slider(
                        value = safeIndex.toFloat(),
                        onValueChange = {
                            isPlaying = false
                            currentIndex = it.toInt().coerceIn(0, frames.lastIndex)
                        },
                        valueRange = 0f..frames.lastIndex.toFloat(),
                        steps = (frames.size - 2).coerceAtLeast(0),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("slider_timelapse_scrubber"),
                        colors = SliderDefaults.colors(
                            thumbColor = palette.primary,
                            activeTrackColor = palette.primary,
                            inactiveTrackColor = Color(0xFFE0E0E0)
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (!isPlaying && safeIndex >= frames.lastIndex) {
                                    currentIndex = 0
                                }
                                isPlaying = !isPlaying
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(palette.primary)
                                .testTag("btn_play_pause")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.White
                            )
                        }

                        IconButton(
                            onClick = {
                                currentIndex = 0
                                isPlaying = frames.size > 1
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(palette.softSurface)
                                .testTag("btn_replay")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Replay,
                                contentDescription = "Replay",
                                tint = palette.primary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        speedOptions.forEach { spd ->
                            val selected = speedMultiplier == spd
                            val label = if (spd == 0.5f) "0.5x" else "${spd.toInt()}x"
                            Surface(
                                onClick = { speedMultiplier = spd },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("chip_speed_$label"),
                                shape = RoundedCornerShape(24.dp),
                                color = if (selected) palette.primary else palette.softSurface,
                                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.4f))
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (selected) Color.White else palette.primary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                when (exportState) {
                    is VideoExportState.Idle,
                    is VideoExportState.NeedsSaveLocation -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onExportVideo(speedMultiplier, showBottomWatermark) },
                                enabled = frames.isNotEmpty(),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("btn_save_video"),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.primary,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VideoFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.saveVideoShort,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    fontFamily = fontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    onResetExportState()
                                    onBack()
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("btn_player_done_idle"),
                                shape = RoundedCornerShape(24.dp),
                                border = BorderStroke(1.2.dp, palette.primary),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = palette.softSurface,
                                    contentColor = palette.primary
                                ),
                                contentPadding = PaddingValues(horizontal = 18.dp)
                            ) {
                                Text(
                                    text = strings.doneShort,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    fontFamily = fontFamily,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    is VideoExportState.Exporting -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strings.exportingVideoFormat(
                                    exportState.currentFrame,
                                    exportState.totalFrames
                                ),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.primary,
                                fontFamily = fontFamily
                            )
                            LinearProgressIndicator(
                                progress = { exportState.progress.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = palette.primary,
                                trackColor = palette.softSurface
                            )
                        }
                    }

                    is VideoExportState.Success -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val shareUri = runCatching {
                                        FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            exportState.localCacheFile
                                        )
                                    }.getOrElse { exportState.outputUri }

                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "video/mp4"
                                        putExtra(Intent.EXTRA_STREAM, shareUri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, strings.shareShort)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("btn_share_video"),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.primary,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.shareShort,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    fontFamily = fontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    onResetExportState()
                                    onBack()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("btn_done_video"),
                                shape = RoundedCornerShape(24.dp),
                                border = BorderStroke(1.2.dp, palette.primary),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = palette.softSurface,
                                    contentColor = palette.primary
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.doneShort,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    fontFamily = fontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    is VideoExportState.Error -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = exportState.message,
                                fontSize = 12.sp,
                                color = Color(0xFFD32F2F),
                                fontFamily = fontFamily,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onExportVideo(speedMultiplier, showBottomWatermark) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("btn_retry_video"),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.primary,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.retryShort,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        fontFamily = fontFamily,
                                        maxLines = 1
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        onResetExportState()
                                        onBack()
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("btn_done_error"),
                                    shape = RoundedCornerShape(24.dp),
                                    border = BorderStroke(1.2.dp, palette.primary),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = palette.softSurface,
                                        contentColor = palette.primary
                                    )
                                ) {
                                    Text(
                                        text = strings.doneShort,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        fontFamily = fontFamily,
                                        maxLines = 1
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
