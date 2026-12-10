package lanse.bluescript.types.primitives.threads;

import lanse.bluescript.types.primitives.string.BlueString;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

public class BlueThreadPool extends GenericThread {
    private final List<BlueThread> workerThreads;

    public BlueThreadPool(BlueClass clazz, BlueString name, List<BlueThread> workerThreads) {
        super(clazz, name);
        this.workerThreads = workerThreads;
    }

    @Override
    protected void runThread() {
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
    }

    //TODO: when it is removed from all VariableCollections and has no tasks left it should destroy itself (and the contained threads)
}
