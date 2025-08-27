package controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import kr.woosung.system.SystemStatus;
import kr.woosung.system.SystemStatusService;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

@Deprecated
public class StatusController implements HttpHandler {

    private final SystemStatusService statusService;

    public StatusController() {
        this.statusService = new SystemStatusService();
    }

    @Override
    public void handle(HttpExchange exchange) {

        try (OutputStream os = exchange.getResponseBody()) {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            SystemStatus status = statusService.getStatus();
            String json = SystemStatus.statusToJson(status);

            byte[] responseBytes = json.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(200, responseBytes.length);
            os.write(responseBytes);

        } catch (IOException e) {
            System.out.println("[StatusController.handle] Error: " + e.getMessage());
        }
    }
}
