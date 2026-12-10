package lanse.bluescript.types.primitives.threads;

import lanse.bluescript.types.primitives.string.BlueString;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.concurrent.LinkedBlockingQueue;

public class BlueThread extends BlueObject {
    private final LinkedBlockingQueue<Runnable> queuedTasks;
    private final Thread jobThread;
    private final BlueString name;

    public BlueThread(BlueClass clazz, BlueString name) {
        super(clazz);
        this.name = name;
        queuedTasks = new LinkedBlockingQueue<>();
        jobThread = new Thread(() -> {
            while (true) {
                try {
                    queuedTasks.take().run();
                } catch (Throwable e) {
                    System.err.println("Error in " + name + ": " + e.getMessage());
                }
            }
        }, name.toString());
        jobThread.start();
    }

    public void addTask(Runnable task) {
        queuedTasks.add(task);
    }

    public boolean isEmpty() {
        return queuedTasks.isEmpty();
    }

    //TODO: when it is removed from all VariableCollections and has no tasks left it should destroy itself


    @Override
    public String toString() {
        return name.toString();
    }
}
