package com.notthepolice64.hangman.ui

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notthepolice64.hangman.settings.Wallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Full-screen wallpaper, dimmed, with a darker gradient at the bottom where the keyboard sits.
 * Every screen is drawn inside this, so the Alan Consulting LLC watermark appears on all pages.
 * The watermark gets its own strip below the content, so it never covers buttons or keys.
 */
@OptIn(ExperimentalLayoutApi::class)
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
        Column(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    // The watermark strip below handles the navigation-bar inset.
                    .consumeWindowInsets(WindowInsets.navigationBars),
                content = content,
            )
            Watermark()
        }
    }
}

/** Small company mark at the bottom of every page, on a panel pill for contrast. */
@Composable
private fun Watermark() {
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(top = 2.dp, bottom = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "Alan Consulting LLC",
            color = Pal.Muted,
            fontSize = 11.sp,
            letterSpacing = 0.8.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .background(Pal.Panel, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 2.dp),
        )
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
