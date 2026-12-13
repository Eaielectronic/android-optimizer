package fr.eaielectronic.nativeglengine;

public record MemoryReport(
    long gpuBudgetBytes,

    long gpuUsageBytes,

    float gpuPressure,

    long sysAvailableMB,

    int tempCelsius,

    boolean thermalThrottling
) {
    public long gpuUsageMB() { return gpuUsageBytes / (1024 * 1024); }

    public long gpuBudgetMB() { return gpuBudgetBytes / (1024 * 1024); }

    public boolean isNative() { return sysAvailableMB >= 0; }

    public int gpuPressurePercent() { return (int) (gpuPressure * 100); }
}
