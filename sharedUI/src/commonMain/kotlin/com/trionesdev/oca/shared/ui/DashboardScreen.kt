package com.trionesdev.oca.shared.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val BgColor = Color(0xFFF4F6F8)
val PanelColor = Color(0xFFFFFFFF)
val PrimaryBlue = Color(0xFF1D4ED8)

@Composable
fun DashboardScreen(
    state: DashboardState,
    onIpChange: (String) -> Unit,
    onResolutionChange: (Short) -> Unit,
    onScansChange: (Int) -> Unit,
    onConnect: () -> Unit,
    onStartAcquisition: () -> Unit,
    onFetchLiveData: () -> Unit
) {
    Row(modifier = Modifier.fillMaxSize().background(BgColor)) {
        // 左侧控制栏
        Column(modifier = Modifier.width(320.dp).fillMaxHeight().background(PanelColor).border(1.dp, Color(0xFFE5E7EB)).padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.ipAddress, onValueChange = onIpChange,
                    label = { Text("IP ADDRESS") }, modifier = Modifier.weight(1f), singleLine = true
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onConnect,
                    colors = ButtonDefaults.buttonColors(backgroundColor = if (state.isConnected) Color(0xFF10B981) else PrimaryBlue)
                ) { Text(if (state.isConnected) "Identify" else "Connect", color = Color.White) }
            }
            Spacer(Modifier.height(30.dp))
            Text("Parameters", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = state.resolution.toString(), onValueChange = { it.toShortOrNull()?.let(onResolutionChange) },
                label = { Text("Resolution") }, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.numScans.toString(), onValueChange = { it.toIntOrNull()?.let(onScansChange) },
                label = { Text("Scans") }, modifier = Modifier.fillMaxWidth()
            )
        }

        // 右侧主区
        Column(modifier = Modifier.weight(1f).fillMaxHeight().padding(20.dp)) {
            // 状态卡片
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                StatusCard("IR SOURCE", if(state.irSourceStable) "STABLE" else "ERROR", state.irSourceStable, Modifier.weight(1f))
                StatusCard("HOUSING TEMP", "${state.housingTemp} °C", true, Modifier.weight(1f))
                StatusCard("POWER", "OPTIMAL", true, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(20.dp))

            // 图表区
            Box(modifier = Modifier.weight(1f).fillMaxWidth().background(PanelColor, RoundedCornerShape(8.dp)).padding(16.dp)) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Spectral Analysis", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Button(onClick = onFetchLiveData) { Text("Live Data", color = Color.White) }
                    }
                    Spacer(Modifier.height(16.dp))
                    SpectrumChart(data = state.spectrumData, modifier = Modifier.fillMaxSize())
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            // 底部控制
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().height(80.dp).background(PanelColor, RoundedCornerShape(8.dp)).padding(horizontal = 20.dp)) {
                Button(onClick = onStartAcquisition, enabled = !state.isAcquiring, modifier = Modifier.width(140.dp).height(48.dp), colors = ButtonDefaults.buttonColors(backgroundColor = PrimaryBlue)) {
                    Text("▶ START", fontSize = 16.sp, color = Color.White)
                }
                Spacer(Modifier.width(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (state.isAcquiring) "ACQUISITION PROGRESS: RUNNING" else "READY", fontSize = 12.sp, color = Color.Gray)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(progress = state.progress, modifier = Modifier.fillMaxWidth().height(8.dp), color = PrimaryBlue)
                }
            }
        }
    }
}

@Composable
fun StatusCard(title: String, value: String, isOk: Boolean, modifier: Modifier = Modifier) {
    Card(modifier = modifier.height(80.dp), elevation = 0.dp, border = BorderStroke(1.dp, Color(0xFFE5E7EB))) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.Center) {
            Text(title, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if(isOk) PrimaryBlue else Color.Red)
        }
    }
}

@Composable
fun SpectrumChart(data: FloatArray, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        if (data.isEmpty()) return@Canvas
        val maxVal = data.maxOrNull() ?: 1f
        val minVal = data.minOrNull() ?: 0f
        val range = if (maxVal - minVal == 0f) 1f else maxVal - minVal

        val path = Path()
        val stepX = size.width / (data.size - 1)
        for (i in data.indices) {
            val x = i * stepX
            val y = size.height - ((data[i] - minVal) / range * size.height)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path = path, color = PrimaryBlue, style = Stroke(width = 2.dp.toPx()))
    }
}