package kr.woosung.command.implements_;

import kr.woosung.ServerMonitoringPilotMain;
import kr.woosung.command.base.BaseCommand;
import kr.woosung.command.base.CommandRepository;
import kr.woosung.command.implements_.handlers.SayCommand;
import kr.woosung.common.ws.obj.CommandUtils;
import kr.woosung.system.SystemStatus;

public class CommandRepositoryImplements {
    public static void initialze() {
        CommandRepository.getInstance()
                .regist(SayCommand.class)
                .regist(new BaseCommand() {

                    @Override
                    public String getCommandName() {
                        return "say2";
                    }

                    @Override
                    protected void onExecuteCommand(CommandRepository.Result newResult, String command, String[] parameters) {
                        newResult.results.add("안녕 나는 우성이야 히히2222[" + command + "]");
                    }
                })
                .regist(new BaseCommand() {

                    @Override
                    public String getCommandName() {
                        return "system.now";
                    }

                    @Override
                    protected void onExecuteCommand(CommandRepository.Result newResult, String command, String[] parameters) {
                        SystemStatus status = ServerMonitoringPilotMain.statusService.getStatus();
                        String statusJson = SystemStatus.statusToJson(status);
                        newResult.results.add(statusJson);
                    }
                }).regist(new BaseCommand() {
                    @Override
                    public String getCommandName() {
                        return "!system.cmd";
                    }

                    @Override
                    protected void onExecuteCommand(CommandRepository.Result newResult, String command, String[] parameters) {

                        newResult.results.add(systemCommand(parameters[0]));
                    }

                });
    }

    static private String systemCommand(String commandText) {
        try {
            CommandUtils.ExecResult r = CommandUtils.runTextCommand(commandText, 7000);
            StringBuilder sb = new StringBuilder();
            if (r.stdout != null && !r.stdout.isEmpty()) {
                sb.append(r.stdout);
            }
            if (r.stderr != null && !r.stderr.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append("\n");
                }
                sb.append(r.stderr);
            }
            String out;
            if (sb.isEmpty()) {
                out = "[확인] 출력이 없습니다.";
            } else {
                out = sb.toString();
            }
            return out;
        } catch (Exception e) {
            return "[오류] 명령 실행 중 예외:(exception='" + e.getMessage() + "')";
        }
    }
}
