package kr.woosung.common.ws.obj;

import java.util.Map;

public final class StompUtils {

    private StompUtils() {
    }

    // STOMP 1.2 헤더 이스케이프 
    public static String escape(String s) {
        if (s == null) return null;
        return s.replace("\\", "\\\\")
                .replace("\n", "\\n")
                .replace(":", "\\c");
    }

    // STOMP 1.2 헤더 언이스케이프 
    public static String unescape(String s) {
        if (s == null) return null;
        return s.replace("\\n", "\n")
                .replace("\\c", ":")
                .replace("\\\\", "\\");
    }

    // STOMP 프레임에서 특정 헤더 값 추출 
    public static String getHeader(String frame, String key) {
        int headEnd = frame.indexOf("\n\n");
        if (headEnd < 0) return null;
        int pos = 0;
        while (pos < headEnd) {
            int nl = frame.indexOf('\n', pos);
            if (nl < 0) break;
            String line = frame.substring(pos, nl);
            int colon = line.indexOf(':');
            if (colon > 0) {
                String k = line.substring(0, colon).trim();
                if (k.equalsIgnoreCase(key)) {
                    return line.substring(colon + 1).trim();
                }
            }
            pos = nl + 1;
        }
        return null;
    }

    // STOMP 프레임 바디 추출 
    public static String getBody(String frame) {
        int idx = frame.indexOf("\n\n");
        if (idx == -1) return "";
        int end = frame.indexOf("\0", idx + 2);
        if (end == -1) end = frame.length();
        return frame.substring(idx + 2, end);
    }

    // body에서 "requestId":"..." 추출 
    public static String extractRequestId(String body) {
        try {
            int i = body.indexOf("\"requestId\"");
            if (i < 0) return null;
            int colon = body.indexOf(':', i);
            int q1 = body.indexOf('"', colon + 1);
            int q2 = body.indexOf('"', q1 + 1);
            return (q1 > 0 && q2 > q1) ? body.substring(q1 + 1, q2) : null;
        } catch (Exception e) {
            return null;
        }
    }

    // STOMP 프레임 생성 
    public static String buildFrame(String command, Map<String, String> headers, String body) {
        StringBuilder sb = new StringBuilder(128);
        sb.append(command).append("\n");
        if (headers != null) {
            for (Map.Entry<String, String> e : headers.entrySet()) {
                if (e.getKey() != null && e.getValue() != null) {
                    sb.append(e.getKey()).append(":").append(e.getValue()).append("\n");
                }
            }
        }
        sb.append("\n");
        if (body != null) {
            sb.append(body);
        }
        sb.append("\0");
        return sb.toString();
    }
}
