package com.abidarteam.update

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.net.Uri
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.content.pm.PackageInfoCompat
import com.abidarteam.BuildConfig
import com.abidarteam.ui.components.getInstallerMarket
import com.abidarteam.ui.components.isPackageInstalled
import com.farsitel.bazaar.IUpdateCheckService
import com.farsitel.bazaar.updater.BazaarUpdater
import com.farsitel.bazaar.updater.NewVersionState
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

private const val TAG = "AppUpdater"
const val BAZAAR_PACKAGE = "com.farsitel.bazaar"
const val MYKET_PACKAGE = "ir.mservices.market"
private const val BAZAAR_UPDATE_SERVICE_ACTION = "com.farsitel.bazaar.service.UpdateCheckService.BIND"
private const val BAZAAR_REMOTE_VERSION_MIN_CODE = 2400700L
private const val BAZAAR_NEW_VERSION_STATE_DOWNLOADED = 3
private const val BAZAAR_NEW_VERSION_STATE_AVAILABLE = 2

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data class UpToDate(
        val installedVersionName: String = BuildConfig.VERSION_NAME,
        val installedVersionCode: Long = BuildConfig.VERSION_CODE.toLong(),
        val canOpenBazaarPage: Boolean = false
    ) : UpdateCheckState

    data class UpdateAvailable(
        val targetVersionCode: Long = 0L
    ) : UpdateCheckState

    data class DownloadedReadyToInstall(
        val targetVersionCode: Long = 0L
    ) : UpdateCheckState

    data object ChooseMarket : UpdateCheckState
    data class Error(
        val message: String? = null,
        val canOpenBazaarPage: Boolean = false
    ) : UpdateCheckState
}

enum class PreferredUpdateMarket {
    AUTO,
    BAZAAR,
    MYKET
}

object AppUpdater {

    private val mainHandler = Handler(Looper.getMainLooper())

