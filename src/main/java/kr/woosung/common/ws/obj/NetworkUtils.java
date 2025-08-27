package kr.woosung.common.ws.obj;

import java.net.NetworkInterface;
import java.util.Enumeration;

public final class NetworkUtils {

    private NetworkUtils() {

    }
    //맥 어드레스 추출
    public static String getPrimaryMac() {
        try {
            Enumeration<NetworkInterface> nics = NetworkInterface.getNetworkInterfaces();
            while (nics.hasMoreElements()) {
                NetworkInterface nic = nics.nextElement();
                if (!nic.isUp() || nic.isLoopback() || nic.isVirtual()) continue;
                byte[] mac = nic.getHardwareAddress();
                if (mac == null || mac.length == 0) continue;
                StringBuilder sb = new StringBuilder();
                for (byte b : mac) sb.append(String.format("%02X:", b));
                if (sb.length() > 0) sb.setLength(sb.length() - 1);
                return sb.toString();
            }
        } catch (Exception ignored) {
            System.out.println("맥 어드레스 추출 에러 뜸 !!!!!!!!!!!!");
        }
        return null;
    }
}
