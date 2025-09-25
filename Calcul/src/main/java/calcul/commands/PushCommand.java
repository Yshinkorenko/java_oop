package calcul.commands;

import calcul.CalculContext;
import calcul.Command;

public class PushCommand implements Command {
    @Override
    public void execute(CalculContext context, String[] args){

        double value;
        if (args[1].matches("-?\\d+(\\.\\d+)?")) {
            value = Double.parseDouble(args[1]);
        } else {
            value = context.getVariable(args[1]);
        }

        context.push(value);
    }
}
