package fr.lunaison.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.EncodeHintType
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter
import fr.lunaison.core.model.PartnerSnapshot
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

actual fun encodeQr(content: String): QrMatrix? = runCatching {
    val matrix = QRCodeWriter().encode(
        content,
        BarcodeFormat.QR_CODE,
        0,
        0,
        mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8",
        ),
    )
    val modules = BooleanArray(matrix.width * matrix.height)
    for (y in 0 until matrix.height) {
        for (x in 0 until matrix.width) modules[y * matrix.width + x] = matrix.get(x, y)
    }
    QrMatrix(matrix.width, matrix.height, modules)
}.getOrNull()

@Composable
actual fun rememberScanner(onSnapshot: (PartnerSnapshot) -> Unit): ScannerState {
    val context = LocalContext.current
    val deliver by rememberUpdatedState(onSnapshot)
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED,
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launchBypassingPin(Manifest.permission.CAMERA)
        }
    }

    return ScannerState(
        hasCamera = hasCameraPermission,
        preview = { CameraQrPreview(onSnapshotDetected = { deliver(it) }) },
    )
}

@Composable
private fun CameraQrPreview(onSnapshotDetected: (PartnerSnapshot) -> Unit) {
    // La factory d'AndroidView n'est exécutée qu'une fois : elle doit lire la dernière lambda.
    val currentOnDetected by rememberUpdatedState(onSnapshotDetected)
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    val reader = remember { QRCodeReader() }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var disposed by remember { mutableStateOf(false) }
    val delivered = remember { AtomicBoolean(false) }

    DisposableEffect(Unit) {
        onDispose {
            disposed = true
            cameraProvider?.unbindAll()
            executor.shutdown()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener(
                    {
                        val provider = runCatching { cameraProviderFuture.get() }.getOrNull() ?: return@addListener
                        if (disposed) {
                            runCatching { provider.unbindAll() }
                            return@addListener
                        }
                        cameraProvider = provider
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        val analysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                        analysis.setAnalyzer(executor) { imageProxy ->
                            try {
                                val plane = imageProxy.planes.firstOrNull()
                                if (plane != null) {
                                    val width = imageProxy.width
                                    val height = imageProxy.height
                                    val rowStride = plane.rowStride
                                    val buffer = plane.buffer
                                    buffer.rewind()
                                    val bytes = ByteArray(width * height)
                                    if (rowStride == width) {
                                        buffer.get(bytes, 0, bytes.size.coerceAtMost(buffer.remaining()))
                                    } else {
                                        val rowBuffer = ByteArray(rowStride)
                                        for (row in 0 until height) {
                                            val toRead = if (row == height - 1) {
                                                width.coerceAtMost(buffer.remaining())
                                            } else {
                                                rowStride.coerceAtMost(buffer.remaining())
                                            }
                                            buffer.get(rowBuffer, 0, toRead)
                                            rowBuffer.copyInto(
                                                bytes,
                                                destinationOffset = row * width,
                                                startIndex = 0,
                                                endIndex = width.coerceAtMost(toRead),
                                            )
                                        }
                                    }
                                    val source = PlanarYUVLuminanceSource(
                                        bytes,
                                        width,
                                        height,
                                        0,
                                        0,
                                        width,
                                        height,
                                        false,
                                    )
                                    val bitmap = BinaryBitmap(HybridBinarizer(source))
                                    val result = runCatching { reader.decode(bitmap) }.getOrNull()
                                    // Verrouiller seulement après un décodage valide : un code tronqué ne doit pas figer le scan.
                                    val snapshot = result?.let { PartnerSnapshot.decode(it.text) }
                                    if (snapshot != null && !disposed && delivered.compareAndSet(false, true)) {
                                        previewView.post {
                                            if (!disposed) currentOnDetected(snapshot)
                                        }
                                    }
                                }
                            } finally {
                                reader.reset()
                                imageProxy.close()
                            }
                        }
                        runCatching {
                            provider.unbindAll()
                            provider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                analysis,
                            )
                        }
                    },
                    ContextCompat.getMainExecutor(ctx),
                )
                previewView
            },
        )
    }
}
