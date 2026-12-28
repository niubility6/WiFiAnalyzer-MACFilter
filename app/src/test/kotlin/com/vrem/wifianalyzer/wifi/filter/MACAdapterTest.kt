/*
 * WiFiAnalyzer
 * Copyright (C) 2015 - 2026 VREM Software Development <VREMSoftwareDevelopment@gmail.com>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Foundation, either version 3 of the License, or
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
package com.vrem.wifianalyzer.wifi.filter

import com.vrem.wifianalyzer.settings.Settings
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions

class MACAdapterTest {
    private val macValues: Set<String> = setOf("00:0C:41", "AA:BB:CC")
    private val settings: Settings = mock()
    private val fixture = MACAdapter(macValues)

    @After
    fun tearDown() {
        verifyNoMoreInteractions(settings)
    }

    @Test
    fun getValues() {
        // Act
        val actual = fixture.selections
        // Assert
        assertThat(actual).containsAll(macValues)
    }

    @Test
    fun isActive() {
        assertThat(fixture.isActive()).isTrue
    }

    @Test
    fun isNotActiveWithEmptyValue() {
        // Act
        fixture.selections = setOf()
        // Assert
        assertThat(fixture.isActive()).isFalse
        assertThat(fixture.selections).isEmpty()
    }

    @Test
    fun isNotActiveWithReset() {
        // Act
        fixture.reset()
        // Assert
        assertThat(fixture.isActive()).isFalse
        assertThat(fixture.selections).isEmpty()
    }

    @Test
    fun save() {
        // Act
        fixture.save(settings)
        // Assert
        verify(settings).saveMACs(macValues)
    }

    @Test
    fun setValues() {
        // Arrange
        val expected: Set<String> = setOf("AA:BB", "11:22", "33:44")
        val values: Set<String> = setOf("", "AA:BB", "", "11:22", "  ", "33:44", "")
        // Act
        fixture.selections = values
        // Assert
        assertThat(fixture.selections).isEqualTo(expected)
    }

    @Test
    fun text() {
        // Arrange
        val fixture = MACAdapter(setOf("", " ", "00:0C:41", " AA:BB:CC "))
        // Act
        val actual = fixture.text()
        // Assert
        assertThat(actual).isEqualTo("00:0C:41 AA:BB:CC")
    }

    @Test
    fun textSetsSelections() {
        // Act
        fixture.text(" 00:0C:41   AA:BB:CC ")
        // Assert
        assertThat(fixture.selections).containsExactly("00:0C:41", "AA:BB:CC")
    }

    @Test
    fun textWithBlankClearsSelections() {
        // Act
        fixture.text("   ")
        // Assert
        assertThat(fixture.selections).isEmpty()
    }
}
