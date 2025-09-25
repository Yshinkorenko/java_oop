package threadpool;

final class Worker extends Thread {
    private final TaskQueue queue;
    private static int NEXT = 1;

    Worker(TaskQueue queue) {
        super("PoolWorker-" + getNextId());
        this.queue = queue;
        setDaemon(true);
    }

    private static synchronized int getNextId() {
        return NEXT++;
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            try {
                Runnable r = queue.take();
                r.run();
            } catch (InterruptedException ie) {
                interrupt();
                break;
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }
    }
}
