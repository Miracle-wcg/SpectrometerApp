package com.trionesdev.oca.core.shared.spectrometer.subsystem;


import com.trionesdev.oca.core.shared.spectrometer.config.SpectrometerProperties;
import com.trionesdev.oca.core.shared.spectrometer.driver.AcquisitionDriverClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
@Component
public class SpectrometerDriver {

    private final SpectrometerProperties props;
    private AcquisitionDriverClient client;
    private final ReentrantLock lock = new ReentrantLock();
    private volatile boolean connected = false;

    // --- 数据源区分 ---
    public static final int SOURCE_FIFO = 0;    // 累加平均后的最终数据
    public static final int SOURCE_CURRENT = 1; // 实时抓取的单帧预览数据

    public SpectrometerDriver(SpectrometerProperties props) {
        this.props = props;
    }

    public boolean connectAndInit() {
        lock.lock();
        try {
            if (client == null) {
                client = new AcquisitionDriverClient(props.getServerIp(), props.getTcpPort());
                if (client.open()) {
                    log.error("无法建立与光谱仪服务器的 TCP 连接 [{}:{}]", props.getServerIp(), props.getTcpPort());
                    return false;
                }
            }

            // 安全释放机制
            try {
                log.info("正在发送安全 Close 指令以释放可能存在的旧连接...");
                client.closeBoard();
                Thread.sleep(200);
            } catch (Exception ignored) {
            }

            log.info("正在发送 Open 指令初始化光谱仪板卡: {}", props.getBoardName());
            AcquisitionDriverClient.BoardInformation boardInfo = client.openBoard(
                    props.getBoardName(), props.getLaserFreq(), 0, 5000, props.getUdpPort());

            if (boardInfo == null) {
                log.error("硬件 OpenBoard 指令执行失败 (返回为 null)");
                connected = false;
                return false;
            }

            log.info("光谱仪硬件初始化成功! 固件版本: {}", boardInfo.acquisitionDriverVersion);
            connected = true;
            return true;
        } catch (Exception e) {
            log.error("驱动层连接异常: {}", e.getMessage());
            connected = false;
            return false;
        } finally {
            lock.unlock();
        }
    }

    public void configure(short res, short gain1, short gain2, float startW, float stopW) throws IOException {
        lock.lock();
        try {
            if (!connected) throw new IOException("设备未连接");
            client.setResolution(res);
            client.setGainValues(gain1, gain2);
            client.setDataType((byte) 1, (byte) 0, startW, stopW);
            if (client.startAlign() != AcquisitionDriverClient.STATE_SUCCESS) {
                throw new IOException("启动连续采集模式失败");
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * 下发启动累加扫描指令
     */
    public void startCoaddition(int scans, int runs) throws IOException {
        lock.lock();
        try {
            if (!connected) throw new IOException("设备未连接");
            // 指令参数: Command(1=Start), Runs, Scans, DisplayFactor(1), ResultFlag(1), DelayBefore, DelayBetween
            int state = client.setCoadditionCommand((short) 1, runs, scans, 1, (short) 1, 0.0f, 0.0f);
            if (state != AcquisitionDriverClient.STATE_SUCCESS) {
                throw new IOException("设置累加指令失败，硬件返回代码: " + state);
            }
        } finally {
            lock.unlock();
        }
    }

    public ByteBuffer fetchControlStatus() throws IOException {
        lock.lock();
        try {
            return connected ? client.getControlStatus() : null;
        } finally {
            lock.unlock();
        }
    }

    public ByteBuffer fetchStatusDefinition() throws IOException {
        lock.lock();
        try {
            return connected ? client.getStatusDefinition() : null;
        } finally {
            lock.unlock();
        }
    }

    public ByteBuffer fetchCurrentStatus() throws IOException {
        lock.lock();
        try {
            return connected ? client.getStatus((byte) 0) : null;
        } finally {
            lock.unlock();
        }
    }

    public ByteBuffer fetchHealthStatusDefinition() throws IOException {
        lock.lock();
        try {
            return connected ? client.acqGetHealthMonitoringStatusDefinition() : null;
        } finally {
            lock.unlock();
        }
    }

    public ByteBuffer fetchHealthStatus() throws IOException {
        lock.lock();
        try {
            return connected ? client.getHealthMonitoringStatus() : null;
        } finally {
            lock.unlock();
        }
    }

    /**
     * 提取数据时必须指定来源 (source: 0=FIFO, 1=Current)
     */
    public float[] fetchRawData(int source, int nPts, long timeoutMs) throws IOException, InterruptedException {
        lock.lock();
        try {
            if (!connected) throw new IOException("设备未连接");
            float[] data = new float[nPts];
            long startTime = System.currentTimeMillis();
            int state = client.getData(source, nPts, data);

            while (state != AcquisitionDriverClient.STATE_SUCCESS) {
                if (System.currentTimeMillis() - startTime > timeoutMs) {
                    throw new IOException("读取光谱数据超时");
                }
                Thread.sleep(20);
                state = client.getData(source, nPts, data);
            }
            return data;
        } finally {
            lock.unlock();
        }
    }

    public void disconnect() {
        lock.lock();
        try {
            if (client != null) {
                try {
                    client.stopAcqusition();
                } catch (Exception ignored) {
                }
                try {
                    client.closeBoard();
                } catch (Exception ignored) {
                }
                try {
                    client.close();
                } catch (Exception ignored) {
                }
            }
            connected = false;
        } finally {
            client = null;
            lock.unlock();
        }
    }

    public boolean isConnected() {
        return connected;
    }
}
