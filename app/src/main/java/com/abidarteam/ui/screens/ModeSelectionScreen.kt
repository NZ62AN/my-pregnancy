package com.abidarteam.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abidarteam.R
import com.abidarteam.ui.AppStrings
import com.abidarteam.ui.UserMode
import com.abidarteam.ui.theme.BabyTeal
import com.abidarteam.ui.theme.HotPink
import com.abidarteam.ui.theme.SoftPinkSurface
import com.abidarteam.ui.theme.SoftTealSurface

@Composable
fun ModeSelectionScreen(
    isFarsi: Boolean,
    strings: AppStrings,
    fontFamily: FontFamily,
    onToggleLanguage: () -> Unit,
    onSelectMode: (UserMode) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF7FB),
                        Color.White,
                        Color(0xFFF1FBF9)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Language Switch Pill at top-end
        Surface(
            onClick = onToggleLanguage,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .height(48.dp)
                .testTag("btn_onboarding_language"),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = strings.languageLabel,
                    tint = Color(0xFF424242),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isFarsi) "English" else "فارسی",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF424242),
                    fontFamily = fontFamily
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 72.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Logo Emblem with subtle halo
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(
                        width = 3.dp,
                        brush = Brush.linearGradient(listOf(HotPink, BabyTeal)),
                        shape = CircleShape
                    )
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_preg_woman),
                    contentDescription = strings.onboardingTitle,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = strings.onboardingTitle,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F1F1F),
                textAlign = TextAlign.Center,
                fontFamily = fontFamily
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = strings.onboardingSubtitle,
                fontSize = 15.sp,
                color = Color(0xFF616161),
                textAlign = TextAlign.Center,
                lineHeight = 24.sp,
                fontFamily = fontFamily
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Option 1: Pregnant Mode (Pink Theme)
            ModeSelectionCard(
                title = strings.onboardingPregnantTitle,
                description = strings.onboardingPregnantDesc,
                icon = Icons.Default.Favorite,
                accentColor = HotPink,
                surfaceColor = SoftPinkSurface,
                fontFamily = fontFamily,
                testTag = "card_mode_pregnant",
                onClick = { onSelectMode(UserMode.PREGNANT) }
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Option 2: Baby Mode (Teal Theme)
            ModeSelectionCard(
                title = strings.onboardingBabyTitle,
                description = strings.onboardingBabyDesc,
                icon = Icons.Default.ChildCare,
                accentColor = BabyTeal,
                surfaceColor = SoftTealSurface,
                fontFamily = fontFamily,
                testTag = "card_mode_baby",
                onClick = { onSelectMode(UserMode.BABY) }
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = strings.onboardingHint,
                fontSize = 13.sp,
                color = Color(0xFF8E8E93),
                textAlign = TextAlign.Center,
                fontFamily = fontFamily
            )
        }
    }
}

@Composable
private fun ModeSelectionCard(
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    surfaceColor: Color,
    fontFamily: FontFamily,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(24.dp),
        color = surfaceColor,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f)),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    fontFamily = fontFamily
                )
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = Color(0xFF4F4F4F),
                    lineHeight = 20.sp,
                    fontFamily = fontFamily
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}
