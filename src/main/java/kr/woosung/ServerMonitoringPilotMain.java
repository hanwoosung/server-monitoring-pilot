package kr.woosung;

import kr.woosung.common.service.Services;
import kr.woosung.common.ws.WebSocketClientService;
import kr.woosung.system.SystemStatusService;

public class ServerMonitoringPilotMain {
    public static void main(String[] args) {
//        int port = 29987;
//        InetSocketAddress addr = new InetSocketAddress("0.0.0.0", port);

        //   HttpServer server = HttpServer.create(addr, 0);

        //  registerControllers(server);

        //  server.setExecutor(null);


        initialize();

        WebSocketClientService agentService = new WebSocketClientService();
        agentService.start();

        Services.startAll();
        //server.start();

        System.out.println("모니터링 서버 시작!!!!!!!!");

        while (Services.isRunning()) {
            try {
                Thread.sleep(250);
            } catch (InterruptedException ignored) {
            }
        }

        Services.disposeAll();
    }
    public static SystemStatusService statusService = new SystemStatusService();

    private static void initialize() {
        kr.woosung.command.implements_.CommandRepositoryImplements.initialze();



    }
//
//    private static void registerControllers(HttpServer server) {
//        server.createContext("/status", new StatusController());
//        server.createContext("/command", new CommandController());
//    }
}
