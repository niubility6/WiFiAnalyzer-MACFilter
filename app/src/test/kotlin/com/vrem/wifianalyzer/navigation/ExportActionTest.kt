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
package com.vrem.wifianalyzer.navigation

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.RobolectricUtil
import com.vrem.wifianalyzer.export.ExportRequest
import com.vrem.wifianalyzer.ui.MessageRequest
import com.vrem.wifianalyzer.wifi.model.WiFiConnection
import com.vrem.wifianalyzer.wifi.model.WiFiData
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.scanner.ScannerService
import kotlinx.coroutines.flow.MutableStateFlow
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class ExportActionTest {
    private val mainActivity = RobolectricUtil.INSTANCE.mainActivity
    private val exportRequest: ExportRequest = mock()
    private val scanner: ScannerService = mock()
    private val messageRequest = MessageRequest()

    private val fixture = ExportAction({ exportRequest }, { scanner }, { messageRequest })

    @After
    fun tearDown() {
        verifyNoMoreInteractions(exportRequest, scanner)
    }

    @Test
    fun activate() {
        // Arrange
        val wiFiData = withWiFiData()
        doReturn(MutableStateFlow(wiFiData)).whenever(scanner).wiFiData()
        // Act
        fixture.activate(mainActivity)
        // Assert
        assertThat(messageRequest.message().value).isNull()
        verify(scanner).wiFiData()
        verify(exportRequest).show(mainActivity)
    }

    @Test
    fun activateWithNoWiFiData() {
        // Arrange
        val wiFiData = WiFiData(listOf(), WiFiConnection.EMPTY)
        doReturn(MutableStateFlow(wiFiData)).whenever(scanner).wiFiData()
        // Act
        fixture.activate(mainActivity)
        // Assert
        assertThat(messageRequest.message().value).isEqualTo("No Data")
        verify(scanner).wiFiData()
    }

    private fun withWiFiData(): WiFiData = WiFiData(listOf(WiFiDetail.EMPTY), WiFiConnection.EMPTY)
}
