package lanse.bluescript.types.primitives.list;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.List;
import java.util.Map;

public class BlueListClass extends BlueClass {
    public BlueListClass() {
        super("list", Map.of());
    }

    @Override
    public BlueList newInstance(List<BlueObject> arguments) {
        return new BlueList(this, arguments);
    }
}
