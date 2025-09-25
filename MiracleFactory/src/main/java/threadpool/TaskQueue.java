package threadpool;

import java.util.ArrayDeque;
import java.util.Deque;

final class TaskQueue {
    private final Deque<Runnable> q = new ArrayDeque<>();

    public void put(Runnable r) {
        synchronized (this) {
            q.addLast(r);
            this.notifyAll();
        }
    }

    public Runnable take() throws InterruptedException {
        synchronized (this) {
            while (q.isEmpty()) {
                this.wait();
            }
            return q.removeFirst();
        }
    }

    public int size() {
        synchronized (this) {
            return q.size();
        }
    }
}
