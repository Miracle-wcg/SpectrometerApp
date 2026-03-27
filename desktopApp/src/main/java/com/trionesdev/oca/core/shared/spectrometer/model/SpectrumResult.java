package com.trionesdev.oca.core.shared.spectrometer.model;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class SpectrumResult {
    private boolean success;
    private String message;
    private float[] data;
    private Map<String, String> metadata;
    private LocalDateTime timestamp;
    private String savedFilePath;
}
