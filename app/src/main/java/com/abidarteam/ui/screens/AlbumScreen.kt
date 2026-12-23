package com.abidarteam.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.abidarteam.data.PhotoFrameEntity
import com.abidarteam.reminder.ReminderFrequency
import com.abidarteam.ui.AppStrings
import com.abidarteam.ui.calculateBabyAge
import com.abidarteam.ui.components.ReminderConfigSection
import com.abidarteam.ui.formatLocalizedDate
import com.abidarteam.ui.theme.LocalAppPalette
import java.io.File

@Composable
fun AlbumScreen(
    frames: List<PhotoFrameEntity>,
    babyBirthGy: Int,
    babyBirthGm: Int,
    babyBirthGd: Int,
    reminderEnabled: Boolean,
    reminderFrequency: ReminderFrequency,
    reminderHour: Int,
    reminderMinute: Int,
    isJalali: Boolean,
    isFarsi: Boolean,
    strings: AppStrings,
    fontFamily: FontFamily,
    onReminderChanged: (Boolean, ReminderFrequency, Int, Int) -> Unit,
    onOpenCamera: () -> Unit,
    onImportGalleryUri: (Uri) -> Unit,
    onOpenTimeLapse: () -> Unit,
    onUpdateNote: (PhotoFrameEntity, String) -> Unit,
    onExportToGallery: (PhotoFrameEntity) -> Unit,
    onDeleteFrame: (PhotoFrameEntity) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalAppPalette.current
    var selectedFramePair by remember { mutableStateOf<Pair<Int, PhotoFrameEntity>?>(null) }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onImportGalleryUri(uri)
        }
    }

    BackHandler {
        if (selectedFramePair != null) {
            selectedFramePair = null
        } else {
            onBack()
        }
    }

    selectedFramePair?.let { (index, frame) ->
        var editedNote by remember(frame.id) { mutableStateOf(frame.note) }
        val dateText = formatLocalizedDate(frame.gYear, frame.gMonth, frame.gDay, isJalali, isFarsi)
        val frameAge = calculateBabyAge(
            birthGy = babyBirthGy,
            birthGm = babyBirthGm,
            birthGd = babyBirthGd,
            currentGy = frame.gYear,
            currentGm = frame.gMonth,
            currentGd = frame.gDay
        )
        val ageShort = strings.babyAgeShortFormat(frameAge)

        AlertDialog(
            onDismissRequest = { selectedFramePair = null },
            title = {
                Text(
                    text = "${strings.frameBadgeFormat(index + 1, ageShort)} • $dateText",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    fontFamily = fontFamily
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = File(frame.filePath),
                        contentDescription = strings.frameDetailTitle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.darkBackdrop),
                        contentScale = ContentScale.Fit
                    )

                    Text(
                        text = strings.babyAgeFormat(frameAge),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primary,
                        fontFamily = fontFamily
                    )

                    OutlinedTextField(
                        value = editedNote,
                        onValueChange = { if (it.length <= 120) editedNote = it },
                        label = { Text(strings.noteLabel, fontFamily = fontFamily) },
                        placeholder = { Text(strings.noteHint, fontFamily = fontFamily) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_detail_note"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.primary,
                            focusedLabelColor = palette.primary,
                            cursorColor = palette.primary
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onExportToGallery(frame) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_export_frame_gallery"),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, palette.primary),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = strings.saveToGallery,
                                color = palette.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                onDeleteFrame(frame)
                                selectedFramePair = null
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("btn_delete_frame"),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, Color(0xFFD32F2F)),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = strings.deleteFrame,
                                tint = Color(0xFFD32F2F),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateNote(frame, editedNote)
                        selectedFramePair = null
                    },
                    modifier = Modifier.testTag("btn_save_detail_note"),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = strings.saveNote,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedFramePair = null }) {
                    Text(
                        text = strings.cancel,
                        color = Color(0xFF757575),
                        fontFamily = fontFamily
                    )
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Top Header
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
                onClick = onBack,
                modifier = Modifier.testTag("btn_album_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.cancel,
                    tint = Color.White
                )
            }
            Text(
                text = strings.albumTitle,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontFamily = fontFamily,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.22f)
            ) {
                Text(
                    text = strings.framesCountFormat(frames.size),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Top Reminder Banner
        ReminderConfigSection(
            reminderEnabled = reminderEnabled,
            reminderFrequency = reminderFrequency,
            reminderHour = reminderHour,
            reminderMinute = reminderMinute,
            onReminderChanged = onReminderChanged,
            strings = strings,
            isFarsi = isFarsi,
            fontFamily = fontFamily,
            compact = true,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        // Main Content Grid or Empty State
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (frames.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = CircleShape,
                        color = palette.softSurface
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = strings.emptyAlbumTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        fontFamily = fontFamily
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.emptyAlbumSubtitle,
                        fontSize = 14.sp,
                        color = Color(0xFF757575),
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        fontFamily = fontFamily
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("grid_album_frames"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(frames, key = { _, item -> item.id }) { index, frame ->
                        val dateText = formatLocalizedDate(
                            frame.gYear,
                            frame.gMonth,
                            frame.gDay,
                            isJalali,
                            isFarsi
                        )
                        val frameAge = calculateBabyAge(
                            birthGy = babyBirthGy,
                            birthGm = babyBirthGm,
                            birthGd = babyBirthGd,
                            currentGy = frame.gYear,
                            currentGm = frame.gMonth,
                            currentGd = frame.gDay
                        )
                        val ageShort = strings.babyAgeShortFormat(frameAge)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedFramePair = index to frame }
                                .testTag("card_album_frame_$index"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.softSurface),
                            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.22f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.85f)
                                        .background(palette.darkBackdrop)
                                ) {
                                    AsyncImage(
                                        model = File(frame.filePath),
                                        contentDescription = strings.frameBadgeFormat(index + 1, ageShort),
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        color = palette.primary.copy(alpha = 0.92f)
                                    ) {
                                        Text(
                                            text = strings.frameBadgeFormat(index + 1, ageShort),
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = fontFamily,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = dateText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black,
                                        fontFamily = fontFamily,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (frame.note.isNotBlank()) {
                                        Text(
                                            text = frame.note,
                                            fontSize = 11.sp,
                                            color = Color(0xFF757575),
                                            fontFamily = fontFamily,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Modern Capsule Bottom Action Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onOpenCamera,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_album_take_photo"),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.takePhotoShort,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = {
                        openDocumentLauncher.launch(arrayOf("image/*"))
                    },
                    modifier = Modifier
                        .weight(0.85f)
                        .height(48.dp)
                        .testTag("btn_album_gallery"),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.2.dp, palette.primary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.softSurface,
                        contentColor = palette.primary
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.galleryShort,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (frames.isEmpty()) {
                            Toast.makeText(context, strings.noFramesYetToast, Toast.LENGTH_SHORT).show()
                        } else {
                            onOpenTimeLapse()
                        }
                    },
                    modifier = Modifier
                        .weight(1.05f)
                        .height(48.dp)
                        .testTag("btn_album_timelapse"),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.2.dp, palette.primary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = palette.softSurface,
                        contentColor = palette.primary
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.timeLapseShort,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
