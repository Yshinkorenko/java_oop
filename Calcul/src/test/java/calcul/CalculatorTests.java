package calcul;

import calcul.commands.*;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class CalculatorTests {


    @Test
    public void FakeCommandTest() {
        FactoryCommands factory = new FactoryCommands();
        try {
            factory.getCommand("FakeCommand");
            Assert.fail("Должно быть выброшено исключение IllegalArgumentException");
        }
        catch (IllegalArgumentException exception) {
            assertEquals(exception.getMessage(), "Неизвестная команда: FakeCommand");
        }
    }


    @Test
    public void PopWithEmptyStackTest() {
        CalculContext context = new CalculContext();

        try {
            context.pop();
            Assert.fail("Должно быть выброшено исключение IllegalStateException");
        }
        catch (IllegalStateException exception) {
            assertEquals(exception.getMessage(), "На стеке ничего нет");
        }
    }


    @Test
    public void PeekWithEmptyStackTest() {
        CalculContext context = new CalculContext();

        try {
            context.peek();
            Assert.fail("Должно быть выброшено исключение IllegalStateException");
        }
        catch (IllegalStateException exception) {
            assertEquals(exception.getMessage(), "На стеке ничего нет");
        }
    }


    @Test
    public void SubTest() {
        CalculContext context = new CalculContext();

        context.push(10);
        context.push(100);

        Command sub = new SubCommand();
        sub.execute(context, new String[]{"-"});

        assertEquals(context.pop(), -90, "10-100 = -90");
    }


    @Test
    public void AddTest() {
        CalculContext context = new CalculContext();

        context.push(23000);
        context.push(212);

        Command add = new AddCommand();
        add.execute(context, new String[]{"+"});

        assertEquals(context.pop(), 23212, "23000 + 212 должно быть 23212");
    }


    @Test
    public void MulTest() {
        CalculContext context = new CalculContext();

        context.push(7);
        context.push(8);

        Command mul = new MulCommand();
        mul.execute(context, new String[]{"*"});

        assertEquals(context.pop(), 56.0, "7 * 8 = 56");
    }


    @Test
    public void DivTest() {
        CalculContext context = new CalculContext();

        context.push(144);
        context.push(2);

        Command div = new DivCommand();
        div.execute(context, new String[]{"/"});

        assertEquals(context.pop(), 72 , "144 / 2 = 72");
    }


    @Test
    public void DivByZeroTest() {
        CalculContext context = new CalculContext();

        context.push(8);
        context.push(0);

        Command div = new DivCommand();

        try {
            div.execute(context, new String[]{"/"});
            Assert.fail("Должно быть выброшено исключение ArithmeticException");
        }
        catch (ArithmeticException exception) {
            assertEquals(exception.getMessage(), "Деление на 0");
        }
    }



    @Test
    public void SqrtTest() {
        CalculContext context = new CalculContext();

        context.push(100);

        Command sqrt = new SqrtCommand();
        sqrt.execute(context, new String[]{"SQRT"});

        assertEquals(context.pop(), 10.0, "Корень из 100 = 10");
    }


}