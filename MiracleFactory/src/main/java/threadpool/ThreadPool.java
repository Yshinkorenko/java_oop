package threadpool;

import java.util.ArrayList;
import java.util.List;

public class ThreadPool {
    private final TaskQueue queue;
    private final List<Worker> workers = new ArrayList<>();
    private volatile boolean shutdown = false;

    public ThreadPool(int workerCount) {
        this.queue = new TaskQueue();
        for (int i = 0; i < workerCount; i++) {
            Worker w = new Worker(queue);
            workers.add(w);
            w.start();
        }
    }

    public void submit(Runnable task) {
        if (!shutdown) {
            queue.put(task);
        }
    }

    public int getQueueSize() {
        return queue.size();
    }

    public void shutdownNow() {
        shutdown = true;
        for (Worker w : workers) {
            w.interrupt();
        }
        synchronized (queue) {
            queue.notifyAll();
        }
    }
}
