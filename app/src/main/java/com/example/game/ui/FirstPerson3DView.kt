package com.example.game.ui

import android.opengl.GLSurfaceView
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.game.engine.ParticlePool
import com.example.game.engine.WorldUiState
import com.example.game.render3d.World3DRenderer

import kotlin.math.roundToInt

@Composable
fun FirstPerson3DView(
    stateProvider: () -> WorldUiState,
    particlePool: ParticlePool,
    onLookDelta: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnLookDelta by rememberUpdatedState(onLookDelta)
    val renderer = remember {
        World3DRenderer(context.applicationContext).apply {
            this.stateProvider = stateProvider
            this.particlePool = particlePool
        }
    }

    var glViewRef by remember { mutableStateOf<GLSurfaceView?>(null) }

    DisposableEffect(lifecycleOwner, glViewRef) {
        val view = glViewRef
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> view?.onResume()
                Lifecycle.Event.ON_PAUSE -> view?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AndroidView(
        factory = { ctx ->
            GLSurfaceView(ctx).apply {
                setEGLContextClientVersion(2)
                setEGLConfigChooser(8, 8, 8, 8, 16, 0)
                preserveEGLContextOnPause = true
                setRenderer(renderer)
                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                addOnLayoutChangeListener { v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
                    val w = right - left
                    val h = bottom - top
                    val oldW = oldRight - oldLeft
                    val oldH = oldBottom - oldTop
                    if (w > 0 && h > 0 && (w != oldW || h != oldH)) {
                        val maxLong = 960
                        val longSide = maxOf(w, h)
                        if (longSide > maxLong) {
                            val scale = maxLong.toFloat() / longSide.toFloat()
                            val rw = (w * scale).roundToInt().coerceAtLeast(320)
                            val rh = (h * scale).roundToInt().coerceAtLeast(240)
                            (v as GLSurfaceView).holder.setFixedSize(rw, rh)
                        }
                    }
                }
                glViewRef = this
            }
        },
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = true)
                    val pointerId = down.id
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) break
                        if (change.isConsumed) continue
                        val delta = change.positionChange()
                        if (delta.x != 0f || delta.y != 0f) {
                            change.consume()
                            val dx = delta.x.coerceIn(-96f, 96f)
                            val dy = delta.y.coerceIn(-96f, 96f)
                            currentOnLookDelta(dx * 0.17f, -dy * 0.13f)
                        }
                    }
                }
            }
    )
}
