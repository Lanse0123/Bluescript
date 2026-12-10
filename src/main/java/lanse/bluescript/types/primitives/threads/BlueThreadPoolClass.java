package lanse.bluescript.types.primitives.threads;

import lanse.bluescript.types.primitives.list.BlueList;
import lanse.bluescript.types.primitives.numbers.I32;
import lanse.bluescript.types.primitives.string.BlueString;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public class BlueThreadPoolClass extends BlueClass {
    public BlueThreadPoolClass() {
        super("threadpool", Map.of());
    }

    @Override
    public BlueObject newInstance(List<BlueObject> arguments, BlueClass subclass) {
        if (arguments.size() != 2) {
            throw new RuntimeException("Expected 2 arguments for creating a threadpool but got " + arguments.size());
        }
        if (!(arguments.get(0) instanceof BlueString name)) {
            throw new RuntimeException("Cannot create a threadpool with an argument of type " + arguments.getFirst().getClazz().getName() + " for the name");
        }
        if (arguments.get(1) instanceof BlueList workers) {
            List<BlueThread> validatedWorkers = new ArrayList<>(workers.javaSize());
            for (BlueObject arg : workers) {
                if (!(arg instanceof BlueThread worker)) {
                    throw new RuntimeException("Invalid worker of type " + arg.getClazz().getName());
                }
                validatedWorkers.add(worker);
            }
            return new BlueThreadPool(this, name, validatedWorkers);
        } else if (arguments.get(1) instanceof I32 number) {
            List<BlueThread> workerThreads = IntStream.range(0, number.javaIntValue()).mapToObj(i -> new BlueThreadClass().newInstance(List.of(name.concat("-" + i)), null)).toList();
            return new BlueThreadPool(this, name, workerThreads);

        } else {
            throw new RuntimeException("Cannot create a threadpool with an argument of type " + arguments.getFirst().getClazz().getName() + " for the workers");
        }
    }
}
