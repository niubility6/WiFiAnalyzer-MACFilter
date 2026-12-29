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

import android.content.ComponentName
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.RobolectricUtil
import com.vrem.wifianalyzer.ui.MessageRequest
import com.vrem.wifianalyzer.wifi.model.WiFiConnection
import com.vrem.wifianalyzer.wifi.model.WiFiData
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.scanner.ScannerService
import kotlinx.coroutines.flow.MutableStateFlow
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doNothing
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.spy
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import java.io.OutputStream

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class ExportRequestTest {
    private val mainActivity = RobolectricUtil.INSTANCE.mainActivity
    private val export: Export = mock()
    private val intent: Intent = mock()
    private val componentName: ComponentName = mock()
    private val scanner: ScannerService = mock()
    private val messageRequest = MessageRequest()
    private val fixture = ExportRequest(Export(), { scanner }, { messageRequest })
    private val mockedFixture = ExportRequest(export, { scanner }, { messageRequest })

    @Test
    fun show() {
        // Arrange
        doReturn(MutableStateFlow(withWiFiData())).whenever(scanner).wiFiData()
        // Act
        fixture.show(mainActivity)
        // Assert
        assertThat(fixture.visible().value).isTrue()
        assertThat(fixture.name().value).startsWith("Access Points-")
        assertThat(fixture.format().value).isEqualTo(ExportFormat.CSV)
        assertThat(fixture.wiFiDetails()).hasSize(1)
    }

    @Test
    fun dismiss() {
        // Arrange
        doReturn(MutableStateFlow(withWiFiData())).whenever(scanner).wiFiData()
        fixture.show(mainActivity)
        // Act
        fixture.dismiss()
        // Assert
        assertThat(fixture.visible().value).isFalse()
    }

    @Test
    fun setNameAndFormat() {
        // Arrange
        // Act
        fixture.setName("my export")
        fixture.setFormat(ExportFormat.JSON)
        // Assert
        assertThat(fixture.name().value).isEqualTo("my export")
        assertThat(fixture.format().value).isEqualTo(ExportFormat.JSON)
    }

    @Test
    fun fileName() {
        // Arrange
        fixture.setName("my/export:name")
        // Act
        val actual = fixture.fileName(mainActivity)
        // Assert
        assertThat(actual).isEqualTo("my_export_name.csv")
    }

    @Test
    fun fileNameWithBlankName() {
        // Arrange
        fixture.setName("  ")
        // Act
        val actual = fixture.fileName(mainActivity)
        // Assert
        assertThat(actual).startsWith("Access Points-").endsWith(".csv")
    }

    @Test
    fun createDocumentIntent() {
        // Arrange
        fixture.setName("my export")
        // Act
        val actual = fixture.createDocumentIntent(mainActivity)
        // Assert
        assertThat(actual.action).isEqualTo(Intent.ACTION_CREATE_DOCUMENT)
        assertThat(actual.type).isEqualTo(ExportFormat.CSV.mimeType)
        assertThat(actual.getCharSequenceExtra(Intent.EXTRA_TITLE)).isEqualTo("my export.csv")
    }

    @Test
    fun createDocumentIntentForJson() {
        // Arrange
        fixture.setFormat(ExportFormat.JSON)
        // Act
        val actual = fixture.createDocumentIntent(mainActivity)
        // Assert
        assertThat(actual.action).isEqualTo(Intent.ACTION_CREATE_DOCUMENT)
        assertThat(actual.type).isEqualTo(ExportFormat.JSON.mimeType)
        assertThat(actual.getCharSequenceExtra(Intent.EXTRA_TITLE)).endsWith(".json")
    }

    @Test
    fun share() {
        // Arrange
        val activity = spy(mainActivity)
        doNothing().whenever(activity).startActivity(any())
        doReturn(intent).whenever(export).export(any(), any(), any(), any(), any())
        doReturn(componentName).whenever(intent).resolveActivity(any())
        // Act
        val actual = mockedFixture.share(activity)
        // Assert
        assertThat(actual).isTrue()
        verify(activity).startActivity(intent)
    }

    @Test
    fun shareNotAvailable() {
        // Arrange
        doReturn(Intent(Intent.ACTION_SEND)).whenever(export).export(any(), any(), any(), any(), any())
        // Act
        val actual = mockedFixture.share(mainActivity)
        // Assert
        assertThat(actual).isFalse()
        assertThat(messageRequest.message().value).isEqualTo("Export not available")
    }

    @Test
    fun save() {
        // Arrange
        val context: Context = mock()
        val contentResolver: ContentResolver = mock()
        val outputStream: OutputStream = mock()
        val uri: Uri = mock()
        doReturn(contentResolver).whenever(context).contentResolver
        doReturn(outputStream).whenever(contentResolver).openOutputStream(uri)
        doReturn("2026/12/29-11:46:58").whenever(export).timestamp(any())
        doReturn("data").whenever(export).content(any(), any(), any(), any())
        // Act
        val actual = mockedFixture.save(context, uri)
        // Assert
        assertThat(actual).isTrue()
        verify(outputStream).write("data".toByteArray(Charsets.UTF_8))
    }

    @Test
    fun saveFails() {
        // Arrange
        val context: Context = mock()
        val contentResolver: ContentResolver = mock()
        val uri: Uri = mock()
        doReturn(contentResolver).whenever(context).contentResolver
        doReturn(null).whenever(contentResolver).openOutputStream(uri)
        // Act
        val actual = mockedFixture.save(context, uri)
        // Assert
        assertThat(actual).isFalse()
        assertThat(messageRequest.message().value).isNotNull()
    }

    private fun withWiFiData(): WiFiData = WiFiData(listOf(WiFiDetail.EMPTY), WiFiConnection.EMPTY)
}
