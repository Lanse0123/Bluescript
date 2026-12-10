package lanse.bluescript.types.primitives.threads;

import lanse.bluescript.types.primitives.string.BlueString;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.concurrent.LinkedBlockingQueue;

public class BlueThread extends GenericThread {
    public BlueThread(BlueClass clazz, BlueString name) {
        super(clazz, name);
    }

    @Override
    protected void runThread() {
        while (true) {
            try {
                queuedTasks.take().run();
            } catch (Throwable e) {
                System.err.println("Error in " + name + ": " + e.getMessage());
            }
        }
    }

    public boolean isEmpty() {
        return queuedTasks.isEmpty();
    }
}
