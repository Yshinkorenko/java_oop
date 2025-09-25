package calcul.commands;

import calcul.CalculContext;
import calcul.Command;

public class PopCommand implements Command{
    @Override
    public void execute(CalculContext context, String[] args){
        context.pop();
    }

}
