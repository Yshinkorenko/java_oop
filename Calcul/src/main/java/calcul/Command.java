package calcul;

public interface Command {
    void execute(CalculContext context, String[] args);
}
