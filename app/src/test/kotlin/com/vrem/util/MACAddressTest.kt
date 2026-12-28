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
package com.vrem.util

import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class MACAddressTest {
    @Test
    fun normalizeMACRemovesSeparators() {
        // Act
        val actual = "00:0c:41:aa:bb:cc".normalizeMAC()
        // Assert
        assertThat(actual).isEqualTo("000C41AABBCC")
    }

    @Test
    fun normalizeMACRemovesDashesAndDots() {
        // Act
        val actual = "00-0c-41-aa-bb-cc".normalizeMAC()
        // Assert
        assertThat(actual).isEqualTo("000C41AABBCC")
    }

    @Test
    fun normalizeMACIgnoresNonHexCharacters() {
        // Act
        val actual = "zz00:0c:41".normalizeMAC()
        // Assert
        assertThat(actual).isEqualTo("000C41")
    }

    @Test
    fun matchesMACIgnoresCaseAndSeparators() {
        // Act
        val actual = "00:0C:41:AA:BB:CC".matchesMAC("aa:bb")
        // Assert
        assertThat(actual).isTrue
    }

    @Test
    fun matchesMACWithCompactInput() {
        // Act
        val actual = "00:0C:41:AA:BB:CC".matchesMAC("aabb")
        // Assert
        assertThat(actual).isTrue
    }

    @Test
    fun matchesMACWithFullAddress() {
        // Act
        val actual = "00:0C:41:AA:BB:CC".matchesMAC("00:0c:41:aa:bb:cc")
        // Assert
        assertThat(actual).isTrue
    }

    @Test
    fun matchesMACWithDifferentAddress() {
        // Act
        val actual = "00:0C:41:AA:BB:CC".matchesMAC("11:22")
        // Assert
        assertThat(actual).isFalse
    }

    @Test
    fun matchesMACWithEmptyCandidate() {
        // Act
        val actual = "00:0C:41:AA:BB:CC".matchesMAC("")
        // Assert
        assertThat(actual).isFalse
    }

    @Test
    fun matchesMACWithOnlySeparatorsCandidate() {
        // Act
        val actual = "00:0C:41:AA:BB:CC".matchesMAC("::--")
        // Assert
        assertThat(actual).isFalse
    }

    @Test
    fun matchesMACWithEmptyReceiver() {
        // Act
        val actual = "".matchesMAC("00:0c:41")
        // Assert
        assertThat(actual).isFalse
    }
}
