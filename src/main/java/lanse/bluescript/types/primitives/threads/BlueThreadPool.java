package lanse.bluescript.types.primitives.threads;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.list.BlueList;
import lanse.bluescript.types.primitives.numbers.BlueUnsignedInt;
import lanse.bluescript.types.primitives.string.BlueString;

import java.util.ArrayList;
import java.util.List;

public class BlueThreadPool extends GenericThread {
    private final List<BlueThread> workerThreads;

    //TODO: generics save us from this hell
    @BluescriptMethod
    public BlueThreadPool(BlueString name, BlueList workerThreads) throws UnlocatedBlueScriptException {
        super(BuiltinClassManager.getThreadPoolClass(), name);
        this.workerThreads = new ArrayList<>(workerThreads.javaSize());
        for (BlueObject object : workerThreads) {
            if (!(object instanceof BlueThread thread)) {
                throw BlueScriptInterpreter.error("All arguments in the list must be threads, but got a " + object.getClazz().getSimpleName());
            }
            this.workerThreads.add(thread);
        }
    }

    @BluescriptMethod
    public BlueThreadPool(BlueString name, BlueUnsignedInt numThreads) {
        super(BuiltinClassManager.getThreadPoolClass(), name);
        this.workerThreads = new ArrayList<>(numThreads.javaSignedIntValue());
        for (int i = 0; i < numThreads.javaSignedIntValue(); i++) {
            workerThreads.add(new BlueThread(name.concat("-" + i)));
        }
    }

    @Override
    public void runThread() {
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
