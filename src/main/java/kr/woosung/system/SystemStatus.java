package kr.woosung.system;

import lombok.Getter;

import java.util.Date;

@Getter
public class SystemStatus {
    final public static SystemStatus empty = new SystemStatus(0,0,0);
    private String alive;
    private double cpuLoadPercent;
    private long totalMemoryMB;
    private long usedMemoryMB;
    private long captureTime = System.currentTimeMillis();

    public SystemStatus(double cpuLoadPercent, long totalMemoryMB, long usedMemoryMB) {
        this.alive = "서버 가동 중";
        this.cpuLoadPercent = cpuLoadPercent;
        this.totalMemoryMB = totalMemoryMB;
        this.usedMemoryMB = usedMemoryMB;
    }


    public static String statusToJson(SystemStatus status) {
        StringBuilder json = new StringBuilder();
        long total = status.getTotalMemoryMB();
        long used = status.getUsedMemoryMB();
        double memPercent = Math.round(((double) used / total) * 10000.0) / 100.0;

        json.append("{\n");
        json.append("  \"alive\": \"").append(status.alive).append("\",\n");
        json.append("  \"captureTime\": \"").append(new Date(status.captureTime)).append("\",\n");
        json.append("  \"cpu\": \"CPU 사용량: ").append(status.getCpuLoadPercent()).append("%\",\n");
        json.append("  \"memory\": \"메모리 사용량: ").append(memPercent)
                .append("% (").append(used).append("MB / ").append(total).append("MB)\"\n");
        json.append("}");

        return json.toString();
    }
}