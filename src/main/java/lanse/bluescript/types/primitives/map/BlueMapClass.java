package lanse.bluescript.types.primitives.map;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.List;
import java.util.Map;

public class BlueMapClass extends BlueClass {
    public BlueMapClass() {
        super("hashmap", BlueMap.class);
    }

    public BlueMap newMap(Map<BlueObject, BlueObject> map) {
        return new BlueMap(this, map);
    }

    @Override
    public BlueMap newInstance(List<BlueObject> arguments, BlueClass subclass) {
        return null;
    }
}
