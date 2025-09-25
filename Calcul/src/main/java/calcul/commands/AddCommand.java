package calcul.commands;

import calcul.CalculContext;
import calcul.Command;

public class AddCommand implements Command{
    @Override
    public void execute(CalculContext context, String[] args){
        context.push(context.pop() + context.pop());
    }

}
