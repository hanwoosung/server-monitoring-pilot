package kr.woosung.common.service;

import java.util.ArrayList;

public class Services {

    private static boolean _isRunning = true;
    private static ArrayList<ServiceBase> serviceList = new ArrayList<>();

    public static void registService(ServiceBase service) {
        synchronized (serviceList) {
            serviceList.add(service);
        }
    }

    public static void stop(){
        _isRunning = false;
    }
    public static void startAll() {
        ArrayList<ServiceBase> tempList = new ArrayList<>();
        synchronized (serviceList) {
            tempList.addAll(serviceList);
        }
        for (ServiceBase service : tempList) {
            service.start();
        }
        tempList.clear();
    }
    public static void disposeAll() {
        ArrayList<ServiceBase> tempList = new ArrayList<>();
        synchronized (serviceList) {
            tempList.addAll(serviceList);
            serviceList.clear();
        }
        for (ServiceBase service : tempList) {
            service.dispose();
        }
        tempList.clear();
    }

    public static boolean isRunning() {
        return _isRunning;
    }
}
