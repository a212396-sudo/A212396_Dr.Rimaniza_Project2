package com.example.a212396_drrimaniza_project2.pages

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.example.a212396_drrimaniza_project2.data.RetrofitClient
import kotlinx.coroutines.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerPage(navController: NavHostController) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    var imageCapture: ImageCapture? by remember { mutableStateOf<ImageCapture?>(null) }

    var resultText by remember { mutableStateOf("Scan a plant") }
    var loading by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) resultText = "Camera permission denied"
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Plant Scanner") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                    cameraProviderFuture.addListener({
                        try {
                            val cameraProvider = cameraProviderFuture.get()

                            val preview = Preview.Builder().build()
                            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                            val capture = ImageCapture.Builder()
                                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                .build()

                            imageCapture = capture

                            preview.setSurfaceProvider(previewView.surfaceProvider)

                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                capture
                            )
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }, ContextCompat.getMainExecutor(ctx))

                    previewView
                }
            )

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                onClick = {

                    val capture = imageCapture
                    if (capture == null) {
                        resultText = "Camera not ready"
                        return@Button
                    }

                    val file = File(context.cacheDir, "plant.jpg")

                    val outputOptions =
                        ImageCapture.OutputFileOptions.Builder(file).build()

                    loading = true

                    capture.takePicture(
                        outputOptions,
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageSavedCallback {

                            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {

                                coroutineScope.launch {
                                    val result = sendToApi(file)
                                    resultText = result
                                    loading = false
                                }
                            }

                            override fun onError(exception: ImageCaptureException) {
                                resultText = "Capture failed: ${exception.message}"
                                loading = false
                            }
                        }
                    )
                }
            ) {
                Text(if (loading) "Scanning..." else "Scan Plant")
            }

            Text(
                text = resultText,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

suspend fun sendToApi(file: File): String {
    return try {

        val requestFile = file.asRequestBody("image/jpeg".toMediaType())

        val imagePart = MultipartBody.Part.createFormData(
            "images",
            file.name,
            requestFile
        )

        val response = RetrofitClient.api.identifyPlant(
            apiKey = "YOUR_API_KEY",
            images = imagePart
        )

        response.result
            ?.classification
            ?.suggestions
            ?.firstOrNull()
            ?.name ?: "No result"

    } catch (e: Exception) {
        "Error: ${e.message}"
    }
}
