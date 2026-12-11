package lanse.bluescript.types.primitives.threads;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.string.BlueString;
import lanse.bluescript.types.primitives.string.BlueStringClass;

import java.util.List;
import java.util.Map;

public class BlueThreadClass extends BlueClass {
    public BlueThreadClass() {
        super("thread", Map.of());
    }

    @Override
    public boolean hasImplicitConstructorFor(BlueClass other) {
        return other instanceof BlueStringClass;
    }

    @Override
    public BlueThread newInstance(List<BlueObject> arguments, BlueClass subclass) throws UnlocatedBlueScriptException {
        if (arguments.size() != 1) {
            throw BlueScriptInterpreter.error("Expected 1 argument for creating a thread but got " + arguments.size());
        }
        if (!(arguments.getFirst() instanceof BlueString name)) {
            throw BlueScriptInterpreter.error("Cannot create a thread with an argument of type " + arguments.getFirst().getClazz().getName());
        }
        return new BlueThread(this, name);
    }
}
