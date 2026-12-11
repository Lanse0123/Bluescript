package lanse.bluescript.types;

import lanse.bluescript.editor.UnlocatedBlueScriptException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class BlueClass {
    private final String className;
    private final BlueClass parent;

    private final Map<BluescriptFunction.FunctionKey, ? extends AnyFunction> methods;
    private final Map<BluescriptFunction.FunctionKey, ? extends AnyFunction> constructors;

    public BlueClass(String className, Map<BluescriptFunction.FunctionKey, ? extends AnyFunction> methods) {
        this.className = className;
        this.parent = null;

        this.constructors = methods.entrySet().stream().filter(entry -> entry.getKey().name().equals(className)).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        this.methods = methods.entrySet().stream().filter(entry -> !entry.getKey().name().equals(className)).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public String getName() {
        return className;
    }

    public abstract BlueObject newInstance(List<BlueObject> arguments, BlueClass subclass) throws UnlocatedBlueScriptException;

    public Map<BluescriptFunction.FunctionKey, ? extends AnyFunction> getMethods() {
        return methods;
    }

    public boolean hasImplicitConstructorFor(BlueClass other) {
        //TODO: yes for numeric conversions
        return false;
    }

    public boolean isAssignableFrom(BlueObject value) {
        //TODO: support numeric conversions, subclasses and other stuff
        return value.getClazz() == this;
    }

    public BlueObject convertToOrThrow(BlueObject value) {
        //TODO: support numeric conversions, subclasses and other stuff
        if (isAssignableFrom(value)) {
            return value;
        }
        throw new RuntimeException("Unable to convert " + value.getClazz().getName() + " to " + getName() + " but should have been able to.");
    }
}
