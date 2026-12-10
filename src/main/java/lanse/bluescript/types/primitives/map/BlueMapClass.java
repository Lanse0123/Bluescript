package lanse.bluescript.types.primitives.map;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.List;
import java.util.Map;

public class BlueMapClass extends BlueClass {
    public BlueMapClass() {
        super("hashmap", Map.of());
    }

    public BlueMap newMap(Map<BlueObject, BlueObject> map) {
        return new BlueMap(this, map);
    }

    @Override
    public BlueMap newInstance(List<BlueObject> arguments) {
        return null;
    }
}
