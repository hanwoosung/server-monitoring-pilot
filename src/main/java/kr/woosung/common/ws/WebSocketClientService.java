package kr.woosung.common.ws;

import java.net.URI;
import java.util.concurrent.TimeUnit;

public class WebSocketClientService {

    private volatile WebSocketClient client;

    public void start() {
        try {
            String relayUrl = System.getProperty("relayUrl", "ws://localhost:29101/ws-stomp");
            client = new WebSocketClient(new URI(relayUrl));
            boolean ok = client.connectBlocking(10, TimeUnit.SECONDS);
            if (ok) {
                System.out.println("[WS] 서버 연결 성공(초기): " + relayUrl);
            } else {
                System.out.println("[WS] 초기 연결 실패(타임아웃), 재시도 스레드에서 다시 시도");
            }
        } catch (Exception e) {
            System.out.println("[WS] 초기 연결 오류: " + e.getMessage());
        }

        //끊기면 5분마다 재접속 시도
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    try {
                        // 열려 있으면 1초씩 확인만
                        if (client != null && client.isOpen()) {
                            Thread.sleep(1000);
                            continue;
                        }

                        if (client != null) {
                            try {
                                client.closeBlocking();
                            }
                            catch (Exception ignore) {}
                            client = null;
                        }

                        String relayUrl = System.getProperty("relayUrl", "ws://localhost:29101/ws-stomp");
                        client = new WebSocketClient(new URI(relayUrl));
                        boolean ok = client.connectBlocking(10, TimeUnit.SECONDS);
                        if (ok) {
                            System.out.println("[WS] 서버 재연결 성공: " + relayUrl);
                        } else {
                            System.out.println("[WS] 재연결 실패(타임아웃), 5분 후 재시도");
                            Thread.sleep( 5*60*1000);
                        }
                    } catch (Exception e) {
                        System.out.println("[WS] 재연결 오류: " + e.getMessage());
                        try {
                            Thread.sleep(5*60*1000);
                        } catch (InterruptedException ignore) {
                        }
                    }
                }
            }
        }, "ws-client-loop").start();
    }
}
