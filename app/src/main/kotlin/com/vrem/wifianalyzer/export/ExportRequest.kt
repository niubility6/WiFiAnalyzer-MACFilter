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

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.vrem.annotation.OpenClass
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.MessageRequest
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.scanner.ScannerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.IOException
import java.util.Date

private const val EMPTY_NAME = ""

@OpenClass
class ExportRequest(
    private val export: Export = Export(),
    private val scannerService: () -> ScannerService,
    private val messageRequest: () -> MessageRequest,
) {
    private val visibleState = MutableStateFlow(false)
    private val nameState = MutableStateFlow(EMPTY_NAME)
    private val formatState = MutableStateFlow(ExportFormat.CSV)
    private val timestampState = MutableStateFlow(EMPTY_NAME)
    private val wiFiDetailsState = MutableStateFlow<List<WiFiDetail>>(emptyList())

    fun visible(): StateFlow<Boolean> = visibleState

    fun name(): StateFlow<String> = nameState

    fun format(): StateFlow<ExportFormat> = formatState

    fun show(context: Context) {
        val date = Date()
        wiFiDetailsState.value = scannerService().wiFiData().value.wiFiDetails
        nameState.value = export.defaultName(context, date)
        timestampState.value = export.timestamp(date)
        formatState.value = ExportFormat.CSV
        visibleState.value = true
    }

    fun dismiss() {
        visibleState.value = false
    }

    fun setName(name: String) {
        nameState.value = name
    }

    fun setFormat(format: ExportFormat) {
        formatState.value = format
    }

    fun wiFiDetails(): List<WiFiDetail> = wiFiDetailsState.value

    fun content(context: Context): String =
        export.content(context, wiFiDetails(), formatState.value, timestampState.value)

    fun fileName(context: Context): String =
        export.fileName(nameState.value.ifBlank { export.defaultName(context, Date()) }, formatState.value)

    fun createDocumentIntent(context: Context): Intent =
        Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = formatState.value.mimeType
            putExtra(Intent.EXTRA_TITLE, fileName(context))
        }

    fun share(context: Context): Boolean {
        val intent = export.export(context, wiFiDetails(), formatState.value, nameState.value, Date())
        if (intent.resolveActivity(context.packageManager) == null) {
            messageRequest().show(context.getString(R.string.export_not_available))
            return false
        }
        return runCatching { context.startActivity(intent) }.fold(
            onSuccess = { true },
            onFailure = {
                messageRequest().show(it)
                false
            },
        )
    }

    fun save(
        context: Context,
        uri: Uri,
    ): Boolean =
        runCatching {
            val output = context.contentResolver.openOutputStream(uri) ?: throw IOException("Unable to open " + uri)
            output.use { it.write(content(context).toByteArray(Charsets.UTF_8)) }
        }.fold(
            onSuccess = { true },
            onFailure = {
                messageRequest().show(it)
                false
            },
        )
}
