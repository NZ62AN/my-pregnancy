package com.abidarteam.timelapse

import android.net.Uri
import java.io.File

sealed interface VideoExportState {
    data object Idle : VideoExportState
    data class Exporting(
        val progress: Float,
        val currentFrame: Int,
        val totalFrames: Int
    ) : VideoExportState

    data class Success(
        val outputUri: Uri,
        val localCacheFile: File,
        val savedToPublicGallery: Boolean
    ) : VideoExportState

    data class NeedsSaveLocation(
        val tempFile: File
    ) : VideoExportState

    data class Error(
        val message: String
    ) : VideoExportState
}
