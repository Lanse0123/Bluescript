package lanse.bluescript.types;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.builtin.BlueArray;
import lanse.bluescript.types.builtin.BlueList;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class BlueClass {
    private final String className;
    private final BlueClass parent;
    private final Class<? extends BlueObject> objectClass;

    protected Map<BluescriptFunction.FunctionKey, AnyFunction> methods;
    protected Map<BluescriptFunction.FunctionKey, AnyFunction> staticMethods;
    protected Map<BluescriptFunction.FunctionKey, AnyFunction> constructors;

    public record MethodSet(Map<BluescriptFunction.FunctionKey, AnyFunction> constructors, Map<BluescriptFunction.FunctionKey, AnyFunction> staticMethods, Map<BluescriptFunction.FunctionKey, AnyFunction> methods) {
        public MethodSet(String simpleClassName, Map<BluescriptFunction.FunctionKey, ? extends AnyFunction> mixed) {
            Map<BluescriptFunction.FunctionKey, AnyFunction> constructors = mixed.entrySet().stream().filter(entry -> entry.getKey().name().equals(simpleClassName)).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            Map<BluescriptFunction.FunctionKey, AnyFunction> methods = mixed.entrySet().stream().filter(entry -> !entry.getKey().name().equals(simpleClassName) && !entry.getKey().isStatic()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            Map<BluescriptFunction.FunctionKey, AnyFunction> staticMethods = mixed.entrySet().stream().filter(entry -> !entry.getKey().name().equals(simpleClassName) && entry.getKey().isStatic()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            this(constructors, staticMethods, methods);
        }
    }

    public BlueClass(String className, Class<? extends BlueObject> objectClass, MethodSet methods){
        this.className = className;
        this.parent = null;
        this.objectClass = objectClass;

        if (methods != null) {
            this.methods = methods.methods;
            this.staticMethods = methods.staticMethods;
            this.constructors = methods.constructors;
        } else {
            this.methods = Map.of();
            this.staticMethods = Map.of();
            this.constructors = Map.of();
        }
    }

    public BlueClass(String className, Class<? extends BlueObject> objectClass, Map<BluescriptFunction.FunctionKey, ? extends AnyFunction> methods) {
        this(className, objectClass, new MethodSet(getSimpleName(className), methods));
    }

    public String getName() {
        return className;
    }

    public String getSimpleName() {
        return getSimpleName(className);
    }

    private static String getSimpleName(String fullName) {
        return fullName.substring(fullName.lastIndexOf('.') + 1);
    }

    @Override
    public String toString() {
        return className;
    }

    public Map<BluescriptFunction.FunctionKey, AnyFunction> getMethods() {
        return methods;
    }

    public Map<BluescriptFunction.FunctionKey, AnyFunction> getStaticMethods() {
        return staticMethods;
    }

    public Map<BluescriptFunction.FunctionKey, AnyFunction> getConstructors() {
        return constructors;
    }

    public boolean hasImplicitConstructorFor(BlueClass other) {
        //TODO: numeric conversions as well
        return constructors.keySet().stream().anyMatch(signature -> signature.types().equals(List.of(other)));
    }

    public BlueObject convertToSelf(BlueObject other, BlueScriptInterpreter interpreter) throws UnlocatedBlueScriptException {
        if (other.getClazz() == this) return other; // recursion base case

        for (Map.Entry<BluescriptFunction.FunctionKey, AnyFunction> entry : constructors.entrySet()) {
            if (!entry.getKey().types().equals(List.of(this)) && entry.getKey().canBeCalledWith(List.of(other))) {
                return interpreter.executeAnyFunction(entry, null, List.of(other), true);
            }
        }
        throw BlueScriptInterpreter.error("Could not convert " + other.getClazz() + " to " + this);
    }

    public boolean isAssignableFrom(BlueObject value) {
        if (value.getClazz() == this){
            return true;
        }

        if (this == BuiltinClassManager.blueListClass) {
            return value instanceof BlueArray;
        }

        if (this == BuiltinClassManager.blueArrayClass) {
            return value instanceof BlueList;
        }

        return hasImplicitConstructorFor(value.getClazz());
    }

    public Class<? extends BlueObject> objectClass() {
        return objectClass;
    }
}
