package lanse.bluescript.types;

import lanse.bluescript.types.primitives.ClassManager;

import java.util.Map;

public class BlueClassObject extends BlueObject {
    private final BlueClass value;

    public BlueClassObject(ClassManager classManager, BlueClass value) {
        super(classManager.getClassObjectClass());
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
        return "class " + value.toString();
    }
}
