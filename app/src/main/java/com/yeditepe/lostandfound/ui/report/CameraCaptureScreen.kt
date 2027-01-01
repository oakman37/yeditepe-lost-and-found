package com.yeditepe.lostandfound.ui.report

import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import coil.compose.AsyncImage
import java.io.File

// Camera colours from the design (08.9 / 08.10): black background, dark grey round buttons
private val CameraButtonBg = Color(0xFF1C1C1E)

/**
 * Photo capture screen built on CameraX (design: 08.9 Camera, 08.10 Photo Preview).
 *
 * 1) Camera: live preview, flash at the top left, "Cancel" / shutter / switch camera at the bottom.
 * 2) After capture, a preview: "Retake" or "Use photo".
 *    Only "Use photo" calls [onPhotoTaken] with the photo's URI (file://...).
 *
 * Photos are saved in the app's own folder (not the gallery, so no permission is needed).
 * Camera permission must be granted BEFORE this screen opens (the form checks it).
 */
@Composable
fun CameraCaptureScreen(
    onPhotoTaken: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = remember(context) { context.findLifecycleOwner() }

    // CameraX's ready-made controller: preview + capture
    val controller = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            imageCaptureFlashMode = ImageCapture.FLASH_MODE_OFF
        }
    }

    // Bind the camera to the lifecycle; release it when the screen closes
    DisposableEffect(lifecycleOwner) {
        if (lifecycleOwner != null) controller.bindToLifecycle(lifecycleOwner)
        onDispose { controller.unbind() }
    }

    var isCapturing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var flashOn by rememberSaveable { mutableStateOf(false) }
    // Path of a captured photo not yet confirmed (null = camera mode)
    var capturedPath by rememberSaveable { mutableStateOf<String?>(null) }

    fun retake() {
        capturedPath?.let { File(it).delete() }   // delete the rejected photo
        capturedPath = null
    }

    // Back button: from the preview go back to the camera, from the camera close
    BackHandler {
        if (capturedPath != null) retake() else onClose()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // ---------- Viewfinder (3:4, slightly below the top as in the design) ----------
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 72.dp)
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
        ) {
            // Live camera preview
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        this.controller = controller
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            // Preview of the captured photo (covers the camera)
            capturedPath?.let { path ->
                AsyncImage(
                    model = Uri.fromFile(File(path)),
                    contentDescription = "Captured photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                )
            }
        }

        // ---------- Error message ----------
        errorMessage?.let { message ->
            Text(
                text = message,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(Color(0x99000000))
                    .padding(12.dp)
            )
        }

        if (capturedPath == null) {
            // ================= CAMERA MODE (08.9) =================

            // Top left: flash on/off
            RoundCameraButton(
                size = 36.dp,
                onClick = {
                    flashOn = !flashOn
                    controller.imageCaptureFlashMode =
                        if (flashOn) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
                },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 18.dp, top = 16.dp)
            ) {
                LucideIcon(if (flashOn) ICON_ZAP else ICON_ZAP_OFF, size = 18.dp)
            }

            // Bottom: Cancel | shutter | switch camera
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 24.dp, end = 24.dp, bottom = 56.dp)
                    .fillMaxWidth()
            ) {
                CameraTextButton(
                    text = "Cancel",
                    onClick = onClose,
                    modifier = Modifier.align(Alignment.CenterStart)
                )

                ShutterButton(
                    isCapturing = isCapturing,
                    onClick = {
                        val photoDir = File(context.filesDir, "photos").apply { mkdirs() }
                        val photoFile = File(photoDir, "IMG_${System.currentTimeMillis()}.jpg")
                        val output = ImageCapture.OutputFileOptions.Builder(photoFile).build()

                        isCapturing = true
                        errorMessage = null
                        controller.takePicture(
                            output,
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(results: ImageCapture.OutputFileResults) {
                                    isCapturing = false
                                    capturedPath = photoFile.absolutePath  // switch to the preview
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    isCapturing = false
                                    errorMessage = "Could not take the photo. Please try again."
                                }
                            }
                        )
                    },
                    modifier = Modifier.align(Alignment.Center)
                )

                RoundCameraButton(
                    size = 44.dp,
                    onClick = {
                        val next = if (controller.cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA)
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        else CameraSelector.DEFAULT_BACK_CAMERA
                        // Do nothing if the device lacks that camera (some emulators)
                        val available = runCatching { controller.hasCamera(next) }.getOrDefault(false)
                        if (available) controller.cameraSelector = next
                    },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    LucideIcon(ICON_SWITCH_CAMERA, size = 18.dp)
                }
            }
        } else {
            // ================= PREVIEW MODE (08.10) =================
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 24.dp, end = 24.dp, bottom = 80.dp)
                    .fillMaxWidth()
            ) {
                CameraTextButton(text = "Retake", onClick = ::retake)
                Box(Modifier.weight(1f))
                CameraTextButton(
                    text = "Use photo",
                    bold = true,
                    onClick = {
                        val path = capturedPath ?: return@CameraTextButton
                        onPhotoTaken(Uri.fromFile(File(path)).toString())
                    }
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// HELPER COMPOSABLES
// ---------------------------------------------------------------------------

/** White ring + white inner circle (70dp). Shows a spinner while capturing. */
@Composable
private fun ShutterButton(isCapturing: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(70.dp)
            .clip(CircleShape)
            .border(4.dp, Color.White, CircleShape)
            .clickable(enabled = !isCapturing, onClick = onClick)
    ) {
        Box(
            Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(if (isCapturing) Color.White.copy(alpha = 0.5f) else Color.White)
        )
        if (isCapturing) {
            CircularProgressIndicator(
                color = Color.Black,
                strokeWidth = 2.dp,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/** Dark grey round button (flash, switch camera). */
@Composable
private fun RoundCameraButton(
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(CameraButtonBg)
            .clickable(onClick = onClick)
    ) { content() }
}

/** White text buttons on the camera screen: "Cancel", "Retake", "Use photo" (17sp). */
@Composable
private fun CameraTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bold: Boolean = false
) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 17.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp)
    )
}

