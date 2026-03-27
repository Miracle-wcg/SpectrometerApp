package com.trionesdev.oca.desktop

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.trionesdev.oca.core.shared.spectrometer.config.SpectrometerProperties
import com.trionesdev.oca.core.shared.spectrometer.facade.SpectrometerFacade
import com.trionesdev.oca.shared.ui.DashboardState
import kotlinx.coroutines.*

class SpectrometerViewModel(
    private val facade: SpectrometerFacade,
    private val properties: SpectrometerProperties
) {
    private val viewModelScope = CoroutineScope(Dispatchers.Default)

    // 持有 UI State
    var state by mutableStateOf(
        DashboardState(
            ipAddress = properties.serverIp ?: "192.168.1.104",
            resolution = properties.params.resolution,
            numScans = properties.params.numScans
        )
    )
        private set

    fun updateIp(ip: String) {
        state = state.copy(ipAddress = ip)
    }

    fun updateResolution(res: Short) {
        properties.params.resolution = res
        state = state.copy(resolution = res)
    }

    fun updateScans(scans: Int) {
        properties.params.numScans = scans
        state = state.copy(numScans = scans)
    }

    fun connectDevice() {
        viewModelScope.launch {
            properties.serverIp = state.ipAddress
            val connected = facade.startSystem()
            state = state.copy(isConnected = connected)
        }
    }

    fun startAcquisition() {
        if (state.isAcquiring) return
        state = state.copy(isAcquiring = true, progress = 0f)

        viewModelScope.launch {
            val progressJob = launch {
                var p = 0f
                while (p < 0.9f) {
                    delay(500)
                    p += 0.1f
                    state = state.copy(progress = p)
                }
            }

            // 调用 Java SDK 正式采集
            val result = facade.collectAveragedFrameAndSave()
            progressJob.cancel()

            if (result != null && result.isSuccess) {
                state = state.copy(progress = 1f, spectrumData = result.data)
            }
            state = state.copy(isAcquiring = false)
        }
    }

    fun fetchLiveData() {
        viewModelScope.launch {
            // 调用 Java SDK 实时预览单帧
            val result = facade.collectSingleFrameAndSave()
            if (result != null && result.isSuccess) {
                state = state.copy(spectrumData = result.data)
            }
        }
    }
}