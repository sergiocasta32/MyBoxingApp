package com.sergio.myboxingapp.feature.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergio.myboxingapp.R
import com.sergio.myboxingapp.data.TransferResult
import com.sergio.myboxingapp.domain.UserSettings
import com.sergio.myboxingapp.ui.components.SectionCard
import com.sergio.myboxingapp.ui.formatTime

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showTimePicker by remember { mutableStateOf(false) }

    // El sistema abre su selector de archivos y nos devuelve una Uri (o null si el usuario cancela).
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(CSV_MIME)) { uri: Uri? ->
        uri?.let(viewModel::exportHistory)
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let(viewModel::importHistory)
    }

    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val settings = state.settings
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            SectionCard(title = stringResource(R.string.settings_reminder_title)) {
                SwitchRow(stringResource(R.string.settings_reminder_enabled), settings.reminderEnabled, viewModel::setReminderEnabled)
                ValueRow(
                    label = stringResource(R.string.settings_reminder_time),
                    value = formatTime(settings.reminderTime),
                    enabled = settings.reminderEnabled,
                    onClick = { showTimePicker = true },
                )
            }
        }
        item {
            SectionCard(title = stringResource(R.string.settings_timer_title)) {
                SwitchRow(stringResource(R.string.settings_bell), settings.bellEnabled, viewModel::setBellEnabled)
            }
        }
        item { WeeklyGoalCard(settings.weeklyGoal, onChange = viewModel::changeWeeklyGoal) }
        item {
            HistoryCard(
                result = state.transferResult,
                onExport = { exportLauncher.launch(EXPORT_FILE_NAME) },
                onImport = { importLauncher.launch(IMPORT_MIME_TYPES) },
            )
        }
    }

    if (showTimePicker) {
        ReminderTimeDialog(
            initialTime = settings.reminderTime,
            onConfirm = { time ->
                viewModel.setReminderTime(time)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
        )
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ValueRow(label: String, value: String, enabled: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun WeeklyGoalCard(goal: Int, onChange: (Int) -> Unit) {
    SectionCard(title = stringResource(R.string.settings_weekly_goal_title)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedButton(onClick = { onChange(-1) }, enabled = goal > UserSettings.WEEKLY_GOAL_RANGE.first) { Text("−") }
            Text(
                text = pluralStringResource(R.plurals.settings_weekly_goal_value, goal, goal),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(onClick = { onChange(1) }, enabled = goal < UserSettings.WEEKLY_GOAL_RANGE.last) { Text("+") }
        }
    }
}

@Composable
private fun HistoryCard(result: TransferResult?, onExport: () -> Unit, onImport: () -> Unit) {
    SectionCard(title = stringResource(R.string.settings_history_title)) {
        Text(
            text = stringResource(R.string.settings_history_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = onExport, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.settings_export)) }
        OutlinedButton(onClick = onImport, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.settings_import)) }
        result?.let { Text(transferMessage(it), style = MaterialTheme.typography.bodyMedium) }
    }
}

@Composable
private fun transferMessage(result: TransferResult): String = when (result) {
    is TransferResult.Exported -> pluralStringResource(R.plurals.settings_export_done, result.count, result.count)
    is TransferResult.Imported -> stringResource(R.string.settings_import_done, result.count)
    TransferResult.Failed -> stringResource(R.string.settings_transfer_failed)
}

private const val CSV_MIME = "text/csv"
private const val EXPORT_FILE_NAME = "myboxingapp-historial.csv"
// Cada gestor de archivos etiqueta los CSV a su manera: se aceptan los tipos más habituales.
private val IMPORT_MIME_TYPES = arrayOf("text/*", "application/csv", "application/octet-stream")
