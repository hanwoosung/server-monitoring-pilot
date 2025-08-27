package kr.woosung.common.ws.obj;

import java.util.Map;
import java.util.function.Consumer;

import static kr.woosung.common.ws.obj.StompUtils.buildFrame;

public final class StompSender {
    private final Consumer<String> transport;

    public StompSender(Consumer<String> transport) {
        this.transport = transport;
    }

    public void connect(String host) {
        transport.accept(buildFrame("CONNECT", Map.of(
                "accept-version", "1.2",
                "host", host
        ), null));
    }

    public void subscribe(String id, String destinationEscaped) {
        transport.accept(buildFrame("SUBSCRIBE", Map.of(
                "id", id,
                "destination", destinationEscaped
        ), null));
    }

    public void sendJson(String destination, String jsonBody) {
        transport.accept(buildFrame("SEND", Map.of(
                "destination", destination,
                "content-type", "application/json;charset=UTF-8"
        ), jsonBody));
    }
}
