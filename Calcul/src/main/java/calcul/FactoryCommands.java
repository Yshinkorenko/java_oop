package calcul;

import calcul.Command;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class FactoryCommands{
    private final Map<String, Command> commands = new HashMap<>();

    public FactoryCommands() {
        loadCommands();
    }

    private void loadCommands() {
        Properties properties = new Properties();

        try (InputStream input = getClass().getClassLoader().getResourceAsStream("commands.properties")) {
            if (input == null) {
                throw new IllegalStateException("Файл commands.properties не найден");
            }

            properties.load(input);

            for (String key : properties.stringPropertyNames()) {
                registerCommand(key, properties.getProperty(key));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка чтения commands.properties", e);
        }
    }

    private void registerCommand(String commandName, String className) {
        try {
            Command command = createCommandInstance(className);
            commands.put(commandName, command);
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    String.format("Ошибка создания команды", commandName, className), e);
        }
    }

    private Command createCommandInstance(String className) throws Exception {
        Class<?> commandClass = Class.forName(className);
        return (Command) commandClass.getDeclaredConstructor().newInstance();
    }

    public Command getCommand(String name) {
        Command command = commands.get(name);
        if (command == null) {
            throw new IllegalArgumentException("Неизвестная команда: " + name);
        }
        return command;
    }
}