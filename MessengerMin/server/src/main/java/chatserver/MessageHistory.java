package chatserver;

import java.util.*;

public class MessageHistory {

    private final Deque<Models.ChatEvent> deque = new ArrayDeque<>();
    private final int limit;

    public MessageHistory(int limit) {
        this.limit = Math.max(0, limit);

    }

public synchronized void add(Models.ChatEvent ev) {
    deque.addLast(ev);
    while (deque.size() > limit) deque.removeFirst();

}

public synchronized List<Models.ChatEvent> snapshot() {
    return new ArrayList<>(deque);

}

}


