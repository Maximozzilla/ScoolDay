package com.example.scoolday.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.Session
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Persistent header shown across every screen (wired in via a single Scaffold in
 * MainActivity): just the current grade on the left, as a rounded pill/bubble button so it
 * visibly reads as tappable at a glance -- tapping it jumps to the grade picker -- and the
 * student's round profile picture on the right (tap to open the device's photo picker and
 * set/replace it). Everything else -- points/XP, the app icon, navigation -- lives
 * elsewhere (dashboard, bottom bar) so this stays a minimal status strip.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun sCoolDayTopBar(navController: NavController, session: Session) {
    val context = LocalContext.current
    val app = remember { context.applicationContext as sCoolDayApplication }
    val scope = rememberCoroutineScope()

    // GetContent (rather than the newer PickVisualMedia photo-picker contract) is used
    // here because PickVisualMedia depends on a system Photo Picker module that isn't
    // guaranteed to be present/up to date on every device or emulator image -- when it's
    // missing the launcher silently does nothing, which is exactly the "I can't change my
    // photo" symptom this was replaced to fix. GetContent works via any installed gallery/
    // file app and has been supported since much older Android versions.
    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val savedPath = copyImageToInternalStorage(context, uri)
                if (savedPath != null) {
                    app.sessionManager.setProfilePhotoPath(savedPath)
                }
            }
        }
    }

    TopAppBar(
        title = {
            val grade = session.grade
            if (grade != null) {
                // A pill/bubble button rather than plain underlined text -- reads more
                // clearly as a tappable control at a glance, especially for younger kids.
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.clickable { navController.navigate("grade_select") }
                ) {
                    Text(
                        text = grade.label,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onTertiary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }
            } else {
                Text(
                    text = "sCoolDay",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        },
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 16.dp)
            ) {
                ProfileAvatar(
                    photoPath = session.profilePhotoPath,
                    onClick = { pickImageLauncher.launch("image/*") }
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}

@Composable
private fun ProfileAvatar(photoPath: String?, onClick: () -> Unit) {
    if (photoPath != null && File(photoPath).exists()) {
        AsyncImage(
            model = File(photoPath),
            contentDescription = "Profile picture",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick)
        )
    } else {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = "Set profile picture",
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f))
                .clickable(onClick = onClick)
        )
    }
}

/**
 * Copies the picked gallery image into the app's own internal files dir so it keeps
 * working even if the original is later deleted from the gallery or the picker only
 * granted temporary read access to the original Uri. Returns the new file's absolute
 * path, or null if the copy failed.
 *
 * Two things made picking a photo feel slow before: this whole operation used to run on
 * whatever dispatcher rememberCoroutineScope() defaults to (the main/UI thread), so a
 * multi-megabyte camera photo blocked the UI while it copied byte-for-byte; and the raw,
 * full-resolution original was saved as-is, meaning every later screen (this top bar
 * included, since it's shown everywhere) had to decode that same huge image just to draw
 * a 32dp circle. Fixing both: the work now runs on Dispatchers.IO, and the image is
 * downsampled to a small square before it's ever written to disk.
 */
private const val PROFILE_PHOTO_MAX_DIMENSION = 512

private suspend fun copyImageToInternalStorage(context: android.content.Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
        try {
            // First pass: read only the image's dimensions (inJustDecodeBounds), so we can
            // pick a downsampling factor without loading the full-size bitmap into memory.
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, boundsOptions)
            }

            var sampleSize = 1
            val (width, height) = boundsOptions.outWidth to boundsOptions.outHeight
            if (width > 0 && height > 0) {
                while ((width / sampleSize) > PROFILE_PHOTO_MAX_DIMENSION * 2 ||
                    (height / sampleSize) > PROFILE_PHOTO_MAX_DIMENSION * 2
                ) {
                    sampleSize *= 2
                }
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, decodeOptions)
            } ?: return@withContext null

            val scaled = if (bitmap.width > PROFILE_PHOTO_MAX_DIMENSION || bitmap.height > PROFILE_PHOTO_MAX_DIMENSION) {
                val scale = PROFILE_PHOTO_MAX_DIMENSION.toFloat() / maxOf(bitmap.width, bitmap.height)
                val newWidth = (bitmap.width * scale).toInt().coerceAtLeast(1)
                val newHeight = (bitmap.height * scale).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
            } else {
                bitmap
            }

            // Remove any previously saved profile photo(s) first -- both to avoid piling up
            // orphaned files on internal storage, and because reusing the same filename for a
            // new photo is exactly what caused the old "have to restart the app to see it"
            // bug: AsyncImage/Coil caches by the model (the file path), so an unchanged path
            // kept showing the old cached bitmap even after the file's contents changed.
            context.filesDir.listFiles { f -> f.name.startsWith("profile_photo") }?.forEach { it.delete() }
            val destFile = File(context.filesDir, "profile_photo_${System.currentTimeMillis()}.jpg")
            destFile.outputStream().use { output ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 85, output)
            }
            if (scaled !== bitmap) bitmap.recycle()
            scaled.recycle()

            destFile.absolutePath
        } catch (e: Exception) {
            null
        }
    }
