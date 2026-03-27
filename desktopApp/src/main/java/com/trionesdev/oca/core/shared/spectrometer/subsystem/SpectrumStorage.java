package com.trionesdev.oca.core.shared.spectrometer.subsystem;

import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class SpectrumStorage {
    public static final String EXPORT_FILE_HEADER_TXT = "DATATYPE\t IR Spectrum\nXYUNITS\t Wavenumber;Energy\nDECIMALSYMBOL\t .\n";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");
    public static final String INST_SPC_START = "Inst. Spc Start";

    public String saveToTxt(float[] data, Map<String, String> meta,
                            double laserFreq, double startWave, double stopWave, String dirPath) throws IOException {

        File dir = new File(dirPath);
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("无法创建目录: " + dirPath);

        String filePath = dirPath + (dirPath.endsWith("/") || dirPath.endsWith("\\") ? "" : File.separator)
                + "Sample_" + LocalDateTime.now().format(FORMATTER) + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(EXPORT_FILE_HEADER_TXT);

            // 1. 获取硬件偏移量
            int spcStart = 0;
            if (meta != null && meta.containsKey(INST_SPC_START)) {
                Matcher m = Pattern.compile("(-?\\d+)").matcher(meta.get(INST_SPC_START));
                if (m.find()) spcStart = Integer.parseInt(m.group(1));
            }

            // 2. 计算物理真实步长
            double realStepWave = laserFreq / data.length;

            // 3. 物理索引对齐算法 (包含边界包围点)
            int indexStart = (int) Math.floor(startWave / realStepWave) - spcStart;
            int indexStop = (int) Math.ceil(stopWave / realStepWave) - spcStart;

            indexStart = Math.max(0, indexStart);
            indexStop = Math.min(data.length - 1, indexStop);

            // 4. 按确定的绝对索引直接输出
            for (int i = indexStart; i <= indexStop; i++) {
                double currentWavenumber = (spcStart + i) * realStepWave;
                writer.write(String.format(Locale.US, "%.4f\t %.4f\n", currentWavenumber, data[i]));
            }

            // 5. 追加状态信息
            if (meta != null && !meta.isEmpty()) {
                for (Map.Entry<String, String> entry : meta.entrySet()) {
                    writer.write(entry.getKey() + "=" + entry.getValue() + "\n");
                }
            }
        }
        return filePath;
    }
}
