package kr.woosung.common.ws.obj;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CommandUtils {

    private CommandUtils() {

    }

    // 금지된 명령 접두어(리눅스)
    private static final Set<String> BLOCKED_PREFIXES = new HashSet<>(Arrays.asList(
            // 파일/디스크 파괴
            "rm", "dd", "mkfs", "fdisk", "parted",
            // 서비스/전원/부팅 영향
            "reboot", "poweroff", "halt", "shutdown", "init", "systemctl stop", "systemctl disable",
            // 네트워크/방화벽 파괴
            "iptables", "ip6tables", "nft", "ufw",
            // 권한 변경 광역 적용
            "chmod -R 000", "chown -R"
    ));

    // 위험 패턴
    private static final List<String> BLOCKED_PATTERNS = Arrays.asList(
            "rm -rf", "rm -fr",
            "mkfs.", " of=/dev/", "/dev/sd", "/dev/nvme", "/dev/vd"
    );

    // "text":"..." 추출 (간단 파서)
    public static String extractText(String json) {
        if (json == null) {
            return null;
        }
        Pattern p = Pattern.compile("\"text\"\\s*:\\s*\"(.*?)\"", Pattern.DOTALL);
        Matcher m = p.matcher(json);
        if (m.find()) {
            return m.group(1);
        }
        return null;
    }

    // "text":"..." 추출 (간단 파서)
    public static String extractBody(String keyword, String json) {
        if (json == null) {
            return null;
        }
        Pattern p = Pattern.compile("\""+keyword+"\"\\s*:\\s*\"(.*?)\"", Pattern.DOTALL);
        Matcher m = p.matcher(json);
        if (m.find()) {
            return m.group(1);
        }
        return null;
    }

    public static String[] extractBodyArrayJackson(String keyword, String json) {
        if (json == null) return null;

        try {
            ObjectMapper mapper = new ObjectMapper();

            // 이스케이프된 JSON 문자열로 감싸져 있다면 1회 풀기
            if (json.startsWith("\"") && json.endsWith("\"")) {
                json = mapper.readValue(json, String.class);
            }

            JsonNode root = mapper.readTree(json);

            // 1) 우선 전달받은 keyword 시도
            JsonNode arr = root.get(keyword);

            // 2) 흔히 틀리는 대안 키 시도
            if (arr == null) {
                if ("params".equals(keyword)) arr = root.get("parameters");
                else if ("parameters".equals(keyword)) arr = root.get("params");
            }

            if (arr == null || !arr.isArray()) return null;

            List<String> out = new ArrayList<>();
            for (JsonNode n : arr) out.add(n.asText());
            return out.toArray(new String[0]);
        } catch (Exception e) {
            // 원인 파악용으로 잠깐 로그 찍어봐도 좋아요
            // e.printStackTrace();
            return null;
        }
    }


    // JSON 문자열 이스케이프
    public static String jsonString(String s) {
        if (s == null) {
            return "null";
        }
        String esc = s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
        return "\"" + esc + "\"";
    }

    // 블랙리스트 검사: true면 차단
    public static boolean isBlockedCommand(String text) {
        if (text == null) {
            return true;
        }

        String lower = text.trim().toLowerCase();

        // 첫 토큰
        String firstToken = lower;
        int spaceIdx = lower.indexOf(' ');
        if (spaceIdx > 0) {
            firstToken = lower.substring(0, spaceIdx);
        }

        // 접두어 차단
        for (String prefix : BLOCKED_PREFIXES) {
            String p = prefix.toLowerCase().trim();
            if (lower.startsWith(p)) {
                return true;
            }
            if (firstToken.equals(p)) {
                return true;
            }
        }

        // 패턴 차단
        for (String pat : BLOCKED_PATTERNS) {
            if (lower.contains(pat.toLowerCase())) {
                return true;
            }
        }

        return false;
    }

    // 실행 결과 컨테이너
    public static class ExecResult {
        public String stdout = "";
        public String stderr = "";
        public int exitCode = -1;
    }

    // 리눅스 전용 셸 실행 (/bin/sh -lc)
    public static ExecResult runTextCommand(String cmd, long timeoutMs) throws Exception {
        ProcessBuilder pb = new ProcessBuilder("/bin/sh", "-lc", cmd);
        pb.redirectErrorStream(false);
        Process p = pb.start();

        StringBuilder out = new StringBuilder();
        StringBuilder err = new StringBuilder();

        Thread tOut = new Thread(() -> readAll(p.getInputStream(), out));
        Thread tErr = new Thread(() -> readAll(p.getErrorStream(), err));
        tOut.start();
        tErr.start();

        boolean finished = p.waitFor(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS);
        if (!finished) {
            p.destroyForcibly();
            try {
                tOut.join(100);
                tErr.join(100);
            } catch (InterruptedException ignored) {
            }
            ExecResult r = new ExecResult();
            r.exitCode = -2;
            r.stdout = out.toString();
            r.stderr = "시간 초과(" + timeoutMs + "ms)";
            return r;
        }

        try {
            tOut.join(100);
            tErr.join(100);
        } catch (InterruptedException ignored) {
        }

        ExecResult r = new ExecResult();
        r.exitCode = p.exitValue();
        r.stdout = out.toString();
        r.stderr = err.toString();

        int cap = 2_000_000;
        if (r.stdout.length() > cap) {
            r.stdout = r.stdout.substring(0, cap) + "\n...[일부 생략]...";
        }
        if (r.stderr.length() > cap) {
            r.stderr = r.stderr.substring(0, cap) + "\n...[일부 생략]...";
        }
        return r;
    }

    private static void readAll(InputStream is, StringBuilder sb) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (Exception ignored) {

        }
    }
}