// ---------------------------------------------------------------------------
// ICONS — Lucide icon set (the set the designer used, ISC licence)
// Each icon is a list of SVG paths drawn on a 24x24 grid.
// ---------------------------------------------------------------------------

private val ICON_ZAP = listOf(
    "M15.914 4a1.5 1.5 0 0 0-2.474-1.561l-9 9A1.5 1.5 0 0 0 5.5 14h4.002a.5.5 0 0 1 .471.666L8.086 20a1.5 1.5 0 0 0 2.475 1.56l9-9A1.5 1.5 0 0 0 18.5 10h-3.997a.5.5 0 0 1-.472-.667z"
)

private val ICON_ZAP_OFF = listOf(
    "M10.768 5.111 13.44 2.44a1.5 1.5 0 0 1 2.474 1.561l-1.633 4.625",
    "m18.889 13.232.672-.672A1.5 1.5 0 0 0 18.5 10h-2.844",
    "m2 2 20 20",
    "m7.94 7.94-3.5 3.499A1.5 1.5 0 0 0 5.5 14h4.002a.5.5 0 0 1 .471.666L8.086 20a1.5 1.5 0 0 0 2.475 1.56l5.5-5.5"
)

private val ICON_SWITCH_CAMERA = listOf(
    "M11 19H4a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2h5",
    "M13 5h7a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2h-5",
    "M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0",   // circle (cx=12 cy=12 r=3)
    "m18 22-3-3 3-3",
    "m6 2 3 3-3 3"
)

/**
 * Draws SVG paths as strokes (scales the 24x24 grid to the requested size).
 * "internal": the form screen uses it too (building and info icons).
 */
@Composable
internal fun LucideIcon(paths: List<String>, size: Dp, color: Color = Color.White) {
    val parsed = remember(paths) { paths.map { PathParser().parsePathString(it).toPath() } }
    Canvas(Modifier.size(size)) {
        scale(this.size.width / 24f, pivot = Offset.Zero) {
            parsed.forEach { path ->
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

/** Finds the Activity (LifecycleOwner) this screen belongs to. */
private tailrec fun Context.findLifecycleOwner(): LifecycleOwner? = when (this) {
    is LifecycleOwner -> this
    is ContextWrapper -> baseContext.findLifecycleOwner()
    else -> null
}
