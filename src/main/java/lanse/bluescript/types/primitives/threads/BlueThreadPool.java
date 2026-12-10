package lanse.bluescript.types.primitives.threads;

import lanse.bluescript.types.primitives.string.BlueString;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

public class BlueThreadPool extends BlueObject {
    private final LinkedBlockingQueue<Runnable> queuedTasks;
    private final Thread queueThread;
    private final List<BlueThread> workerThreads;
    private final BlueString name;

    public BlueThreadPool(BlueClass clazz, BlueString name, List<BlueThread> workerThreads) {
        super(clazz);
        this.name = name;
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
        }, name.toString());
        queueThread.start();
    }

    public void addTask(Runnable task) {
        queuedTasks.add(task);
    }

    //TODO: when it is removed from all VariableCollections and has no tasks left it should destroy itself (and the contained threads)


    @Override
    public String toString() {
        return name.toString();
    }
}
