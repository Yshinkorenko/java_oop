package calcul;

import java.io.PrintStream;
import calcul.CalculContext;
import calcul.Command;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class Calculator {
    private final CalculContext context = new CalculContext();
    private final FactoryCommands factory = new FactoryCommands();

    public static void main(String[] args) {
        Calculator calculator = new Calculator();
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        if (args.length > 0) {
            calculator.runFromFile(args[0]);
        } else {
            calculator.runInteractive();
        }
    }

    private void runFromFile(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            executeCommands(reader);
        } catch (IOException e) {
            System.err.println("Ошибка чтения файла: " + e.getMessage());
            System.exit(1);
        }
    }

    private void runInteractive() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            System.out.println("Калькулятор готов к работе. Введите команды:");
            executeCommands(reader);
        } catch (IOException e) {
            System.err.println("Ошибка ввода: " + e.getMessage());
            System.exit(1);
        }
    }

    private void executeCommands(BufferedReader reader) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#") || line.equalsIgnoreCase("exit")) {
                continue;
            }

            String[] parts = line.split("\\s+");
            try {
                Command command = factory.getCommand(parts[0]);
                command.execute(context, parts);
            } catch (Exception e) {
                System.err.println("Ошибка: " + e.getMessage());
            }
        }
    }
}