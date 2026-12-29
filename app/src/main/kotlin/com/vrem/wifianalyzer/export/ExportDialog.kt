/*
 * WiFiAnalyzer
 * Copyright (C) 2015 - 2026 VREM Software Development <VREMSoftwareDevelopment@gmail.com>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.vrem.wifianalyzer.export

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.DialogTitle
import com.vrem.wifianalyzer.ui.Spacing

@Composable
fun ExportDialog(
    exportRequest: ExportRequest,
    onDismiss: () -> Unit,
) {
    val name by exportRequest.name().collectAsState()
    val format by exportRequest.format().collectAsState()
    val context = LocalContext.current
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val uri = result.data?.data
            if (result.resultCode == Activity.RESULT_OK && uri != null) {
                exportRequest.save(context, uri)
            }
        }
    val onShare = { if (exportRequest.share(context)) onDismiss() }
    val onSave = { launcher.launch(exportRequest.createDocumentIntent(context)) }
    AlertDialog(
        onDismiss,
        { TextButton(onShare) { Text(stringResource(R.string.export_share)) } },
        dismissButton = {
            Row {
                TextButton(onSave) { Text(stringResource(R.string.export_save)) }
                TextButton(onDismiss) { Text(stringResource(android.R.string.cancel)) }
            }
        },
        title = { DialogTitle(R.drawable.ic_import_export, R.string.export_title) },
        text = { ExportContent(name, format, exportRequest::setName, exportRequest::setFormat) },
    )
}

@Composable
private fun ExportContent(
    name: String,
    format: ExportFormat,
    onName: (String) -> Unit,
    onFormat: (ExportFormat) -> Unit,
) {
    ProvideTextStyle(MaterialTheme.typography.bodyLarge) {
        Column {
            OutlinedTextField(
                value = name,
                onValueChange = onName,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.export_name)) },
                singleLine = true,
            )
            Row(Modifier.padding(top = Spacing.medium)) {
                ExportFormat.entries.forEach { option ->
                    FilterChip(
                        selected = option == format,
                        onClick = { onFormat(option) },
                        label = { Text(stringResource(option.title)) },
                        modifier = Modifier.padding(end = Spacing.small),
                    )
                }
            }
        }
    }
}
