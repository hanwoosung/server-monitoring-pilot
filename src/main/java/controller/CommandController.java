package controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.*;
import java.nio.charset.StandardCharsets;

@Deprecated
public class CommandController implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) {

        try (OutputStream os = exchange.getResponseBody()) {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            InputStream is = exchange.getRequestBody();
            String command = new String(is.readAllBytes(), StandardCharsets.UTF_8).trim();

            String result = _executeCommand(command);

            byte[] responseBytes = result.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
            exchange.sendResponseHeaders(200, responseBytes.length);

            os.write(responseBytes);
        } catch (IOException e) {
            System.out.println("[CommandController.handle 에러]: " + e.getMessage());
        }
    }

    private String _executeCommand(String command) {
        try {
            Process proc = Runtime.getRuntime().exec(
                    new String[]{"/bin/sh", "-c", command}
            );

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8)
            );

            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            proc.waitFor();
            return "[명령어 실행 완료]\n" + output;

        } catch (Exception e) {
            return "[실행 실패]\n" + e.getMessage();
        }
    }

}
