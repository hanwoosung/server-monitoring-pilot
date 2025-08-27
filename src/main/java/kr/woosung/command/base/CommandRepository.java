package kr.woosung.command.base;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;

public class CommandRepository {

    private static CommandRepository instance=new CommandRepository();
    public static CommandRepository getInstance() {
        return instance;
    }


    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface CommandName{
        String value();
    }

    public static class Result{
        public ArrayList<String> results=new ArrayList<>();
        public ArrayList<String> errors=new ArrayList<>();

        public void toString(StringBuilder sb) {
            int index=0;
            for (String r:results) {
                if(sb.length()>0){
                    sb.append("\r\n");
                }
                sb.append("result[" + index++ + "] : " + r);
            }
            index=0;
            for (String r:errors) {
                if(sb.length()>0){
                    sb.append("\r\n");
                }
                sb.append("error[" + index++ + "] : " + r);
            }
        }
    }

    private CommandRepository(){

    }

    private ArrayList<CommandHandler> commands=new ArrayList<CommandHandler>();


    public static final String CUSTOM_COMMAND_NAME="#commandName";

    public interface GetCommandName{
        String getCommandName();
    }
    public static String getCommand(CommandHandler handler) {
        CommandName name=
                _getAnnotation(handler);
                //handler.getClass().getAnnotation(CommandName.class);
        if(name==null){
            return "_"+handler.getClass().getName();
        }
        if(name.value().equals(CUSTOM_COMMAND_NAME)){
            if(handler instanceof GetCommandName){
                return ((GetCommandName)handler).getCommandName();
            }
        }
        return name.value();
    }

    private static CommandName _getAnnotation(CommandHandler handler) {
        CommandName name= handler.getClass().getAnnotation(CommandName.class);

        if(name==null&&handler.getClass().getSuperclass()!=null){
            return handler.getClass().getSuperclass().getAnnotation(CommandName.class);
        }
        return name;
    }

    public CommandHandler[] getRegisterCommandHandlers() {
        synchronized (commands) {
            return commands.toArray(new CommandHandler[commands.size()]);
        }
    }
    public CommandRepository regist(CommandHandler commandHandler) {
        synchronized (commands) {
            commands.add(commandHandler);
        }
        return this;
    }
    public CommandRepository regist(Class<? extends CommandHandler> commandHandler) {
        try {
            CommandHandler handler=  commandHandler.getConstructor().newInstance();
            regist(handler);
        } catch (InstantiationException e) {
        } catch (IllegalAccessException e) {
        } catch (InvocationTargetException e) {
        } catch (NoSuchMethodException e) {
        }
        return this;
    }
}
