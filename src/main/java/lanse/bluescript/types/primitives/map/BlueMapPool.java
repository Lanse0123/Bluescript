package lanse.bluescript.types.primitives.map;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.list.BlueList;

import java.util.Map;

public class BlueMapPool extends BlueObject {
    private final Map<BlueObject, BlueList> map;

    public BlueMapPool(BlueClass clazz, Map<BlueObject, BlueList> map) {
        super(clazz);
        this.map = map;
    }

    public BlueObject get(BlueObject key) {
        //TODO: or BlueNull instead of java null
        return map.get(key);
    }

    @Override
    public String toString() {
        return map.toString();
    }
}
