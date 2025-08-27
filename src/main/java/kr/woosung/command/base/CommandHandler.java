package kr.woosung.command.base;

public interface CommandHandler {
    CommandRepository.Result execute(String command, String[] parameters);
}
