package lanse.bluescript.types.primitives.threads;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.list.BlueList;
import lanse.bluescript.types.primitives.numbers.I32;
import lanse.bluescript.types.primitives.string.BlueString;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BlueThreadPoolClass extends BlueClass {
    public BlueThreadPoolClass() {
        super("threadpool", Map.of());
    }

    @Override
    public BlueObject newInstance(List<BlueObject> arguments, BlueClass subclass) throws UnlocatedBlueScriptException {
        if (arguments.size() != 2) {
            throw BlueScriptInterpreter.error("Expected 2 arguments for creating a threadpool but got " + arguments.size());
        }
        if (!(arguments.get(0) instanceof BlueString name)) {
            throw BlueScriptInterpreter.error("Cannot create a threadpool with an argument of type " + arguments.getFirst().getClazz().getName() + " for the name");
        }
        if (arguments.get(1) instanceof BlueList workers) {
            List<BlueThread> validatedWorkers = new ArrayList<>(workers.javaSize());
            for (BlueObject arg : workers) {
                if (!(arg instanceof BlueThread worker)) {
                    throw BlueScriptInterpreter.error("Invalid worker of type " + arg.getClazz().getName());
                }
                validatedWorkers.add(worker);
            }
            return new BlueThreadPool(this, name, validatedWorkers);
        } else if (arguments.get(1) instanceof I32 number) {
            List<BlueThread> workerThreads = new ArrayList<>(number.javaIntValue());
            for (int i = 0; i < number.javaIntValue(); i++) {
                //TODO: we cannot use a new BlueThreadClass - we must get the existing one from the interpreter somehow
                //otherwise, it would appear that these could all be static at which point what was the point of them?
                workerThreads.add(new BlueThreadClass().newInstance(List.of(name.concat("-" + i)), null));
            }
            return new BlueThreadPool(this, name, workerThreads);

        } else {
            throw BlueScriptInterpreter.error("Cannot create a threadpool with an argument of type " + arguments.getFirst().getClazz().getName() + " for the workers");
        }
    }
}
