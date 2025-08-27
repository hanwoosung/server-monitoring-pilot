package kr.woosung.common.ws.obj;

public enum StompDest {
    // 호스트
    HOST("localhost"),

    // 앤드포인트
    APP_REGISTER("/app/agent/register"), //등록
    APP_STATUS("/app/agent-status"),  //서버상태보기
    APP_COMMAND_RESULT("/app/agent-command-result"), //커맨드

    // Topic prefixes (뒤에 agentId 붙음) 응답받는놈
    TOPIC_STATUS_PREFIX("/topic/status-req.mac."),
    TOPIC_CMD_PREFIX("/topic/cmd-req.mac.");

    private final String value;

    StompDest(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }
}