    private fun runOnMain(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action()
        } else {
            mainHandler.post(action)
        }
    }

    private fun getInstalledVersionCode(context: Context): Long {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            PackageInfoCompat.getLongVersionCode(info)
        } catch (_: Exception) {
            BuildConfig.VERSION_CODE.toLong()
        }
    }

    private fun getBazaarVersionCode(context: Context): Long {
        return try {
            val info = context.packageManager.getPackageInfo(BAZAAR_PACKAGE, 0)
            PackageInfoCompat.getLongVersionCode(info)
        } catch (_: Exception) {
            -1L
        }
    }

    /**
     * Resolves which market should handle the update check according to install source
     * and installed store apps, matching Cafe Bazaar & Myket guidelines.
     */
    fun checkForUpdate(
        context: Context,
        preferredMarket: PreferredUpdateMarket = PreferredUpdateMarket.AUTO,
        onState: (UpdateCheckState) -> Unit,
        onMyketLaunched: () -> Unit,
        onNoMarketFound: () -> Unit
    ) {
        when (preferredMarket) {
            PreferredUpdateMarket.BAZAAR -> {
                checkBazaarUpdate(context, onState)
                return
            }
            PreferredUpdateMarket.MYKET -> {
                if (launchMyketInAppUpdate(context)) {
                    onMyketLaunched()
                    onState(UpdateCheckState.Idle)
                } else {
                    onState(UpdateCheckState.Idle)
                    onNoMarketFound()
                }
                return
            }
            PreferredUpdateMarket.AUTO -> Unit
        }

        val installer = getInstallerMarket(context)
        val hasBazaar = isPackageInstalled(context, BAZAAR_PACKAGE)
        val hasMyket = isPackageInstalled(context, MYKET_PACKAGE)

        when {
            installer == "bazaar" && hasBazaar -> checkBazaarUpdate(context, onState)
            installer == "myket" && hasMyket -> {
                if (launchMyketInAppUpdate(context)) {
                    onMyketLaunched()
                    onState(UpdateCheckState.Idle)
                } else {
                    onState(UpdateCheckState.Idle)
                    onNoMarketFound()
                }
            }
            hasBazaar && hasMyket -> onState(UpdateCheckState.ChooseMarket)
            hasBazaar -> checkBazaarUpdate(context, onState)
            hasMyket -> {
                if (launchMyketInAppUpdate(context)) {
                    onMyketLaunched()
                    onState(UpdateCheckState.Idle)
                } else {
                    onState(UpdateCheckState.Idle)
                    onNoMarketFound()
                }
            }
            else -> {
                onState(UpdateCheckState.Idle)
                onNoMarketFound()
            }
        }
    }

    /**
     * Queries Cafe Bazaar's official BazaarUpdater SDK (`getLastUpdateState` -> `getRemoteVersionCode`).
     * When the SDK reports AlreadyUpdated or an error, we verify the raw values from
     * IUpdateCheckService so a 0 / -1 response is never falsely shown as "up to date".
     */
    fun checkBazaarUpdate(
        context: Context,
        onState: (UpdateCheckState) -> Unit
    ) {
        val appContext = context.applicationContext
        if (!isPackageInstalled(appContext, BAZAAR_PACKAGE)) {
            onState(UpdateCheckState.Error(canOpenBazaarPage = false))
            return
        }

        onState(UpdateCheckState.Checking)
        val installedCode = getInstalledVersionCode(appContext)
        val bazaarCode = getBazaarVersionCode(appContext)

        try {
            BazaarUpdater.getLastUpdateState(appContext) { result ->
                runOnMain {
                    when {
                        result.isUpdateNeeded() -> {
                            checkBazaarDownloadState(
                                appContext = appContext,
                                targetVersionCode = result.getTargetVersionCode(),
                                onState = onState
                            )
                        }
                        result.isAlreadyUpdated() -> {
                            verifyRawBazaarVersion(
                                appContext = appContext,
                                installedCode = installedCode,
                                bazaarCode = bazaarCode,
                                onState = onState
                            )
                        }
                        else -> {
                            verifyRawBazaarVersion(
                                appContext = appContext,
                                installedCode = installedCode,
                                bazaarCode = bazaarCode,
                                sdkError = result.getError()?.localizedMessage,
                                onState = onState
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "checkBazaarUpdate exception", e)
            runOnMain {
                onState(
                    UpdateCheckState.Error(
                        message = e.localizedMessage,
                        canOpenBazaarPage = true
                    )
                )
            }
        }
    }

    private fun verifyRawBazaarVersion(
        appContext: Context,
        installedCode: Long,
        bazaarCode: Long,
        sdkError: String? = null,
        onState: (UpdateCheckState) -> Unit
    ) {
        val completed = AtomicBoolean(false)
        val pkgName = appContext.packageName

        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                val conn = this
                thread(name = "bazaar-raw-check") {
                    var rawRemote = -1L
                    var rawLocal = -1L
                    var rawState = -1
                    var errText: String? = sdkError
                    try {
                        val checkService = IUpdateCheckService.Stub.asInterface(service)
                        if (checkService != null) {
                            rawLocal = try {
                                checkService.getVersionCode(pkgName)
                            } catch (e: Throwable) {
                                errText = errText ?: e.localizedMessage
                                -1L
                            }
                            if (bazaarCode >= BAZAAR_REMOTE_VERSION_MIN_CODE) {
                                rawRemote = try {
                                    checkService.getRemoteVersionCode(pkgName)
                                } catch (e: Throwable) {
                                    errText = errText ?: e.localizedMessage
                                    -1L
                                }
                            }
                            rawState = try {
                                checkService.getNewVersionState(pkgName)
                            } catch (_: Throwable) {
                                -1
                            }
                        }
                    } catch (e: Throwable) {
                        errText = errText ?: e.localizedMessage
                    } finally {
                        try {
                            appContext.unbindService(conn)
                        } catch (_: Exception) {
                        }
                    }

                    val bestRemote = maxOf(rawRemote, rawLocal)
                    Log.d(
                        TAG,
                        "rawCheck: installed=$installedCode remote=$rawRemote local=$rawLocal state=$rawState bazaar=$bazaarCode"
                    )

                    if (completed.compareAndSet(false, true)) {
                        runOnMain {
                            when {
                                rawState == BAZAAR_NEW_VERSION_STATE_DOWNLOADED -> {
                                    onState(UpdateCheckState.DownloadedReadyToInstall(bestRemote.coerceAtLeast(0L)))
                                }
                                bestRemote > installedCode || rawState == BAZAAR_NEW_VERSION_STATE_AVAILABLE -> {
                                    onState(UpdateCheckState.UpdateAvailable(bestRemote.coerceAtLeast(0L)))
                                }
                                rawRemote > 0L || rawLocal > 0L -> {
                                    onState(
                                        UpdateCheckState.UpToDate(
                                            installedVersionName = BuildConfig.VERSION_NAME,
                                            installedVersionCode = installedCode,
                                            canOpenBazaarPage = true
                                        )
                                    )
                                }
                                else -> {
                                    onState(
                                        UpdateCheckState.Error(
                                            message = errText,
                                            canOpenBazaarPage = true
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                if (completed.compareAndSet(false, true)) {
                    runOnMain {
                        onState(
                            UpdateCheckState.Error(
                                message = sdkError,
                                canOpenBazaarPage = true
                            )
                        )
                    }
                }
            }
        }

        try {
            val intent = Intent(BAZAAR_UPDATE_SERVICE_ACTION).apply {
                setPackage(BAZAAR_PACKAGE)
            }
            val bound = appContext.bindService(intent, connection, Context.BIND_AUTO_CREATE)
            if (!bound && completed.compareAndSet(false, true)) {
                onState(
                    UpdateCheckState.Error(
                        message = sdkError,
                        canOpenBazaarPage = true
                    )
                )
            } else {
                mainHandler.postDelayed({
                    if (completed.compareAndSet(false, true)) {
                        try {
                            appContext.unbindService(connection)
                        } catch (_: Exception) {
                        }
                        onState(
                            UpdateCheckState.Error(
                                message = sdkError,
                                canOpenBazaarPage = true
                            )
                        )
                    }
                }, 8000L)
            }
        } catch (e: Exception) {
            if (completed.compareAndSet(false, true)) {
                onState(
                    UpdateCheckState.Error(
                        message = e.localizedMessage ?: sdkError,
                        canOpenBazaarPage = true
                    )
                )
            }
        }
    }

    private fun checkBazaarDownloadState(
        appContext: Context,
        targetVersionCode: Long,
        onState: (UpdateCheckState) -> Unit
    ) {
        try {
            BazaarUpdater.getNewVersionState(appContext) { stateResult ->
                runOnMain {
                    when (stateResult.getState()) {
                        NewVersionState.NEW_VERSION_DOWNLOADED -> {
                            onState(UpdateCheckState.DownloadedReadyToInstall(targetVersionCode))
                        }
                        else -> {
                            onState(UpdateCheckState.UpdateAvailable(targetVersionCode))
                        }
                    }
                }
            }
        } catch (_: Exception) {
            runOnMain {
                onState(UpdateCheckState.UpdateAvailable(targetVersionCode))
            }
        }
    }

    /**
     * Triggers Cafe Bazaar's official update flow, with details-page fallback.
     */
    fun launchBazaarUpdate(context: Context): Boolean {
        return try {
            BazaarUpdater.updateApplication(context)
            true
        } catch (_: Exception) {
            openBazaarDetailsPage(context)
        }
    }

    /**
     * Launches Cafe Bazaar's installer for an already-downloaded update.
     * Falls back to standard update flow if installation window cannot be opened.
     */
    fun installBazaarDownloadedUpdate(context: Context) {
        try {
            BazaarUpdater.installDownloadedUpdate(context) { result ->
                runOnMain {
                    if (!result.isSuccess()) {
                        launchBazaarUpdate(context)
                    }
                }
            }
        } catch (_: Exception) {
            launchBazaarUpdate(context)
        }
    }

    fun openBazaarDetailsPage(context: Context): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("bazaar://details?id=${context.packageName}")
                setPackage(BAZAAR_PACKAGE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Uses Myket's official In-App Update Intent (Myket 9.8.9+):
     * https://myket.ir/docs/technical/intents/in-app-update/
     * Falls back to Myket details page on older Myket versions that don't support check-update.
     */
    fun launchMyketInAppUpdate(context: Context): Boolean {
        if (!isPackageInstalled(context, MYKET_PACKAGE)) {
            return false
        }
        val checkIntent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("myket://check-update?id=${context.packageName}")
            setPackage(MYKET_PACKAGE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(checkIntent)
            true
        } catch (_: Exception) {
            try {
                val detailsIntent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("myket://details?id=${context.packageName}")
                    setPackage(MYKET_PACKAGE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(detailsIntent)
                true
            } catch (_: Exception) {
                false
            }
        }
    }
}
