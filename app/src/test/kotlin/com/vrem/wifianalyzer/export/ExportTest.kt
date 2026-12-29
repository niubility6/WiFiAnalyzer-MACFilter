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
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.FastRoaming
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSecurity
import com.vrem.wifianalyzer.wifi.model.WiFiSignal
import com.vrem.wifianalyzer.wifi.model.WiFiSignalExtra
import com.vrem.wifianalyzer.wifi.model.WiFiStandard
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExportTest {
    private val name = "name"
    private val date = Date()

    private val context: Context = mock()
    private val applicationContext: Context = mock()
    private val exportIntent: ExportIntent = mock()
    private val intent: Intent = mock()
    private val fixture = Export(exportIntent)

    @After
    fun tearDown() {
        verifyNoMoreInteractions(context, exportIntent, intent, applicationContext)
    }

    @Test
    fun export() {
        // Arrange
        val wiFiDetails = withWiFiDetails()
        val count = wiFiDetails.size
        val timestamp = timestamp(date)
        val title = "$name-${fileTimestamp(date)}"
        val data = data(timestamp)
        doReturn(applicationContext).whenever(context).applicationContext
        doReturn(name).whenever(applicationContext).getString(R.string.action_access_points)
        doReturn("802.11AC").whenever(applicationContext).getString(WiFiStandard.AC.fullResource)
        doReturn("802.11R").whenever(applicationContext).getString(FastRoaming.FR_802_11R.textResource)
        doReturn(intent).whenever(exportIntent).intent(title, data, "text/csv")
        // Act
        val actual = fixture.export(context, wiFiDetails, date)
        // Assert
        assertThat(actual).isEqualTo(intent)
        verify(context).applicationContext
        verify(applicationContext).getString(R.string.action_access_points)
        verify(applicationContext, times(count)).getString(WiFiStandard.AC.fullResource)
        verify(applicationContext, times(count)).getString(FastRoaming.FR_802_11R.textResource)
        verify(exportIntent).intent(title, data, "text/csv")
    }

    @Test
    fun timestamp() {
        // Arrange
        val expected = timestamp(date)
        // Act
        val actual = fixture.timestamp(date)
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun fileTimestamp() {
        // Arrange
        val expected = fileTimestamp(date)
        // Act
        val actual = fixture.fileTimestamp(date)
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun data() {
        // Arrange
        val wiFiDetails = withWiFiDetails()
        val count = wiFiDetails.size
        val timestamp = timestamp(date)
        val expected = data(timestamp)
        doReturn("802.11AC").whenever(applicationContext).getString(WiFiStandard.AC.fullResource)
        doReturn("802.11R").whenever(applicationContext).getString(FastRoaming.FR_802_11R.textResource)
        // Act
        val actual = fixture.data(applicationContext, wiFiDetails, timestamp)
        // Assert
        assertThat(actual).isEqualTo(expected)
        verify(applicationContext, times(count)).getString(WiFiStandard.AC.fullResource)
        verify(applicationContext, times(count)).getString(FastRoaming.FR_802_11R.textResource)
    }

    @Test
    fun dataJson() {
        // Arrange
        val wiFiDetails = withWiFiDetails()
        val count = wiFiDetails.size
        val timestamp = timestamp(date)
        doReturn("802.11AC").whenever(applicationContext).getString(WiFiStandard.AC.fullResource)
        doReturn("802.11R").whenever(applicationContext).getString(FastRoaming.FR_802_11R.textResource)
        // Act
        val actual = fixture.dataJson(applicationContext, wiFiDetails, timestamp)
        // Assert
        assertThat(actual).startsWith("[\n").endsWith("]\n")
        assertThat(actual).contains("\"timeStamp\": \"$timestamp\"")
        assertThat(actual).contains("\"ssid\": \"SSID10\"")
        assertThat(actual).contains("\"bssid\": \"BSSID10\"")
        assertThat(actual).contains("\"strength\": \"-10dBm\"")
        assertThat(actual).contains("\"primaryChannel\": 3")
        assertThat(actual).contains("\"primaryFrequency\": \"2422MHz\"")
        assertThat(actual).contains("\"centerChannel\": 5")
        assertThat(actual).contains("\"centerFrequency\": \"2432MHz\"")
        assertThat(actual).contains("\"width\": \"40MHz\"")
        assertThat(actual).contains("\"distance\": \"~0.0m\"")
        assertThat(actual).contains("\"802.11mc\": true")
        assertThat(actual).contains("\"security\": \"capabilities10\"")
        assertThat(actual).contains("\"standard\": \"802.11AC\"")
        assertThat(actual).contains("\"fastRoaming\": \"802.11R\"")
        assertThat(actual.split("\n").count { it.trim() == "{" }).isEqualTo(count)
        verify(applicationContext, times(count)).getString(WiFiStandard.AC.fullResource)
        verify(applicationContext, times(count)).getString(FastRoaming.FR_802_11R.textResource)
    }

    @Test
    fun dataJsonEscapesSpecialCharacters() {
        // Arrange
        val wiFiDetail =
            WiFiDetail(WiFiIdentifier("SSID \"quoted\" \\ back", "BSSID"), WiFiSecurity("capabilities"), wiFiSignal())
        val timestamp = timestamp(date)
        doReturn("802.11AC").whenever(applicationContext).getString(WiFiStandard.AC.fullResource)
        doReturn("802.11R").whenever(applicationContext).getString(FastRoaming.FR_802_11R.textResource)
        // Act
        val actual = fixture.dataJson(applicationContext, listOf(wiFiDetail), timestamp)
        verify(applicationContext).getString(WiFiStandard.AC.fullResource)
        verify(applicationContext).getString(FastRoaming.FR_802_11R.textResource)
        // Assert
        assertThat(actual).contains("\"ssid\": \"SSID \\\"quoted\\\" \\\\ back\"")
    }

    @Test
    fun content() {
        // Arrange
        val wiFiDetails = withWiFiDetails()
        val count = wiFiDetails.size
        val timestamp = timestamp(date)
        doReturn("802.11AC").whenever(applicationContext).getString(WiFiStandard.AC.fullResource)
        doReturn("802.11R").whenever(applicationContext).getString(FastRoaming.FR_802_11R.textResource)
        // Act
        val csv = fixture.content(applicationContext, wiFiDetails, ExportFormat.CSV, timestamp)
        val json = fixture.content(applicationContext, wiFiDetails, ExportFormat.JSON, timestamp)
        // Assert
        assertThat(csv).isEqualTo(data(timestamp))
        assertThat(json).contains("\"ssid\": \"SSID10\"")
        verify(applicationContext, times(count * 2)).getString(WiFiStandard.AC.fullResource)
        verify(applicationContext, times(count * 2)).getString(FastRoaming.FR_802_11R.textResource)
    }

    @Test
    fun title() {
        // Arrange
        val timestamp = timestamp(date)
        val expected = "$name-$timestamp"
        doReturn(name).whenever(applicationContext).getString(R.string.action_access_points)
        // Act
        val actual = fixture.title(applicationContext, timestamp)
        // Assert
        assertThat(actual).isEqualTo(expected)
        verify(applicationContext).getString(R.string.action_access_points)
    }

    @Test
    fun defaultName() {
        // Arrange
        val expected = "$name-${fileTimestamp(date)}"
        doReturn(name).whenever(applicationContext).getString(R.string.action_access_points)
        // Act
        val actual = fixture.defaultName(applicationContext, date)
        // Assert
        assertThat(actual).isEqualTo(expected)
        verify(applicationContext).getString(R.string.action_access_points)
    }

    @Test
    fun fileName() {
        // Arrange
        val expected = "AccessPoints.csv"
        // Act
        val actual = fixture.fileName("AccessPoints", ExportFormat.CSV)
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun fileNameKeepsGivenExtension() {
        // Arrange
        val expected = "AccessPoints.json"
        // Act
        val actual = fixture.fileName("AccessPoints.json", ExportFormat.JSON)
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun sanitize() {
        // Arrange
        val expected = "my_export_name"
        // Act
        val actual = fixture.sanitize("my/export:name")
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun sanitizeRemovesLeadingAndTrailingDots() {
        // Arrange
        val expected = "export"
        // Act
        val actual = fixture.sanitize("..export..")
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    private fun fileTimestamp(date: Date): String = SimpleDateFormat("yyyy-MM-dd-HH-mm-ss", Locale.US).format(date)

    private fun timestamp(date: Date): String = SimpleDateFormat("yyyy/MM/dd-HH:mm:ss", Locale.US).format(date)

    private fun withWiFiDetails(): List<WiFiDetail> = listOf(withWiFiDetail(10), withWiFiDetail(20), withWiFiDetail(30))

    private fun withWiFiDetail(offset: Int): WiFiDetail {
        val wiFiSignalExtra = WiFiSignalExtra(true, WiFiStandard.AC, listOf(FastRoaming.FR_802_11R))
        val wiFiSignal = WiFiSignal(2412 + offset, 2422 + offset, WiFiWidth.MHZ_40, -offset, wiFiSignalExtra)
        val wiFiIdentifier = WiFiIdentifier("SSID$offset", "BSSID$offset")
        val wiFiSecurity = WiFiSecurity("capabilities$offset")
        return WiFiDetail(wiFiIdentifier, wiFiSecurity, wiFiSignal)
    }

    private fun wiFiSignal(): WiFiSignal {
        val wiFiSignalExtra = WiFiSignalExtra(true, WiFiStandard.AC, listOf(FastRoaming.FR_802_11R))
        return WiFiSignal(2412, 2422, WiFiWidth.MHZ_40, -10, wiFiSignalExtra)
    }

    private fun data(timestamp: String): String =
        "Time Stamp|SSID|BSSID|Strength|Primary Channel|Primary Frequency|Center Channel|Center Frequency|" +
            "Width (Range)|Distance|802.11mc|Security|Standard|FastRoaming\n" +
            timestamp +
            "|SSID10|BSSID10|-10dBm|3|2422MHz|5|2432MHz|40MHz (2412 - 2452)|~0.0m|true|capabilities10|802.11AC|" +
            "802.11R\n" +
            timestamp +
            "|SSID20|BSSID20|-20dBm|5|2432MHz|7|2442MHz|40MHz (2422 - 2462)|~0.1m|true|capabilities20|802.11AC|" +
            "802.11R\n" +
            timestamp +
            "|SSID30|BSSID30|-30dBm|7|2442MHz|9|2452MHz|40MHz (2432 - 2472)|~0.3m|true|capabilities30|802.11AC|" +
            "802.11R\n"
}
