package lanse.bluescript.types.primitives.map;

import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BluescriptFunction;
import lanse.bluescript.types.primitives.list.BlueList;

import java.util.List;
import java.util.Map;

public class BlueMapPoolClass extends BlueClass {
    public BlueMapPoolClass() {
        super("hashpool", Map.of());
    }

    public BlueMapPool newPool(Map<BlueObject, BlueList> map) {
        return new BlueMapPool(this, map);
    }

    @Override
    public BlueObject newInstance(List<BlueObject> arguments, BlueClass subclass) throws UnlocatedBlueScriptException {
        return null;
    }
}
