package calcul.commands;

import calcul.CalculContext;
import calcul.Command;

public class SqrtCommand implements Command {
    @Override
    public void execute(CalculContext context, String[] args){
        double value = context.pop();
        if (value > 0){
        context.push(Math.sqrt(value));
        }
        else {
            throw new ArithmeticException("Отрицательное число под корнем");
        }

    }
}