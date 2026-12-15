package lanse.bluescript.types.primitives.map;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.list.BlueList;

import java.util.Map;

public class BlueMapPoolClass extends BlueClass {
    public BlueMapPoolClass() {
        super("hashpool", BlueMapPool.class);
    }

    public BlueMapPool newPool(Map<BlueObject, BlueList> map) {
        return new BlueMapPool(map);
    }

}
