package com.midroid5g.booksworld.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.ui.AppViewModel
import com.midroid5g.booksworld.ui.components.StarRow
import com.midroid5g.booksworld.ui.share.ReadingCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val criteriaKeys = listOf("style", "idea", "enjoyment")

@Composable
fun RatingScreen(viewModel: AppViewModel, bookId: Long) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val book by remember(bookId) { viewModel.bookFlow(bookId) }.collectAsState(initial = null)
    val quotes by viewModel.quotes.collectAsState()
    val criteria by viewModel.criteria.collectAsState()
    val bookQuotes = quotes.filter { it.bookId == bookId }
    val bookCriteria = criteria.filter { it.bookId == bookId }.associate { it.criterionKey to it.stars }

    var addingQuote by remember { mutableStateOf(false) }
    var deletingQuote by remember { mutableStateOf<Long?>(null) }

    fun saveToGallery() {
        val current = book ?: return
        scope.launch {
            val bitmap = withContext(Dispatchers.Default) { ReadingCard.render(context, current) }
            val saved = withContext(Dispatchers.IO) { ReadingCard.saveToGallery(context, bitmap) }
            viewModel.notify(
                context.getString(if (saved) R.string.card_saved else R.string.card_save_failed),
            )
        }
    }

    val storagePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) saveToGallery() else viewModel.notify(context.getString(R.string.permission_denied))
    }

    val current = book ?: return
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = current.title, style = MaterialTheme.typography.titleLarge)
        Text(
            text = if (current.overallRating == null) {
                stringResource(R.string.rating_none)
            } else {
                stringResource(R.string.rating_overall)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        StarRow(
            value = current.overallRating ?: 0,
            onChange = { viewModel.setOverallRating(bookId, it.takeIf { stars -> stars > 0 }) },
        )

        HorizontalDivider()

        Text(
            text = stringResource(R.string.rating_criteria),
            style = MaterialTheme.typography.titleMedium,
        )
        criteriaKeys.forEach { key ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = stringResource(key.ratingLabelRes()), style = MaterialTheme.typography.bodyLarge)
                StarRow(
                    value = bookCriteria[key] ?: 0,
                    onChange = { viewModel.setCriterionRating(bookId, key, it.takeIf { stars -> stars > 0 }) },
                )
            }
        }

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = stringResource(R.string.quotes_title), style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = { addingQuote = true }) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.quote_add))
            }
        }
        if (bookQuotes.isEmpty()) {
            Text(
                text = stringResource(R.string.quotes_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            bookQuotes.forEach { quote ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = quote.text, style = MaterialTheme.typography.bodyLarge)
                            quote.pageNumber?.let { page ->
                                Text(
                                    text = stringResource(R.string.quote_page_number, page),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(onClick = { deletingQuote = quote.id }) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete))
                        }
                    }
                }
            }
        }

        HorizontalDivider()

        Button(
            onClick = {
                scope.launch {
                    val bitmap = withContext(Dispatchers.Default) { ReadingCard.render(context, current) }
                    withContext(Dispatchers.Main) { ReadingCard.share(context, bitmap) }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.share_card))
        }
        OutlinedButton(
            onClick = {
                val needsPermission = Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    ) != PackageManager.PERMISSION_GRANTED
                if (needsPermission) {
                    storagePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                } else {
                    saveToGallery()
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.action_save_to_gallery))
        }
    }

    if (addingQuote) {
        AddQuoteDialog(
            onDismiss = { addingQuote = false },
            onConfirm = { text, page ->
                addingQuote = false
                viewModel.addQuote(bookId, text, page)
            },
        )
    }

    deletingQuote?.let { quoteId ->
        AlertDialog(
            onDismissRequest = { deletingQuote = null },
            title = { Text(stringResource(R.string.quote_delete_title)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteQuote(quoteId)
                    deletingQuote = null
                }) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { deletingQuote = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun AddQuoteDialog(onDismiss: () -> Unit, onConfirm: (String, Int?) -> Unit) {
    var text by remember { mutableStateOf("") }
    var page by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.quote_add)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(stringResource(R.string.quote_field)) },
                    minLines = 3,
                )
                OutlinedTextField(
                    value = page,
                    onValueChange = { value -> page = value.filter { it.isDigit() }.take(5) },
                    label = { Text(stringResource(R.string.quote_page)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(text, page.toIntOrNull()) },
                enabled = text.isNotBlank(),
            ) { Text(stringResource(R.string.action_add)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

private fun String.ratingLabelRes(): Int = when (this) {
    "style" -> R.string.rating_style
    "idea" -> R.string.rating_idea
    else -> R.string.rating_enjoyment
}
