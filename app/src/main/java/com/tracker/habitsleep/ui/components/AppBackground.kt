package com.tracker.habitsleep.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.tracker.habitsleep.data.BackgroundType
import com.tracker.habitsleep.data.CustomizationState
import java.io.File

@Composable
fun AppBackground(
    customizationState: CustomizationState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (customizationState.backgroundType) {
            BackgroundType.NONE -> {
                // Default theme background
            }
            BackgroundType.GRADIENT_COSMIC -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF0B0F19),
                                    Color(0xFF1E1B4B),
                                    Color(0xFF2E1065),
                                    Color(0xFF0F172A)
                                )
                            )
                        )
                )
            }
            BackgroundType.GRADIENT_AURORA -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF022C22),
                                    Color(0xFF064E3B),
                                    Color(0xFF0F2B3B),
                                    Color(0xFF111827)
                                )
                            )
                        )
                )
            }
            BackgroundType.GRADIENT_SUNSET -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF4C0519),
                                    Color(0xFF581C87),
                                    Color(0xFF1E1B4B),
                                    Color(0xFF0F172A)
                                )
                            )
                        )
                )
            }
            BackgroundType.GRADIENT_EMERALD -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF064E3B),
                                    Color(0xFF047857),
                                    Color(0xFF065F46),
                                    Color(0xFF062820)
                                )
                            )
                        )
                )
            }
            BackgroundType.GRADIENT_NEON -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1F1135),
                                    Color(0xFF0B2545),
                                    Color(0xFF3B0764),
                                    Color(0xFF090D16)
                                )
                            )
                        )
                )
            }
            BackgroundType.CUSTOM_IMAGE -> {
                val imagePath = customizationState.customImagePath
                val bitmap = remember(imagePath) {
                    if (imagePath != null && File(imagePath).exists()) {
                        try {
                            BitmapFactory.decodeFile(imagePath)?.asImageBitmap()
                        } catch (e: Exception) {
                            null
                        }
                    } else {
                        null
                    }
                }

                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        // Apply dimming / scrim over gradient or image so text and controls remain readable
        if (customizationState.backgroundType != BackgroundType.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = customizationState.backgroundDim))
            )
        }

        content()
    }
}
