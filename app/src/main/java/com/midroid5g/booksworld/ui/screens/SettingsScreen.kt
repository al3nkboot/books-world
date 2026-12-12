package com.midroid5g.booksworld.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.ui.components.localizeDigits
import com.midroid5g.booksworld.ui.components.normalizeDigits
import com.midroid5g.booksworld.domain.AppLanguage
import com.midroid5g.booksworld.domain.CalendarType
import com.midroid5g.booksworld.domain.ThemeMode
import com.midroid5g.booksworld.ui.AppViewModel
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import com.midroid5g.booksworld.ui.components.formatNumber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: AppViewModel, onAbout: () -> Unit) {
    val settings by viewModel.settings.collectAsState()
    val context = LocalContext.current
    var editTarget by remember { mutableStateOf(false) }
    var editRest by remember { mutableStateOf(false) }
    var pendingRestore by remember { mutableStateOf<Uri?>(null) }

    val createBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri -> uri?.let { viewModel.exportBackup(it) } }
    val openBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let { pendingRestore = it } }
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.saveSettings(settings.copy(reminderEnabled = true))
        } else {
            viewModel.notify(context.getString(R.string.permission_denied))
        }
    }

    fun setReminder(enabled: Boolean) {
        if (!enabled) {
            viewModel.saveSettings(settings.copy(reminderEnabled = false))
            return
        }
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.saveSettings(settings.copy(reminderEnabled = true))
        }
    }

    val timeFormatter = remember {
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SettingsCard(title = stringResource(R.string.settings_language)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { language ->
                    FilterChip(
                        selected = settings.language == language,
                        onClick = {
                            if (settings.language != language) {
                                viewModel.setLanguage(language)
                                (context as? android.app.Activity)?.recreate()
                            }
                        },
                        label = { Text(stringResource(language.labelRes())) },
                    )
                }
            }
        }

        SettingsCard(title = stringResource(R.string.settings_theme)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.theme == mode,
                        onClick = { viewModel.saveSettings(settings.copy(theme = mode)) },
                        label = { Text(stringResource(mode.labelRes())) },
                    )
                }
            }
        }

        SettingsCard(title = stringResource(R.string.settings_target)) {
            SettingRow(
                title = stringResource(R.string.settings_target),
                value = formatNumber(settings.targetPages),
                onClick = { editTarget = true },
            )
            HorizontalDivider()
            SettingRow(
                title = stringResource(R.string.settings_rest_days),
                value = formatNumber(settings.restDaysPerMonth),
                onClick = { editRest = true },
            )
            HorizontalDivider()
            Text(
                text = stringResource(R.string.settings_calendar),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = settings.calendar == CalendarType.GREGORIAN,
                    onClick = {
                        viewModel.saveSettings(settings.copy(calendar = CalendarType.GREGORIAN))
                    },
                    label = { Text(stringResource(R.string.calendar_gregorian)) },
                )
                FilterChip(
                    selected = settings.calendar == CalendarType.HIJRI,
                    onClick = { viewModel.saveSettings(settings.copy(calendar = CalendarType.HIJRI)) },
                    label = { Text(stringResource(R.string.calendar_hijri)) },
                )
            }
        }

        SettingsCard(title = stringResource(R.string.settings_reminder)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_reminder),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Switch(checked = settings.reminderEnabled, onCheckedChange = { setReminder(it) })
            }
            SettingRow(
                title = stringResource(R.string.settings_reminder_time),
                value = LocalTime.of(settings.reminderHour, settings.reminderMinute)
                    .format(timeFormatter),
                onClick = {
                    TimePickerDialog(
                        context,
                        { _, hour, minute ->
                            viewModel.saveSettings(
                                settings.copy(reminderHour = hour, reminderMinute = minute),
                            )
                        },
                        settings.reminderHour,
                        settings.reminderMinute,
                        DateFormat.is24HourFormat(context),
                    ).show()
                },
            )
        }

        SettingsCard(title = stringResource(R.string.settings_data)) {
            OutlinedButton(
                onClick = { createBackup.launch("books-world-backup.json") },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.settings_backup_export))
            }
            OutlinedButton(
                onClick = { openBackup.launch(arrayOf("application/json", "text/plain")) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.settings_backup_import))
            }
            Text(
                text = stringResource(R.string.settings_backup_note),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        SettingsCard(title = stringResource(R.string.settings_about)) {
            SettingRow(
                title = stringResource(R.string.settings_about),
                value = "",
                onClick = onAbout,
            )
        }
    }

    if (editTarget) {
        NumberDialog(
            title = stringResource(R.string.settings_target),
            initial = settings.targetPages,
            min = 1,
            onDismiss = { editTarget = false },
            onConfirm = { value ->
                editTarget = false
                viewModel.saveSettings(settings.copy(targetPages = value))
            },
        )
    }

    if (editRest) {
        NumberDialog(
            title = stringResource(R.string.settings_rest_days),
            initial = settings.restDaysPerMonth,
            min = 0,
            onDismiss = { editRest = false },
            onConfirm = { value ->
                editRest = false
                viewModel.saveSettings(settings.copy(restDaysPerMonth = value))
            },
        )
    }

    pendingRestore?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Text(stringResource(R.string.restore_confirm_title)) },
            text = { Text(stringResource(R.string.restore_confirm_message)) },
            confirmButton = {
                TextButton(onClick = {
                    pendingRestore = null
                    viewModel.importBackup(uri)
                }) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestore = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            content()
        }
    }
}

@Composable
private fun SettingRow(title: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun NumberDialog(
    title: String,
    initial: Int,
    min: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var text by remember { mutableStateOf(initial.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = localizeDigits(text),
                onValueChange = { value -> text = normalizeDigits(value).filter { it.isDigit() }.take(3) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { text.toIntOrNull()?.takeIf { it >= min }?.let(onConfirm) },
                enabled = (text.toIntOrNull() ?: -1) >= min,
            ) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

private fun AppLanguage.labelRes(): Int = when (this) {
    AppLanguage.SYSTEM -> R.string.language_system
    AppLanguage.ARABIC -> R.string.language_arabic
    AppLanguage.ENGLISH -> R.string.language_english
}

private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}
