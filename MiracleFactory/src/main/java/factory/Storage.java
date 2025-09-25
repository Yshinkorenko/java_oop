package factory;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;

public class Storage<T> {
    private final int capacity;
    private final Deque<T> deque = new ArrayDeque<>();
    private Consumer<Integer> onSizeChange;

    public Storage(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity<=0");
        }
        this.capacity = capacity;
    }

    public void setOnSizeChange(Consumer<Integer> onSizeChange) {
        this.onSizeChange = onSizeChange;
    }

    public synchronized void put(T item) throws InterruptedException {
        while (deque.size() >= capacity) {
            wait();
        }
        deque.addLast(item);
        notifyAll();
        if (onSizeChange != null) {
            onSizeChange.accept(deque.size());
        }
    }

    public synchronized T take() throws InterruptedException {
        while (deque.isEmpty()) {
            wait();
        }
        T val = deque.removeFirst();
        notifyAll();
        if (onSizeChange != null) {
            onSizeChange.accept(deque.size());
        }
        return val;
    }

    public synchronized int size() {
        return deque.size();
    }

    public int capacity() {
        return capacity;
    }
}
