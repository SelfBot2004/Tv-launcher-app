package com.ollysharp.veylora.mobile

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class PhotoLook(val label: String) { Original("Original"), Mono("Monochrome"), Sepia("Sepia"), Warm("Warm"), Cool("Cool"), Invert("Invert") }

@Composable
fun EffectsStudioScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var original by remember { mutableStateOf<Bitmap?>(null) }
    var preview by remember { mutableStateOf<Bitmap?>(null) }
    var selected by remember { mutableStateOf(PhotoLook.Original) }
    var intensity by remember { mutableFloatStateOf(1f) }
    var message by remember { mutableStateOf("Choose a photo to begin. Your original stays unchanged.") }
    var busy by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val decoded = BitmapFactory.decodeStream(stream)
                if (decoded == null) message = "That image couldn't be opened."
                else {
                    val scale = minOf(1f, 2048f / maxOf(decoded.width, decoded.height))
                    val safe = if (scale < 1f) Bitmap.createScaledBitmap(decoded, (decoded.width * scale).toInt().coerceAtLeast(1), (decoded.height * scale).toInt().coerceAtLeast(1), true) else decoded
                    original = safe
                    selected = PhotoLook.Original
                    intensity = 1f
                    preview = safe
                    message = "Photo loaded. Select a look and adjust its strength."
                }
            } ?: run { message = "Couldn't access the selected photo." }
        } catch (_: Exception) { message = "Couldn't load that photo." }
    }

    fun render(source: Bitmap, look: PhotoLook, amount: Float): Bitmap {
        val pixels = IntArray(source.width * source.height)
        source.getPixels(pixels, 0, source.width, 0, 0, source.width, source.height)
        for (i in pixels.indices) {
            val c = pixels[i]
            val a = AndroidColor.alpha(c)
            val r = AndroidColor.red(c).toFloat()
            val g = AndroidColor.green(c).toFloat()
            val b = AndroidColor.blue(c).toFloat()
            val grey = .299f * r + .587f * g + .114f * b
            val target = when (look) {
                PhotoLook.Original -> floatArrayOf(r, g, b)
                PhotoLook.Mono -> floatArrayOf(grey, grey, grey)
                PhotoLook.Sepia -> floatArrayOf((.393f*r+.769f*g+.189f*b).coerceAtMost(255f), (.349f*r+.686f*g+.168f*b).coerceAtMost(255f), (.272f*r+.534f*g+.131f*b).coerceAtMost(255f))
                PhotoLook.Warm -> floatArrayOf((r+24).coerceAtMost(255f), (g+8).coerceAtMost(255f), (b-18).coerceAtLeast(0f))
                PhotoLook.Cool -> floatArrayOf((r-15).coerceAtLeast(0f), (g+5).coerceAtMost(255f), (b+24).coerceAtMost(255f))
                PhotoLook.Invert -> floatArrayOf(255f-r, 255f-g, 255f-b)
            }
            pixels[i] = AndroidColor.argb(a,
                (r+(target[0]-r)*amount).toInt().coerceIn(0,255),
                (g+(target[1]-g)*amount).toInt().coerceIn(0,255),
                (b+(target[2]-b)*amount).toInt().coerceIn(0,255))
        }
        return Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888).apply { setPixels(pixels,0,source.width,0,0,source.width,source.height) }
    }

    LaunchedEffect(original, selected, intensity) {
        val source = original
        val look = selected
        val amount = intensity
        if (source != null) preview = withContext(Dispatchers.Default) { render(source, look, amount) }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Effects Studio", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Non-destructive photo looks", color = Color(0xFF91A5B3), fontSize = 13.sp)
            }
            TextButton(onClick = onBack) { Text("BACK") }
        }
        Button(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) { Text("Choose photo") }
        preview?.let { bitmap ->
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF121E2B)), shape = RoundedCornerShape(18.dp)) {
                Image(bitmap.asImageBitmap(), contentDescription = "Photo effects preview", modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp).padding(10.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
            }
        } ?: Box(Modifier.fillMaxWidth().height(190.dp).background(Color(0xFF121E2B), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
            Text("Your photo preview appears here", color = Color(0xFF91A5B3))
        }
        Text("LOOK", color = Color(0xFF5EF6FF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PhotoLook.entries.chunked(3).forEach { group ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    group.forEach { look -> FilterChip(selected == look, { selected = look }, label = { Text(look.label) }, modifier = Modifier.weight(1f)) }
                    repeat(3-group.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        Text("STRENGTH · " + (intensity*100).toInt().toString() + "%", color = Color(0xFF91A5B3), fontSize = 11.sp)
        Slider(value = intensity, onValueChange = { intensity = it }, valueRange = 0f..1f, enabled = original != null)
        OutlinedButton(onClick = { original?.let { preview = it; selected = PhotoLook.Original; intensity = 1f } }, enabled = original != null, modifier = Modifier.fillMaxWidth()) { Text("Reset preview") }
        Button(onClick = {
            val bitmap = preview
            if (bitmap == null) message = "Choose a photo first."
            else if (Build.VERSION.SDK_INT < 29) message = "Gallery export requires Android 10 or later on this build."
            else {
                busy = true
                try {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, "Veylora-" + System.currentTimeMillis() + ".jpg")
                        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Veylora")
                    }
                    val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    if (uri == null) message = "Couldn't create an image in the gallery."
                    else {
                        val written = context.contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.JPEG, 94, it) } ?: false
                        if (written) message = "Edited copy saved to Pictures/Veylora."
                        else { context.contentResolver.delete(uri, null, null); message = "Couldn't save the edited copy." }
                    }
                } catch (_: IOException) { message = "Gallery export failed. Check available storage." }
                catch (_: Exception) { message = "Gallery export failed." }
                busy = false
            }
        }, enabled = preview != null && !busy, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Saving…" else "Save edited copy") }
        Text(message, color = Color(0xFF91A5B3), fontSize = 12.sp)
        Text("The original image is never overwritten. Photos are processed on-device. Current version supports still images and basic colour looks; video effects and layered stacks are not implemented yet.", color = Color(0xFF91A5B3), fontSize = 11.sp, lineHeight = 16.sp)
    }
}
