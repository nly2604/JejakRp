package com.jejakrp.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.jejakrp.app.data.model.ReceiptScanResult
import com.jejakrp.app.data.ocr.OfflineReceiptScanner
import com.jejakrp.app.ui.components.JejakRpButton
import com.jejakrp.app.ui.components.JejakRpCard
import com.jejakrp.app.ui.components.JejakRpOutlinedButton
import com.jejakrp.app.ui.theme.InkBlack
import com.jejakrp.app.ui.theme.InkVariant
import com.jejakrp.app.ui.theme.PrimaryPink
import com.jejakrp.app.ui.theme.PrimaryPinkLight
import com.jejakrp.app.ui.theme.PrimaryPlum
import com.jejakrp.app.ui.theme.SecondarySkyLight
import com.jejakrp.app.ui.theme.SurfaceCream
import com.jejakrp.app.ui.theme.SurfaceWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
fun CameraCaptureScreen(
    onBackClick: () -> Unit,
    onScanCompleted: (ReceiptScanResult) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var isProcessing by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var cameraInstance by remember { mutableStateOf<Camera?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            onShowMessage("Izin kamera ditolak. Anda masih bisa memilih foto dari galeri.")
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            isProcessing = true
            coroutineScope.launch {
                try {
                    val result = withContext(Dispatchers.IO) {
                        OfflineReceiptScanner.scanFromUri(context, uri)
                    }
                    isProcessing = false
                    if (result.rawText.isBlank()) {
                        onShowMessage("Teks tidak terbaca. Coba foto yang lebih terang & jelas.")
                    } else {
                        onScanCompleted(result)
                    }
                } catch (e: Exception) {
                    isProcessing = false
                    onShowMessage("Gagal membaca foto struk: ${e.localizedMessage ?: "Error"}")
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkBlack)
    ) {
        if (hasCameraPermission && cameraError == null) {
            val previewView = remember {
                PreviewView(context).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
            }

            DisposableEffect(lifecycleOwner) {
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                val executor = ContextCompat.getMainExecutor(context)

                cameraProviderFuture.addListener({
                    try {
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        cameraProvider.unbindAll()
                        cameraInstance = cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            imageCapture
                        )
                    } catch (e: Exception) {
                        Log.e("CameraCapture", "Bind camera failed", e)
                        cameraError = "Kamera tidak tersedia di perangkat ini."
                    }
                }, executor)

                onDispose {
                    try {
                        ProcessCameraProvider.getInstance(context).get().unbindAll()
                    } catch (_: Exception) {
                    }
                }
            }

            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )

            // Panduan bingkai struk di tengah
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp)
                    .fillMaxWidth()
                    .height(380.dp)
                    .border(2.dp, PrimaryPink, RoundedCornerShape(20.dp))
            ) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-14).dp),
                    shape = RoundedCornerShape(50),
                    color = PrimaryPinkLight,
                    border = BorderStroke(1.5.dp, InkBlack)
                ) {
                    Text(
                        text = "Arahkan ke struk belanja",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkBlack,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        } else {
            // Fallback rapi saat izin kamera belum diberikan atau tidak ada kamera (mis. emulator)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SurfaceCream)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                JejakRpCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SurfaceWhite,
                    shadowOffset = 4.dp,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = CircleShape,
                            color = PrimaryPinkLight,
                            border = BorderStroke(2.dp, InkBlack)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.CameraAlt,
                                    contentDescription = null,
                                    tint = InkBlack,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Text(
                            text = cameraError ?: "Izin Kamera Diperlukan",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkBlack
                        )
                        Text(
                            text = "Pemindaian berjalan 100% offline di perangkat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkVariant
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        if (cameraError == null) {
                            JejakRpButton(
                                text = "Izinkan Kamera",
                                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = PrimaryPlum,
                                contentColor = SurfaceWhite
                            )
                        }
                        JejakRpOutlinedButton(
                            text = "Pilih Foto dari Galeri",
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = SecondarySkyLight
                        )
                    }
                }
            }
        }

        // Top Overlay Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleOverlayButton(
                onClick = onBackClick,
                bgColor = SurfaceWhite
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Kembali",
                    tint = InkBlack,
                    modifier = Modifier.size(20.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = SurfaceWhite,
                border = BorderStroke(1.5.dp, InkBlack)
            ) {
                Text(
                    text = "Scan Offline",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkBlack,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            CircleOverlayButton(
                onClick = {
                    val cam = cameraInstance
                    if (cam != null && cam.cameraInfo.hasFlashUnit()) {
                        torchEnabled = !torchEnabled
                        cam.cameraControl.enableTorch(torchEnabled)
                    } else {
                        onShowMessage("Flash tidak tersedia.")
                    }
                },
                bgColor = if (torchEnabled) PrimaryPink else SurfaceWhite
            ) {
                Icon(
                    imageVector = if (torchEnabled) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff,
                    contentDescription = "Flash",
                    tint = InkBlack,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Bottom Controls Bar (Galeri + Shutter)
        if (hasCameraPermission && cameraError == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tombol Galeri
                CircleOverlayButton(
                    size = 50.dp,
                    bgColor = SurfaceWhite,
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoLibrary,
                        contentDescription = "Pilih Galeri",
                        tint = InkBlack,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Tombol Shutter Kamera Utama
                Box(modifier = Modifier.padding(end = 3.dp, bottom = 3.dp)) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .offset(x = 3.dp, y = 3.dp)
                            .background(InkBlack, CircleShape)
                    )
                    Surface(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !isProcessing) {
                                isProcessing = true
                                imageCapture.takePicture(
                                    ContextCompat.getMainExecutor(context),
                                    object : ImageCapture.OnImageCapturedCallback() {
                                        override fun onCaptureSuccess(image: ImageProxy) {
                                            val rotation = image.imageInfo.rotationDegrees
                                            val rawBitmap = image.toBitmap()
                                            image.close()

                                            coroutineScope.launch {
                                                try {
                                                    val result = withContext(Dispatchers.IO) {
                                                        val upright = rotateBitmapIfNeeded(rawBitmap, rotation)
                                                        val thumbUri = saveTempReceiptFile(context, upright)
                                                        OfflineReceiptScanner.scanFromBitmap(
                                                            bitmap = upright,
                                                            rotationDegrees = 0,
                                                            imageUriString = thumbUri.toString()
                                                        )
                                                    }
                                                    isProcessing = false
                                                    if (result.rawText.isBlank()) {
                                                        onShowMessage("Teks struk tidak terbaca. Coba dekatkan kamera.")
                                                    } else {
                                                        onScanCompleted(result)
                                                    }
                                                } catch (e: Exception) {
                                                    isProcessing = false
                                                    onShowMessage("Gagal membaca struk: ${e.localizedMessage ?: "Error"}")
                                                }
                                            }
                                        }

                                        override fun onError(exception: ImageCaptureException) {
                                            isProcessing = false
                                            onShowMessage("Gagal mengambil foto: ${exception.message}")
                                        }
                                    }
                                )
                            },
                        shape = CircleShape,
                        color = PrimaryPink,
                        border = BorderStroke(2.5.dp, InkBlack)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.CameraAlt,
                                contentDescription = "Ambil Foto",
                                tint = InkBlack,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.size(50.dp))
            }
        }

        // Loading Overlay saat ML Kit memproses gambar
        if (isProcessing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(InkBlack.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                JejakRpCard(
                    containerColor = SurfaceWhite,
                    shadowOffset = 4.dp,
                    contentPadding = PaddingValues(22.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = PrimaryPlum)
                        Text(
                            text = "Membaca struk offline...",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkBlack
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CircleOverlayButton(
    size: androidx.compose.ui.unit.Dp = 40.dp,
    bgColor: Color = SurfaceWhite,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.padding(end = 2.dp, bottom = 2.dp)) {
        Box(
            modifier = Modifier
                .size(size)
                .offset(x = 2.dp, y = 2.dp)
                .background(InkBlack, CircleShape)
        )
        Surface(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .clickable(onClick = onClick),
            shape = CircleShape,
            color = bgColor,
            border = BorderStroke(1.5.dp, InkBlack)
        ) {
            Box(contentAlignment = Alignment.Center) {
                content()
            }
        }
    }
}

private fun rotateBitmapIfNeeded(bitmap: Bitmap, rotationDegrees: Int): Bitmap {
    if (rotationDegrees == 0) return bitmap
    val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}

private fun saveTempReceiptFile(context: Context, bitmap: Bitmap): Uri {
    val file = File(context.cacheDir, "receipt_${System.currentTimeMillis()}.jpg")
    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
    }
    return Uri.fromFile(file)
}
