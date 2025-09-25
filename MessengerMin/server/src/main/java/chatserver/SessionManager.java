package chatserver;

import java.time.*;
import java.util.*;

public class SessionManager {

    private final Map<String, Models.User> bySession = new HashMap<>();
    private final Map<String, Models.User> byName = new HashMap<>();
    private final long timeoutMillis;

    public SessionManager(long timeoutMillis) {
        this.timeoutMillis = timeoutMillis;

    }

public synchronized Models.User login(String name, String type) throws Exception {

    if (name == null || name.trim().isEmpty()) throw new Exception("Empty name");

    if (byName.containsKey(name)) throw new Exception("Name already in use");

    String sid = UUID.randomUUID().toString();

    Models.User u = new Models.User(name, type == null ? "SWING" : type, sid);

    bySession.put(sid, u);
    byName.put(name, u);

    return u;

}

public synchronized Models.User getBySession(String sid) {
    return bySession.get(sid);

}

public synchronized void heartbeat(String sid) {
    Models.User u = bySession.get(sid);
    if (u != null) u.lastSeen = Instant.now();

}

public synchronized void logout(String sid) {
    Models.User u = bySession.remove(sid);
    if (u != null) byName.remove(u.name);

}

public synchronized List<Models.User> listUsers() {
    return new ArrayList<>(bySession.values());

}

public synchronized List<String> timeoutUsers() {

    Instant now = Instant.now();
    List<String> kicked = new ArrayList<>();

    for (Models.User u : new ArrayList<>(bySession.values())) {

        if (Duration.between(u.lastSeen, now).toMillis() > timeoutMillis) {

            kicked.add(u.sessionId);
            bySession.remove(u.sessionId);
            byName.remove(u.name);

        }

}
return kicked;

}

}


