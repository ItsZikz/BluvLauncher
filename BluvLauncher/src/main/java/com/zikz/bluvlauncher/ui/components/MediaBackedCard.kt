/*
 * Bluv Launcher (based on Zalith Launcher 2 Plus: https://github.com/Star1xr/ZalithLauncher2Plus)
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 * Copyright (C) 2026 Zikz
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.zikz.bluvlauncher.ui.components

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import com.zikz.bluvlauncher.R
import com.zikz.bluvlauncher.setting.unit.StringSettingUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private val VIDEO_EXTENSIONS = setOf("mp4", "webm", "mkv", "3gp", "mov", "m4v")

/** Copies the picked photo/video into app storage and returns the new absolute path (or null). */
private suspend fun importHomeMedia(context: Context, uri: Uri, name: String): String? = withContext(Dispatchers.IO) {
    try {
        val mime = context.contentResolver.getType(uri).orEmpty()
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)
            ?: if (mime.startsWith("video")) "mp4" else "jpg"
        val dir = File(context.filesDir, "home_media").also { it.mkdirs() }
        dir.listFiles { f -> f.name.startsWith("$name.") }?.forEach { it.delete() }
        val target = File(dir, "$name.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { input.copyTo(it) }
        } ?: return@withContext null
        target.absolutePath
    } catch (_: Exception) {
        null
    }
}

/**
 * A glass card whose background can be a user-picked photo or video (like the wallpaper, but per card).
 * With nothing picked it behaves like a normal glass card and shows [placeholder] if given.
 * [content] is drawn above the media with a soft scrim for legibility.
 */
@Composable
fun MediaBackedCard(
    setting: StringSettingUnit,
    mediaName: String,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    fillHeight: Boolean = false,
    placeholder: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val path = setting.state
    val file = remember(path) { path.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.isFile } }
    val isVideo = file != null && file.extension.lowercase() in VIDEO_EXTENSIONS
    var refresh by remember { mutableIntStateOf(0) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                importHomeMedia(context, uri, mediaName)?.let {
                    setting.save(it)
                    refresh++
                }
            }
        }
    }

    BackgroundCard(modifier = modifier, shape = shape) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier)
        ) {
            if (file != null) {
                if (isVideo) {
                    VideoPlayer(
                        videoUri = Uri.fromFile(file),
                        modifier = Modifier.matchParentSize(),
                        refreshTrigger = refresh to file.path,
                        muted = true
                    )
                } else {
                    AsyncImage(
                        modifier = Modifier.matchParentSize(),
                        model = remember(file.path, refresh) {
                            ImageRequest.Builder(context).data(file).allowHardware(false).build()
                        },
                        contentDescription = null,
                        contentScale = ContentScale.Crop
                    )
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.10f), Color.Black.copy(alpha = 0.45f))))
                )
            } else {
                placeholder?.let { Box(modifier = Modifier.matchParentSize().clickable { picker.launch(arrayOf("image/*", "video/*")) }) { it() } }
            }

            content()

            //Edit controls
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MediaControl(R.drawable.ic_image_outlined, stringResource(R.string.home_media_change)) {
                    picker.launch(arrayOf("image/*", "video/*"))
                }
                if (file != null) {
                    MediaControl(R.drawable.ic_close, stringResource(R.string.home_media_remove)) {
                        setting.save("")
                        file.delete()
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaControl(icon: Int, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.40f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.size(16.dp),
            painter = painterResource(icon),
            contentDescription = description,
            tint = Color.White
        )
    }
}

/** Centered "add photo or video" hint used by empty slots. */
@Composable
fun BoxScope.MediaPlaceholder() {
    Column(
        modifier = Modifier.align(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            modifier = Modifier.size(26.dp),
            painter = painterResource(R.drawable.ic_add),
            contentDescription = null
        )
        Text(
            text = stringResource(R.string.home_media_add),
            style = MaterialTheme.typography.labelMedium
        )
    }
}
