package calcul.commands;

import calcul.CalculContext;
import calcul.Command;

public class DefineCommand implements Command{
    @Override
    public void execute(CalculContext context, String[] args){
        context.define(args[1], Double.parseDouble(args[2]));
    }

}
