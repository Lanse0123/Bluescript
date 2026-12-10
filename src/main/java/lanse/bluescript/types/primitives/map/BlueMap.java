package lanse.bluescript.types.primitives.map;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.Map;

public class BlueMap extends BlueObject {
    //TODO: please generics save us from this
    private Map<BlueObject, BlueObject> map;

    public BlueMap(BlueClass clazz, Map<BlueObject, BlueObject> map) {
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
