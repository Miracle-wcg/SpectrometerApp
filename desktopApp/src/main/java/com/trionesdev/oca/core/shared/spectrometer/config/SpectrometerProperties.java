package com.trionesdev.oca.core.shared.spectrometer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "spectrometer")
public class SpectrometerProperties {
    private String serverIp;
    private int tcpPort;
    private int udpPort;
    private String boardName;
    private double laserFreq;
    private String savePath;

    private AutoCollect autoCollect = new AutoCollect();
    private HealthCheck healthCheck = new HealthCheck();
    private Params params = new Params();

    @Data
    public static class AutoCollect {
        private boolean enabled;
        private long intervalMs;
        private long timeoutMs;
    }

    @Data
    public static class HealthCheck {
        private boolean enabled;
        private long intervalMs;
    }

    @Data
    public static class Params {
        private short resolution;
        private short firstGain;
        private short secondGain;
        private float startWave;
        private float stopWave;
        private double stepWave;
        private int numScans = 10;   // 单次正式测量的累加扫描次数
        private int numRuns = 1;     // 动力学测量组数(普通测量为 1)
    }
}
