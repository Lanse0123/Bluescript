package lanse.bluescript.types.builtin;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.concurrent.LinkedBlockingQueue;

public abstract class GenericThread extends BlueObject {
    protected final LinkedBlockingQueue<Runnable> queuedTasks;
    private final Thread queueThread;
    protected final BlueString name;

    public GenericThread(BlueClass clazz, BlueString name) {
        super(clazz);
        this.name = name;
        queuedTasks = new LinkedBlockingQueue<>();
        this.queueThread = new Thread(this::runThread);
        queueThread.start();
    }

    public abstract void runThread();

    public void addTask(Runnable task) {
        queuedTasks.add(task);
    }

    @Override
    public String toString() {
        return name.toString();
    }

    //TODO: when it is removed from all VariableCollections and has no tasks left it should destroy itself
}
