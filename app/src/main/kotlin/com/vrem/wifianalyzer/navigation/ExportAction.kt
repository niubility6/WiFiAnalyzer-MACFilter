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

import android.app.Activity
import com.vrem.wifianalyzer.MainContext
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.export.ExportRequest
import com.vrem.wifianalyzer.ui.MessageRequest
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.scanner.ScannerService

class ExportAction(
    private val exportRequest: () -> ExportRequest = { MainContext.INSTANCE.exportRequest },
    private val scannerService: () -> ScannerService = MainContext.INSTANCE::scannerService,
    private val messageRequest: () -> MessageRequest = MainContext.INSTANCE::messageRequest,
) {
    fun activate(activity: Activity) {
        val wiFiDetails: List<WiFiDetail> = scannerService().wiFiData().value.wiFiDetails
        if (wiFiDetails.isEmpty()) {
            messageRequest().show(activity.getString(R.string.no_data))
            return
        }
        exportRequest().show(activity)
    }
}
