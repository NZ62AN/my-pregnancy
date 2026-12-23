package com.abidarteam.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abidarteam.data.PhotoFrameEntity
import com.abidarteam.data.PhotoStorageRepository
import com.abidarteam.reminder.ReminderFrequency
import com.abidarteam.reminder.ReminderScheduler
import com.abidarteam.timelapse.TimeLapseVideoExporter
import com.abidarteam.timelapse.VideoExportState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class PregnancyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PhotoStorageRepository(application)
    private val videoExporter = TimeLapseVideoExporter(application)

    val frames: StateFlow<List<PhotoFrameEntity>> = repository.allFrames
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val latestFrame: StateFlow<PhotoFrameEntity?> = repository.latestFrame
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    private val _reminderEnabled = MutableStateFlow(ReminderScheduler.isEnabled(application))
    val reminderEnabled: StateFlow<Boolean> = _reminderEnabled.asStateFlow()

    private val _reminderFrequency = MutableStateFlow(ReminderScheduler.getFrequency(application))
    val reminderFrequency: StateFlow<ReminderFrequency> = _reminderFrequency.asStateFlow()

    private val _reminderHour = MutableStateFlow(ReminderScheduler.getHour(application))
    val reminderHour: StateFlow<Int> = _reminderHour.asStateFlow()

    private val _reminderMinute = MutableStateFlow(ReminderScheduler.getMinute(application))
    val reminderMinute: StateFlow<Int> = _reminderMinute.asStateFlow()

    private val _videoExportState = MutableStateFlow<VideoExportState>(VideoExportState.Idle)
    val videoExportState: StateFlow<VideoExportState> = _videoExportState.asStateFlow()

    fun saveCapturedPhoto(
        sourceFile: File,
        birthGy: Int,
        birthGm: Int,
        birthGd: Int,
        captureGy: Int,
        captureGm: Int,
        captureGd: Int,
        note: String,
        onComplete: (Result<PhotoFrameEntity>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.saveCapturedFile(
                sourceFile = sourceFile,
                startGy = birthGy,
                startGm = birthGm,
                startGd = birthGd,
                captureGy = captureGy,
                captureGm = captureGm,
                captureGd = captureGd,
                note = note
            )
            onComplete(result)
        }
    }

    fun importGalleryPhoto(
        sourceUri: Uri,
        birthGy: Int,
        birthGm: Int,
        birthGd: Int,
        captureGy: Int,
        captureGm: Int,
        captureGd: Int,
        onComplete: (Result<PhotoFrameEntity>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.importFromUri(
                sourceUri = sourceUri,
                startGy = birthGy,
                startGm = birthGm,
                startGd = birthGd,
                captureGy = captureGy,
                captureGm = captureGm,
                captureGd = captureGd
            )
            onComplete(result)
        }
    }

    fun updateFrameNote(frame: PhotoFrameEntity, newNote: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updateNote(frame, newNote)
            onComplete()
        }
    }

    fun deleteFrame(frame: PhotoFrameEntity, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteFrame(frame)
            onComplete()
        }
    }

    fun exportFrameToGallery(frame: PhotoFrameEntity, onComplete: (Result<Uri>) -> Unit) {
        viewModelScope.launch {
            val result = repository.exportFrameToGallery(frame)
            onComplete(result)
        }
    }

    fun updateReminderSettings(
        enabled: Boolean,
        frequency: ReminderFrequency,
        hour: Int = _reminderHour.value,
        minute: Int = _reminderMinute.value
    ) {
        _reminderEnabled.value = enabled
        _reminderFrequency.value = frequency
        _reminderHour.value = hour
        _reminderMinute.value = minute
        ReminderScheduler.updateReminder(getApplication(), enabled, frequency, hour, minute)
    }

    fun syncReminderForMode(mode: UserMode) {
        if (mode == UserMode.PREGNANT) {
            // Pause reminders in WorkManager while preserving saved preference
            androidx.work.WorkManager.getInstance(getApplication())
                .cancelUniqueWork("pregnancy_periodic_photo_reminder")
        } else if (_reminderEnabled.value) {
            ReminderScheduler.updateReminder(
                getApplication(),
                true,
                _reminderFrequency.value,
                _reminderHour.value,
                _reminderMinute.value
            )
        }
    }

    fun exportTimeLapseVideo(
        framesList: List<PhotoFrameEntity>,
        babyBirthGy: Int,
        babyBirthGm: Int,
        babyBirthGd: Int,
        speedMultiplier: Float,
        showWatermark: Boolean,
        isJalali: Boolean,
        isFarsi: Boolean,
        strings: AppStrings
    ) {
        if (_videoExportState.value is VideoExportState.Exporting) return
        viewModelScope.launch {
            _videoExportState.value = VideoExportState.Exporting(
                progress = 0f,
                currentFrame = 0,
                totalFrames = framesList.size
            )
            val resultState = videoExporter.exportVideo(
                frames = framesList,
                babyBirthGy = babyBirthGy,
                babyBirthGm = babyBirthGm,
                babyBirthGd = babyBirthGd,
                speedMultiplier = speedMultiplier,
                showWatermark = showWatermark,
                isJalali = isJalali,
                isFarsi = isFarsi,
                strings = strings
            ) { progress, current, total ->
                _videoExportState.value = VideoExportState.Exporting(
                    progress = progress,
                    currentFrame = current,
                    totalFrames = total
                )
            }
            _videoExportState.value = resultState
        }
    }

    fun saveExportedVideoToUri(tempFile: File, destinationUri: Uri) {
        viewModelScope.launch {
            _videoExportState.value = videoExporter.copyTempFileToUri(tempFile, destinationUri)
        }
    }

    fun resetVideoExportState() {
        _videoExportState.value = VideoExportState.Idle
    }
}
