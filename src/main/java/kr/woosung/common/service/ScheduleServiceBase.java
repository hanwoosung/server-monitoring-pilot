package kr.woosung.common.service;

import java.util.ArrayList;

public class ScheduleServiceBase extends ServiceBase {
    private boolean isLive = true;
    private ArrayList<Thread> threads = new ArrayList<>();

    protected void runSchedule(String tag, Runnable runnable, int interval, boolean loop) {
        Thread newThread = new Thread(new Runnable() {

            @Override
            public void run() {
                boolean _isThreadLive = true;
                log("스케줄 생성 [" + tag + "]");
                try {
                    while (_isThreadLive) {
                        log("스케줄 대기중 [" + tag + "]");
                        Thread.sleep(interval);
                        log("스케줄 동작 시작 [" + tag + "]");
                        try {
                            runnable.run();
                        } catch (Exception ignored1) {
                            Thread.sleep(10000);
                        }
                        log("스케줄 동작 끝 [" + tag + "]");
                        _isThreadLive = isLive && loop;
                    }
                } catch (Exception ignored2) {

                }
                log("스케줄 만료 [" + tag + "]");
            }
        });
        synchronized (threads) {
            threads.add(newThread);
        }
        newThread.start();
    }


    @Override
    protected void onDispose() {
        isLive = false;
        ArrayList<Thread> temp;
        synchronized (threads) {
            temp = new ArrayList<>(threads);
        }
        threads.clear();
        for (Thread thread : temp) {
            try {
                thread.interrupt();
            } catch (Exception e) {

            }
        }
    }
}
