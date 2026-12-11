package lanse.bluescript.types;

import java.util.Map;

public class BlueClassObject extends BlueObject {
    private final BlueClass value;

    public BlueClassObject(BlueClass clazz, BlueClass value) {
        super(clazz);
        this.value = value;
    }

    public BlueClass getValue() {
        return value;
    }

    @Override
    public Map<BluescriptFunction.FunctionKey, ? extends AnyFunction> getMethods() {
        return value.getStaticMethods();
    }

    @Override
    public String toString() {
        return "Class";
    }
}
