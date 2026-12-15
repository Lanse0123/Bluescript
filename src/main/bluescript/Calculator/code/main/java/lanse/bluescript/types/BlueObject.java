package lanse.bluescript.types;

import java.util.Map;

public abstract class BlueObject {
    private final BlueClass clazz;

    public BlueObject(BlueClass clazz) {
        this.clazz = clazz;
    }

    public BlueClass getClazz() {
        return clazz;
    }

    @Override
    public abstract String toString();

    public Map<BluescriptFunction.FunctionKey, ? extends AnyFunction> getMethods() {
        return clazz.getMethods();
    }
}
