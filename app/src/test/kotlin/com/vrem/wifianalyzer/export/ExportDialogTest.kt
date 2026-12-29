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
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.RobolectricUtil
import com.vrem.wifianalyzer.ui.MessageRequest
import com.vrem.wifianalyzer.wifi.model.WiFiConnection
import com.vrem.wifianalyzer.wifi.model.WiFiData
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.scanner.ScannerService
import kotlinx.coroutines.flow.MutableStateFlow
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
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
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ExportDialogTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val mainActivity = RobolectricUtil.INSTANCE.mainActivity
    private val export: Export = mock()
    private val intent: Intent = mock()
    private val componentName: ComponentName = mock()
    private val scanner: ScannerService = mock()
    private val messageRequest = MessageRequest()
    private val exportRequest = ExportRequest(export, { scanner }, { messageRequest })

    @Before
    fun setUp() {
        doReturn(MutableStateFlow(withWiFiData())).whenever(scanner).wiFiData()
        doReturn("AccessPoints-test").whenever(export).defaultName(any(), any())
    }

    @Test
    fun exportDialogShowsContent() {
        // Arrange
        exportRequest.show(mainActivity)
        // Act
        setContent()
        // Assert
        composeTestRule.onNodeWithText("Export").assertIsDisplayed()
        composeTestRule.onNodeWithText("AccessPoints-test").assertIsDisplayed()
        composeTestRule.onNodeWithText("CSV").assertIsDisplayed()
        composeTestRule.onNodeWithText("JSON").assertIsDisplayed()
        composeTestRule.onNodeWithText("Share").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save to file").assertIsDisplayed()
    }

    @Test
    fun exportDialogChangesName() {
        // Arrange
        exportRequest.show(mainActivity)
        setContent()
        // Act
        composeTestRule.onNodeWithText("AccessPoints-test").performTextReplacement("MyExport")
        composeTestRule.waitForIdle()
        // Assert
        assertThat(exportRequest.name().value).isEqualTo("MyExport")
    }

    @Test
    fun exportDialogSelectsJsonFormat() {
        // Arrange
        exportRequest.show(mainActivity)
        setContent()
        // Act
        composeTestRule.onNodeWithText("JSON").performClick()
        composeTestRule.waitForIdle()
        // Assert
        assertThat(exportRequest.format().value).isEqualTo(ExportFormat.JSON)
    }

    @Test
    fun exportDialogShares() {
        // Arrange
        val activity = spy(mainActivity)
        doNothing().whenever(activity).startActivity(any())
        exportRequest.show(mainActivity)
        doReturn(intent).whenever(export).export(any(), any(), any(), any(), any())
        doReturn(componentName).whenever(intent).resolveActivity(any())
        setContent(activity)
        // Act
        composeTestRule.onNodeWithText("Share").performClick()
        composeTestRule.waitForIdle()
        // Assert
        verify(activity).startActivity(intent)
    }

    private fun setContent(activity: Activity = mainActivity) {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalContext provides activity) {
                ExportDialog(exportRequest, {})
            }
        }
    }

    private fun withWiFiData(): WiFiData = WiFiData(listOf(WiFiDetail.EMPTY), WiFiConnection.EMPTY)
}
