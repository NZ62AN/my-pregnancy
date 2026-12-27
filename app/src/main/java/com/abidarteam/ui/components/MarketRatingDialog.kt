package com.abidarteam.ui.components

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abidarteam.ui.AppStrings
import com.abidarteam.ui.theme.LocalAppPalette

fun isPackageInstalled(context: Context, packageName: String): Boolean {
    return try {
        context.packageManager.getPackageInfo(packageName, 0)
        true
    } catch (_: Exception) {
        false
    }
}

fun getInstallerMarket(context: Context): String? {
    fun mapPackage(pkg: String?): String? = when (pkg) {
        "com.farsitel.bazaar" -> "bazaar"
        "ir.mservices.market" -> "myket"
        else -> null
    }

    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val info = context.packageManager.getInstallSourceInfo(context.packageName)
            mapPackage(info.installingPackageName) ?: mapPackage(info.initiatingPackageName)
        } else {
            @Suppress("DEPRECATION")
            mapPackage(context.packageManager.getInstallerPackageName(context.packageName))
        }
    } catch (_: Exception) {
        null
    }
}

fun openBazaarCommentBox(context: Context): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_EDIT).apply {
            data = Uri.parse("bazaar://details?id=${context.packageName}")
            setPackage("com.farsitel.bazaar")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }
}

fun openMyketCommentBox(context: Context): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("myket://comment?id=${context.packageName}")
            setPackage("ir.mservices.market")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }
}

fun openMarketRatingBox(context: Context, errorMessage: String) {
    val installerMarket = getInstallerMarket(context)
    val opened = when (installerMarket) {
        "bazaar" -> openBazaarCommentBox(context) || openMyketCommentBox(context)
        "myket" -> openMyketCommentBox(context) || openBazaarCommentBox(context)
        else -> {
            if (isPackageInstalled(context, "com.farsitel.bazaar")) {
                openBazaarCommentBox(context)
            } else if (isPackageInstalled(context, "ir.mservices.market")) {
                openMyketCommentBox(context)
            } else {
                openBazaarCommentBox(context) || openMyketCommentBox(context)
            }
        }
    }
    if (!opened) {
        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun MarketRatingDialog(
    strings: AppStrings,
    fontFamily: FontFamily,
    onRated: () -> Unit,
    onExitApp: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalAppPalette.current
    var selectedStars by remember { mutableIntStateOf(5) }
    val installerMarket = remember { getInstallerMarket(context) }
    val bothMarketsInstalled = remember {
        installerMarket == null &&
            isPackageInstalled(context, "com.farsitel.bazaar") &&
            isPackageInstalled(context, "ir.mservices.market")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = strings.rateDialogTitle,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontFamily = fontFamily
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = strings.rateDialogMessage,
                    fontSize = 15.sp,
                    color = Color(0xFF424242),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp,
                    fontFamily = fontFamily
                )

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (star in 1..5) {
                            IconButton(
                                onClick = {
                                    selectedStars = star
                                    onRated()
                                    openMarketRatingBox(context, strings.marketNotFoundError)
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("rate_star_$star")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Star $star",
                                    tint = if (star <= selectedStars) Color(0xFFFFC107) else Color(0xFFE0E0E0),
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                    }
                }

                if (bothMarketsInstalled) {
                    Button(
                        onClick = {
                            onRated()
                            if (!openBazaarCommentBox(context)) {
                                Toast.makeText(context, strings.marketNotFoundError, Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_rate_bazaar"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = strings.rateBazaarButton,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            fontFamily = fontFamily
                        )
                    }

                    Button(
                        onClick = {
                            onRated()
                            if (!openMyketCommentBox(context)) {
                                Toast.makeText(context, strings.marketNotFoundError, Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0091EA),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_rate_myket"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = strings.rateMyketButton,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            fontFamily = fontFamily
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            onRated()
                            openMarketRatingBox(context, strings.marketNotFoundError)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_rate_submit"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = strings.rateSubmitButton,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            fontFamily = fontFamily
                        )
                    }
                }

                TextButton(
                    onClick = {
                        onExitApp()
                        (context as? Activity)?.finish()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_rate_exit")
                ) {
                    Text(
                        text = strings.rateLaterExitButton,
                        color = Color(0xFF757575),
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        fontFamily = fontFamily
                    )
                }
            }
        },
        confirmButton = {},
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White
    )
}
