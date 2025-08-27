package kr.woosung.common.ws;

import kr.woosung.ServerMonitoringPilotMain;
import kr.woosung.command.base.CommandHandler;
import kr.woosung.command.base.CommandRepository;
import kr.woosung.common.ws.obj.CommandUtils;
import kr.woosung.common.ws.obj.StompDest;
import kr.woosung.common.ws.obj.StompSender;
import kr.woosung.system.SystemStatus;
import kr.woosung.system.SystemStatusService;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

import static java.awt.SystemColor.text;
import static kr.woosung.common.ws.obj.NetworkUtils.getPrimaryMac;
import static kr.woosung.common.ws.obj.StompUtils.*;

public class WebSocketClient extends org.java_websocket.client.WebSocketClient {

//    private SystemStatusService statusService = new SystemStatusService();


    private String agentId = getPrimaryMac();
    private StompSender sender = new StompSender(this::send);
//    private StompSender sender = new StompSender(new Consumer<String>() {
//        @Override
//        public void accept(String msg) {
//            send(msg);
//        }
//    });

    private String _statusTopicRaw() {
        return StompDest.TOPIC_STATUS_PREFIX.value() + agentId;
    }

    private String _cmdTopicRaw() {
        return StompDest.TOPIC_CMD_PREFIX.value() + agentId;
    }

    public WebSocketClient(URI serverUri) {
        super(serverUri);
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        System.out.println("[WS] 연결됨");
        sender.connect(StompDest.HOST.value());
    }

    @Override
    public void onMessage(String message) {
        System.out.println("[WS] 수신:\n" + message);

        String statusTopicEsc = escape(_statusTopicRaw());
        String cmdTopicEsc = escape(_cmdTopicRaw());

        if (message.startsWith("CONNECTED")) {
            sender.subscribe("sub-status", statusTopicEsc);
            sender.subscribe("sub-command", cmdTopicEsc);

            String regJson = "{\"agentId\":\"" + agentId + "\"}";
            sender.sendJson(StompDest.APP_REGISTER.value(), regJson);
            return;
        }

        if (message.startsWith("MESSAGE")) {
            String dest = unescape(getHeader(message, "destination"));
            String body = getBody(message).trim();

            if (_statusTopicRaw().equals(dest)) {
                handleStatusRequest(body);
            } else if (_cmdTopicRaw().equals(dest)) {
                handleCommandRequest(body);
            }
        }
    }

    // status 처리
    private void handleStatusRequest(String body) {
        String requestId = extractRequestId(body);
        sendStatus(requestId);
    }

    private void sendStatus(String requestId) {
        try {
            SystemStatus status = ServerMonitoringPilotMain.statusService.getStatus();
            String statusJson = SystemStatus.statusToJson(status);

            String payload;
            if (requestId == null) {
                payload = statusJson;
            } else {
                payload = "{\"requestId\":\"" + requestId + "\",\"status\":" + statusJson + "}";
            }

            sender.sendJson(StompDest.APP_STATUS.value(), payload);
            System.out.println("[WS] 상태 전송 완료");
        } catch (Exception e) {
            System.out.println("[WS] 상태 전송 실패: " + e.getMessage());
        }
    }

    private void handleCommandRequest(String body) {
        String requestId = extractRequestId(body);
//        String text = CommandUtils.extractText(body);

        String command = CommandUtils.extractBody("command",body);
        String[] parameters = CommandUtils.extractBodyArrayJackson("params",body);

        if (command == null || command.isBlank()) {
            sendCommandResult(requestId, "[오류] 요청에 'command'가 없습니다.");
            return;
        }

        // 블랙리스트 차단
        if (CommandUtils.isBlockedCommand(command)) {
            sendCommandResult(requestId, "[거부] 위험하거나 허용되지 않은 명령어입니다: " + text);
            return;
        }

        CommandHandler[] handlers = CommandRepository.getInstance().getRegisterCommandHandlers();

        for(CommandHandler handler: handlers){
            String thisCommandName=CommandRepository.getCommand(handler);
            if(thisCommandName.startsWith("!"))
                continue;

            if(command.equals(thisCommandName)){
                String out;
                StringBuilder sb = new StringBuilder();

                int index=0;

                if(parameters!=null && parameters.length>0) {
                    for (String param : parameters) {
                        if(sb.length()>0){
                            sb.append("\r\n");
                        }
                        sb.append("[echo] = [" + index++ + "]" + param);
                    }
                }

                CommandRepository.Result result=   handler.execute(command,parameters);


                if(result!=null) {
                    result.toString(sb);
                }

                if (sb.isEmpty()) {
                    out = "[확인] 출력이 없습니다.";
                } else {
                    out = sb.toString();
                }
                sendCommandResult(requestId, out);
                return;
            }
        }

        sendCommandResult(requestId, "[오류] 명령 실행 중 예외: 등록된 명령어가 아닙니다.(command='"+command+"')");
    }

    private void sendCommandResult(String requestId, String text) {
        String payload = "{"
                + "\"requestId\":" + CommandUtils.jsonString(requestId) + ","
                + "\"text\":" + CommandUtils.jsonString(text)
                + "}";
        sender.sendJson(StompDest.APP_COMMAND_RESULT.value(), payload);
        System.out.println("[WS] 커맨드 결과 전송 (requestId=" + requestId + ")" + "\n(command = " + text + ")");
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        System.out.println("[WS] 닫힘: " + reason + " (code=" + code + ", remote=" + remote + ")");
    }

    @Override
    public void onError(Exception ex) {
        System.out.println("[WS] 에러: " + (ex == null ? "null" : ex.getMessage()));
    }
}
