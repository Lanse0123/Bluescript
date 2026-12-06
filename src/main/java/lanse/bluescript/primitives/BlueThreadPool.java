package lanse.bluescript.primitives;

import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

public class BlueThreadPool {
    private final LinkedBlockingQueue<Runnable> queuedTasks;
    private final Thread queueThread;
    private final List<BlueThread> workerThreads;

    public BlueThreadPool(String name, List<BlueThread> workerThreads) {
        queuedTasks = new LinkedBlockingQueue<>();
        this.workerThreads = workerThreads;
        queueThread = new Thread(() -> {
            while (true) {
                try {
                    Runnable nextTask = queuedTasks.take();
                    for (BlueThread worker : this.workerThreads) {
                        if (worker.isEmpty()) {
                            worker.addTask(nextTask);
                            break;
                        }
                    }
                } catch (Throwable e) {
                    System.err.println("Error adding tasks in " + name + ": " + e.getMessage());
                }
            }
        }, name);
        queueThread.start();
    }

    public void addTask(Runnable task) {
        queuedTasks.add(task);
    }

    //TODO: when it is removed from all VariableCollections and has no tasks left it should destroy itself (and the contained threads)
}
