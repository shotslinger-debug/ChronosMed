package com.chronosmed.app.core.hardware.camera.presentation

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URI
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun CapturedPhotoPreview(
    photoUri: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    allowFullscreenOnClick: Boolean = false
) {
    val imageBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = photoUri) {
        value = withContext(Dispatchers.IO) {
            decodeScaledBitmap(photoUri)?.asImageBitmap()
        }
    }
    var showFullscreen by remember { mutableStateOf(false) }

    imageBitmap?.let { bitmap ->
        val clickableMod = if (allowFullscreenOnClick) {
            modifier.clickable { showFullscreen = true }
        } else {
            modifier
        }
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = clickableMod
                .fillMaxWidth()
                .height(180.dp)
                .clip(MaterialTheme.shapes.medium)
        )

        if (showFullscreen) {
            Dialog(onDismissRequest = { showFullscreen = false }) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = contentDescription,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Image(
                            bitmap = bitmap,
                            contentDescription = contentDescription,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 460.dp)
                                .clip(MaterialTheme.shapes.small)
                        )
                        TextButton(onClick = { showFullscreen = false }) {
                            Text("Cerrar")
                        }
                    }
                }
            }
        }
    }
}

fun encodePhotoUriToDataUrl(rawUri: String): String? = runCatching {
    if (rawUri.startsWith("data:image/")) return@runCatching rawUri
    val bitmap = decodeScaledBitmap(rawUri, sampleSize = 4) ?: return@runCatching null
    val output = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 70, output)
    val base64 = Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
    "data:image/jpeg;base64,$base64"
}.getOrNull()

private fun decodeScaledBitmap(rawUri: String, sampleSize: Int = 4): Bitmap? = runCatching {
    when {
        rawUri.startsWith("data:image/") -> {
            val base64Part = rawUri.substringAfter("base64,", "")
            if (base64Part.isBlank()) return null
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }

        rawUri.startsWith("http://") || rawUri.startsWith("https://") -> {
            URL(rawUri).openStream().use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }

        else -> {
            val file = if (rawUri.startsWith("file:")) {
                Uri.parse(rawUri).path?.let { File(it) } ?: File(URI(rawUri))
            } else {
                File(rawUri)
            }
            if (!file.exists()) return null

            val options = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
            val decoded = BitmapFactory.decodeFile(file.absolutePath, options) ?: return null
            val orientation = runCatching {
                ExifInterface(file.absolutePath).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

            val rotationDegrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (rotationDegrees == 0f) return decoded

            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        }
    }
}.getOrNull()
