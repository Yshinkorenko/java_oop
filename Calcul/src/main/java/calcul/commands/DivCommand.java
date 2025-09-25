package calcul.commands;

import calcul.CalculContext;
import calcul.Command;

public class DivCommand implements Command{
    @Override
    public void execute(CalculContext context, String[] args){
        double value1 = context.pop();
        double value2 = context.pop();
        if (value1 != 0) {
            context.push(value2 / value1);
        }
        else {
            throw new ArithmeticException("Деление на 0");
        }
    }

}
