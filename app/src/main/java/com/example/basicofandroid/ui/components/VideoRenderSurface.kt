package com.example.basicofandroid.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.webrtc.SurfaceViewRenderer

@Composable
fun VideoRenderSurface(
    onSurfaceReady: (SurfaceViewRenderer) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { context ->
            SurfaceViewRenderer(context).apply {
                onSurfaceReady(this)
            }
        },
        modifier = modifier
    )
}
