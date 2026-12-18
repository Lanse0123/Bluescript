package lanse.bluescript.types.builtin;

import lanse.bluescript.types.BuiltinClassManager;

public class BlueThread extends GenericThread {
    public BlueThread(BlueString name) {
        super(BuiltinClassManager.threadClass, name);
    }

    @Override
    public void runThread() {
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
