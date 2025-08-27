package kr.woosung.system;

import kr.woosung.common.service.ScheduleServiceBase;
import kr.woosung.common.service.Services;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;

public class SystemStatusService extends ScheduleServiceBase {

    private final CentralProcessor cpu;
    private final GlobalMemory memory;

    public SystemStatusService() {
        SystemInfo systemInfo = new SystemInfo();
        HardwareAbstractionLayer hal = systemInfo.getHardware();
        this.cpu = hal.getProcessor();
        this.memory = hal.getMemory();
        Services.registService(this);
    }

    public SystemStatus getStatus() {
        return _currentStatus;
    }

    // 서버 상태 측정
    public SystemStatus getCurrentStatus() {
        double cpuLoad = measureCpuUsage();
        long totalMemoryMB = memory.getTotal() / 1024 / 1024;
        long usedMemoryMB = (memory.getTotal() - memory.getAvailable()) / 1024 / 1024;

        return new SystemStatus(cpuLoad, totalMemoryMB, usedMemoryMB);
    }

    private SystemStatus _currentStatus = SystemStatus.empty;

    public void captureSystemStatus() {
        _currentStatus = getCurrentStatus();
    }

    // CPU 사용률을 %로 반환
    private double measureCpuUsage() {
        long[] prevTicks = cpu.getSystemCpuLoadTicks();

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            System.out.println("CPU 사용률 측정 중 에러 발생" + e.getMessage());
        }

        double load = cpu.getSystemCpuLoadBetweenTicks(prevTicks);
        return Math.round(load * 10000.0) / 100.0;
    }

    @Override
    protected void onStart() {
        runSchedule(this.getClass().getName(), new Runnable() {
            public void run() {
                captureSystemStatus();
            }
        }, 5000, true);
    }

}
