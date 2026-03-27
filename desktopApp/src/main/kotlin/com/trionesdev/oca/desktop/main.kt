package com.trionesdev.oca.desktop

import androidx.compose.material.MaterialTheme
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.trionesdev.oca.core.shared.spectrometer.config.SpectrometerProperties
import com.trionesdev.oca.core.shared.spectrometer.facade.SpectrometerFacade
import com.trionesdev.oca.core.shared.spectrometer.subsystem.MetadataParser
import com.trionesdev.oca.core.shared.spectrometer.subsystem.SpectrometerDriver
import com.trionesdev.oca.core.shared.spectrometer.subsystem.SpectrumStorage
import com.trionesdev.oca.shared.ui.DashboardScreen

fun main() = application {
    // 1. 手动注入 Java 组件 (脱离 Spring 容器快速启动)
    val props = SpectrometerProperties().apply {
        serverIp = "192.168.1.104"
        tcpPort = 8080
        udpPort = 8081
        boardName = "Spectro-X1000"
        laserFreq = 15798.0
        savePath = "./spectra_data"
        params.resolution = 16
        params.numScans = 10
        params.startWave = 3750f
        params.stopWave = 10000f
    }

    val driver = SpectrometerDriver(props)
    val parser = MetadataParser()
    val storage = SpectrumStorage()
    val facade = SpectrometerFacade(props, driver, parser, storage)

    val viewModel = SpectrometerViewModel(facade, props)

    // 2. 启动 UI
    val windowState = rememberWindowState(size = DpSize(1280.dp, 800.dp))

    Window(
        onCloseRequest = {
            facade.shutdown() // 关闭��断开 TCP
            exitApplication()
        },
        title = "SpectroTech Precision",
        state = windowState
    ) {
        MaterialTheme {
            DashboardScreen(
                state = viewModel.state,
                onIpChange = viewModel::updateIp,
                onResolutionChange = viewModel::updateResolution,
                onScansChange = viewModel::updateScans,
                onConnect = viewModel::connectDevice,
                onStartAcquisition = viewModel::startAcquisition,
                onFetchLiveData = viewModel::fetchLiveData
            )
        }
    }
}

