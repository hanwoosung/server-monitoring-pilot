package kr.woosung.command.implements_.handlers;

import kr.woosung.command.base.CommandHandler;
import kr.woosung.command.base.CommandRepository;

@CommandRepository.CommandName("say")
public class SayCommand implements CommandHandler {
    @Override
    public CommandRepository.Result execute(String command, String[] parameters) {

        CommandRepository.Result newResult=new CommandRepository.Result();


        newResult.results.add("안녕 나는 우성이야 히히");

        return newResult;
    }
}
