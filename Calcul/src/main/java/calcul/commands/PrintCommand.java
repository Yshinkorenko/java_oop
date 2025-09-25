package calcul.commands;

import calcul.CalculContext;
import calcul.Command;

public class PrintCommand implements Command {
    @Override
    public void execute(CalculContext context, String[] args){
        System.out.println(context.peek());
    }
}