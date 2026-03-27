package com.trionesdev.oca.shared.ui

/**
 * 仪表盘 UI 的纯状态数据类 (Data Class)
 * 负责在 ViewModel (桌面端) 和 Compose UI (共享端) 之间传递状态
 */
data class DashboardState(
    // 网络与连接
    val ipAddress: String = "192.168.1.104",
    val isConnected: Boolean = false,

    // 采集与进度
    val isAcquiring: Boolean = false,
    val progress: Float = 0f,

    // 光谱数据 (图表渲染用)
    val spectrumData: FloatArray = floatArrayOf(),

    // 硬件健康状态
    val irSourceStable: Boolean = true,
    val housingTemp: Float = 42.8f,

    // 用户可调节的采集参数
    val resolution: Short = 16,
    val numScans: Int = 10,
    val measurements: Int = 1,
    val startWavenumber: Float = 3750f,
    val stopWavenumber: Float = 10000f,
    val detectorGain: Float = 671.41f
) {
    // 自动重写 equals 和 hashCode，以支持 Compose 的重组 (Recomposition) 优化
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as DashboardState

        if (ipAddress != other.ipAddress) return false
        if (isConnected != other.isConnected) return false
        if (isAcquiring != other.isAcquiring) return false
        if (progress != other.progress) return false
        if (!spectrumData.contentEquals(other.spectrumData)) return false
        if (irSourceStable != other.irSourceStable) return false
        if (housingTemp != other.housingTemp) return false
        if (resolution != other.resolution) return false
        if (numScans != other.numScans) return false

        return true
    }

    override fun hashCode(): Int {
        var result = ipAddress.hashCode()
        result = 31 * result + isConnected.hashCode()
        result = 31 * result + isAcquiring.hashCode()
        result = 31 * result + progress.hashCode()
        result = 31 * result + spectrumData.contentHashCode()
        result = 31 * result + irSourceStable.hashCode()
        result = 31 * result + housingTemp.hashCode()
        result = 31 * result + resolution
        result = 31 * result + numScans
        return result
    }
}