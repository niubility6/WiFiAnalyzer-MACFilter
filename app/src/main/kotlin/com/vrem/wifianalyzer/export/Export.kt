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
import android.net.wifi.WifiInfo
import com.vrem.util.EMPTY
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TIME_STAMP_FORMAT = "yyyy/MM/dd-HH:mm:ss"
private const val FILE_TIME_STAMP_FORMAT = "yyyy-MM-dd-HH-mm-ss"
private const val FIELD_SEPARATOR = "|"
private const val LINE_END = "\n"
private const val JSON_INDENT = "  "
private const val ILLEGAL_FILE_NAME_CHARACTERS = "/\\:*?\"<>|"
private const val FILE_NAME_MAX_LENGTH = 100
private const val REPLACEMENT_CHARACTER = '_'
private const val SPACE = ' '

class Export(
    private val exportIntent: ExportIntent = ExportIntent(),
) {
    private val header =
        listOf(
            "Time Stamp",
            "SSID",
            "BSSID",
            "Strength",
            "Primary Channel",
            "Primary Frequency",
            "Center Channel",
            "Center Frequency",
            "Width (Range)",
            "Distance",
            "802.11mc",
            "Security",
            "Standard",
            "FastRoaming",
        ).joinToString(FIELD_SEPARATOR, postfix = LINE_END)

    fun export(
        context: Context,
        wiFiDetails: List<WiFiDetail>,
        date: Date,
    ): Intent = export(context, wiFiDetails, ExportFormat.CSV, "", date)

    fun export(
        context: Context,
        wiFiDetails: List<WiFiDetail>,
        format: ExportFormat,
        name: String,
        date: Date,
    ): Intent {
        val applicationContext: Context = context.applicationContext
        val timestamp = timestamp(date)
        val title = if (name.isBlank()) defaultName(applicationContext, date) else name
        return exportIntent.intent(title, content(applicationContext, wiFiDetails, format, timestamp), format.mimeType)
    }

    fun content(
        context: Context,
        wiFiDetails: List<WiFiDetail>,
        format: ExportFormat,
        timestamp: String,
    ): String =
        when (format) {
            ExportFormat.CSV -> data(context, wiFiDetails, timestamp)
            ExportFormat.JSON -> dataJson(context, wiFiDetails, timestamp)
        }

    fun data(
        context: Context,
        wiFiDetails: List<WiFiDetail>,
        timestamp: String,
    ): String =
        header + wiFiDetails.joinToString(separator = String.EMPTY, transform = toExportString(context, timestamp))

    fun dataJson(
        context: Context,
        wiFiDetails: List<WiFiDetail>,
        timestamp: String,
    ): String {
        val entries = wiFiDetails.joinToString(separator = "," + LINE_END) { jsonEntry(context, it, timestamp) }
        return "[" + LINE_END + entries + LINE_END + "]" + LINE_END
    }

    fun title(
        context: Context,
        timestamp: String,
    ): String {
        val title: String = context.getString(R.string.action_access_points)
        return "$title-$timestamp"
    }

    fun defaultName(
        context: Context,
        date: Date,
    ): String = title(context, fileTimestamp(date))

    fun fileName(
        name: String,
        format: ExportFormat,
    ): String {
        val sanitized = sanitize(name)
        return if (sanitized.endsWith(format.extension, ignoreCase = true)) sanitized else sanitized + format.extension
    }

    fun sanitize(name: String): String =
        name
            .trim()
            .take(FILE_NAME_MAX_LENGTH)
            .map { if (it in ILLEGAL_FILE_NAME_CHARACTERS || it.isISOControl()) REPLACEMENT_CHARACTER else it }
            .joinToString(String.EMPTY)
            .trim('.', SPACE)

    fun timestamp(date: Date): String = SimpleDateFormat(TIME_STAMP_FORMAT, Locale.US).format(date)

    fun fileTimestamp(date: Date): String = SimpleDateFormat(FILE_TIME_STAMP_FORMAT, Locale.US).format(date)

    private fun toExportString(
        context: Context,
        timestamp: String,
    ): (WiFiDetail) -> String =
        {
            with(it) {
                listOf(
                    timestamp,
                    wiFiIdentifier.ssid,
                    wiFiIdentifier.bssid,
                    wiFiSignal.levelDisplay(),
                    wiFiSignal.primaryWiFiChannel.channel,
                    wiFiSignal.primaryFrequencyDisplay(),
                    wiFiSignal.centerWiFiChannel.channel,
                    "${wiFiSignal.centerFrequency}${WifiInfo.FREQUENCY_UNITS}",
                    "${wiFiSignal.wiFiWidth.frequencyWidth}${WifiInfo.FREQUENCY_UNITS} " +
                        "(${wiFiSignal.frequencyRangeDisplay()})",
                    wiFiSignal.distance,
                    wiFiSignal.extra.is80211mc,
                    wiFiSecurity.capabilities,
                    wiFiSignal.extra.wiFiStandardDisplay(context),
                    wiFiSignal.extra.fastRoamingDisplay(context),
                ).joinToString(FIELD_SEPARATOR, postfix = LINE_END)
            }
        }

    private fun jsonEntry(
        context: Context,
        wiFiDetail: WiFiDetail,
        timestamp: String,
    ): String {
        val fields =
            with(wiFiDetail) {
                val centerFrequency = wiFiSignal.centerFrequency.toString() + WifiInfo.FREQUENCY_UNITS
                val width = wiFiSignal.wiFiWidth.frequencyWidth.toString() + WifiInfo.FREQUENCY_UNITS
                listOf(
                    "\"timeStamp\"" to jsonValue(timestamp),
                    "\"ssid\"" to jsonValue(wiFiIdentifier.ssid),
                    "\"bssid\"" to jsonValue(wiFiIdentifier.bssid),
                    "\"strength\"" to jsonValue(wiFiSignal.levelDisplay()),
                    "\"primaryChannel\"" to wiFiSignal.primaryWiFiChannel.channel.toString(),
                    "\"primaryFrequency\"" to jsonValue(wiFiSignal.primaryFrequencyDisplay()),
                    "\"centerChannel\"" to wiFiSignal.centerWiFiChannel.channel.toString(),
                    "\"centerFrequency\"" to jsonValue(centerFrequency),
                    "\"width\"" to jsonValue(width),
                    "\"range\"" to jsonValue(wiFiSignal.frequencyRangeDisplay()),
                    "\"distance\"" to jsonValue(wiFiSignal.distance),
                    "\"802.11mc\"" to wiFiSignal.extra.is80211mc.toString(),
                    "\"security\"" to jsonValue(wiFiSecurity.capabilities),
                    "\"standard\"" to jsonValue(wiFiSignal.extra.wiFiStandardDisplay(context)),
                    "\"fastRoaming\"" to jsonValue(wiFiSignal.extra.fastRoamingDisplay(context)),
                )
            }
        val body = fields.joinToString(separator = "," + LINE_END) { JSON_INDENT + it.first + ": " + it.second }
        return JSON_INDENT + "{" + LINE_END + body + LINE_END + JSON_INDENT + "}"
    }

    private fun jsonValue(value: String): String {
        val escaped = StringBuilder()
        value.forEach { character ->
            when (character) {
                '"' -> escaped.append("\\\"")
                '\\' -> escaped.append("\\\\")
                '\n' -> escaped.append("\\n")
                '\r' -> escaped.append("\\r")
                '\t' -> escaped.append("\\t")
                else ->
                    if (character.isISOControl()) {
                        escaped.append(unicodeEscape(character))
                    } else {
                        escaped.append(character)
                    }
            }
        }
        return "\"" + escaped + "\""
    }

    private fun unicodeEscape(character: Char): String = "\\u%04x".format(character.code)
}
