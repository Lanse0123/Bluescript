package lanse.bluescript.primitives;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class BlueThread {
    private final LinkedBlockingQueue<Runnable> queuedTasks;
    private final Thread jobThread;

    public BlueThread(String name) {
        queuedTasks = new LinkedBlockingQueue<>();
        jobThread = new Thread(() -> {
            while (true) {
                try {
                    queuedTasks.take().run();
                } catch (Throwable e) {
                    System.err.println("Error in " + name + ": " + e.getMessage());
                }
            }
        }, name);
        jobThread.start();
    }

    public void addTask(Runnable task) {
        queuedTasks.add(task);
    }

    public boolean isEmpty() {
        return queuedTasks.isEmpty();
    }

    //TODO: when it is removed from all VariableCollections and has no tasks left it should destroy itself
}
