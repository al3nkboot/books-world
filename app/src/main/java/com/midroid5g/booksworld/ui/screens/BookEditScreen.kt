package com.midroid5g.booksworld.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.midroid5g.booksworld.BuildConfig
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.ui.components.localizeDigits
import com.midroid5g.booksworld.ui.components.normalizeDigits
import com.midroid5g.booksworld.ui.AppViewModel
import com.midroid5g.booksworld.ui.components.CoverImage
import java.io.File

@Composable
fun BookEditScreen(
    viewModel: AppViewModel,
    bookId: Long?,
    onDone: () -> Unit,
) {
    val context = LocalContext.current
    val books by viewModel.books.collectAsState()
    val existing = remember(bookId, books) { books.firstOrNull { it.id == bookId } }

    var title by remember(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }
    var author by remember(existing?.id) { mutableStateOf(existing?.author.orEmpty()) }
    var pages by remember(existing?.id) { mutableStateOf(existing?.pageCount?.toString().orEmpty()) }
    var coverUri by remember { mutableStateOf<Uri?>(null) }
    var removeCover by remember { mutableStateOf(false) }
    var errorRes by remember { mutableStateOf<Int?>(null) }
    var showCameraDialog by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved) coverUri = pendingCameraUri
        removeCover = false
    }

    fun capture() {
        val file = File(context.cacheDir, "camera").apply { mkdirs() }
            .resolve("cover_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.fileprovider", file)
        pendingCameraUri = uri
        takePicture.launch(uri)
    }

    val cameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) capture() else errorRes = R.string.permission_denied
    }

    val pickImage = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            coverUri = uri
            removeCover = false
        }
    }

    fun startCamera() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) capture() else showCameraDialog = true
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CoverImage(
                path = if (removeCover) null else existing?.coverInternalPath,
                uri = coverUri,
                contentDescription = stringResource(R.string.field_cover),
                modifier = Modifier
                    .width(140.dp)
                    .height(196.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = { startCamera() }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.cover_pick_camera))
            }
            OutlinedButton(
                onClick = {
                    pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.cover_pick_gallery))
            }
        }
        if (existing?.coverInternalPath != null && !removeCover) {
            TextButton(onClick = { removeCover = true; coverUri = null }) {
                Text(stringResource(R.string.cover_remove))
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text(stringResource(R.string.field_title)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = author,
            onValueChange = { author = it },
            label = { Text(stringResource(R.string.field_author)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = localizeDigits(pages),
            onValueChange = { text -> pages = normalizeDigits(text).filter { it.isDigit() }.take(5) },
            label = { Text(stringResource(R.string.field_page_count)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )

        errorRes?.let {
            Text(
                text = stringResource(it),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Button(
            onClick = {
                val pageCount = pages.toIntOrNull() ?: 0
                when {
                    title.isBlank() -> errorRes = R.string.error_title_required
                    pageCount <= 0 -> errorRes = R.string.error_page_count
                    else -> {
                        viewModel.saveBook(
                            bookId = existing?.id,
                            title = title.trim(),
                            author = author.trim().ifBlank { null },
                            pageCount = pageCount,
                            coverUri = coverUri,
                            removeCover = removeCover,
                        )
                        onDone()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.action_save))
        }
    }

    if (showCameraDialog) {
        AlertDialog(
            onDismissRequest = { showCameraDialog = false },
            title = { Text(stringResource(R.string.cover_pick_camera)) },
            text = { Text(stringResource(R.string.camera_rationale)) },
            confirmButton = {
                TextButton(onClick = {
                    showCameraDialog = false
                    cameraPermission.launch(Manifest.permission.CAMERA)
                }) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showCameraDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}
