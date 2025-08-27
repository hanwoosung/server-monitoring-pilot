package kr.woosung.common.service;

public abstract class ServiceBase {
    final public void start() {
        try {
            onStart();
        } catch (Exception e) {

        }

    }

    public void log(String message) {
      // System.out.println(message);
    }

    protected void onStart() {
    }

    final public void dispose() {
        try {
            onDispose();
        } catch (Exception e) {

        }
    }

    protected void onDispose() {
    }
}
