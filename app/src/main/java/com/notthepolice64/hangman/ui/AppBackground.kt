package com.notthepolice64.hangman.ui

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.notthepolice64.hangman.settings.Wallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Full-screen wallpaper, dimmed, with a darker gradient at the bottom where the keyboard sits. */
@Composable
fun AppBackground(wallpaper: Wallpaper, content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Pal.Ink)) {
        Crossfade(targetState = wallpaper, animationSpec = tween(500), label = "wallpaper") { wp ->
            Image(
                painter = painterResource(wp.resId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = wp.focus,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(Pal.ScreenScrim)
                .background(
                    Brush.verticalGradient(
                        0f to Pal.Ink.copy(alpha = 0.25f),
                        0.35f to Pal.Ink.copy(alpha = 0f),
                        1f to Pal.Ink.copy(alpha = 0.45f),
                    )
                )
        )
        content()
    }
}

/** Decodes a down-sampled copy of a drawable off the main thread (for thumbnails). */
@Composable
fun rememberSampledImage(@DrawableRes resId: Int, sampleSize: Int = 4): State<ImageBitmap?> {
    val res = LocalContext.current.resources
    return produceState<ImageBitmap?>(initialValue = null, resId, sampleSize) {
        value = withContext(Dispatchers.Default) {
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeResource(res, resId, opts)?.asImageBitmap()
        }
    }
}
