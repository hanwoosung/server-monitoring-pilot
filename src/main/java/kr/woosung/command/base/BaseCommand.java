package kr.woosung.command.base;

@CommandRepository.CommandName(CommandRepository.CUSTOM_COMMAND_NAME)
public abstract class BaseCommand implements CommandHandler, CommandRepository.GetCommandName {
    @Override
    public CommandRepository.Result execute(String command, String[] parameters) {

        CommandRepository.Result newResult=new CommandRepository.Result();

        onExecuteCommand(newResult, command,parameters);


        return newResult;
    }

    abstract protected void onExecuteCommand(CommandRepository.Result newResult, String command, String[] parameters);
}
