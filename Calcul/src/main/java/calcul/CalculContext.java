package calcul;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

public class CalculContext {
    private final Stack<Double> stack = new Stack<>();
    private final Map<String, Double> variables = new HashMap<>();

    public void push(double value){
        stack.push(value);
    }

    public double pop(){
        if (stack.isEmpty()){
            throw new IllegalStateException("На стеке ничего нет");
        }
        return stack.pop();
    }

    public double peek(){
        if (stack.isEmpty()){
            throw new IllegalStateException("На стеке ничего нет");
        }
        return stack.peek();
    }

    public void define(String name, double value) {
        variables.put(name, value);
    }

    public double getVariable(String name) {
        if (!variables.containsKey(name)) {
            throw new IllegalStateException("Незнакомая переменная: " + name);
        }

        return variables.get(name);
    }


}
