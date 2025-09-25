package calcul.commands;

import calcul.CalculContext;
import calcul.Command;

public class SubCommand implements Command{
    @Override
    public void execute(CalculContext context, String[] args){
        double value = context.pop();
        context.push(context.pop() - value);
    }

}
