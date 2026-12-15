package lanse.bluescript.types.primitives.threads;

import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.string.BlueString;

public class BlueThread extends GenericThread {
    public BlueThread(BlueString name) {
        super(BuiltinClassManager.getThreadClass(), name);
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
