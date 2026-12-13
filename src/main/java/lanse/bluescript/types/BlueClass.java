package lanse.bluescript.types;

import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.bridge.GenericBlueClassBridge;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class BlueClass {
    private final String className;
    private final BlueClass parent;

    protected Map<BluescriptFunction.FunctionKey, AnyFunction> methods;
    protected Map<BluescriptFunction.FunctionKey, AnyFunction> staticMethods;
    protected Map<BluescriptFunction.FunctionKey, AnyFunction> constructors;

    public BlueClass(String className, Class<? extends BlueObject> objectClass){
        this.className = className;
        this.parent = null;

        this.methods = new HashMap<>();
        this.staticMethods = new HashMap<>();
        this.constructors = new HashMap<>();

        GenericBlueClassBridge.linkStandardLibraryBlueScriptFileStuff(className, this, objectClass);
    }

    public BlueClass(String className, Map<BluescriptFunction.FunctionKey, ? extends AnyFunction> methods) {
        this.className = className;
        this.parent = null;

        String simpleClassName = getSimpleName();

        this.constructors = methods.entrySet().stream().filter(entry -> entry.getKey().name().equals(simpleClassName)).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        this.methods = methods.entrySet().stream().filter(entry -> !entry.getKey().name().equals(simpleClassName) && !entry.getKey().isStatic()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        this.staticMethods = methods.entrySet().stream().filter(entry -> !entry.getKey().name().equals(simpleClassName) && entry.getKey().isStatic()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public BlueClass(String className, Map<BluescriptFunction.FunctionKey, ? extends AnyFunction> methods, Map<BluescriptFunction.FunctionKey, ? extends AnyFunction> staticMethods) {
        this.className = className;
        this.parent = null;

        String simpleClassName = getSimpleName();

        this.constructors = methods.entrySet().stream().filter(entry -> entry.getKey().name().equals(simpleClassName)).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        this.methods = methods.entrySet().stream().filter(entry -> !entry.getKey().name().equals(simpleClassName)).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        this.staticMethods = staticMethods.entrySet().stream().filter(entry -> !entry.getKey().name().equals(simpleClassName)).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public String getName() {
        return className;
    }

    public String getSimpleName() {
        return className.substring(className.lastIndexOf('.') + 1);
    }

    public abstract BlueObject newInstance(List<BlueObject> arguments, BlueClass subclass) throws UnlocatedBlueScriptException;

    public Map<BluescriptFunction.FunctionKey, AnyFunction> getMethods() {
        return methods;
    }

    public Map<BluescriptFunction.FunctionKey, AnyFunction> getStaticMethods() {
        return staticMethods;
    }

    public boolean hasImplicitConstructorFor(BlueClass other) {
        //TODO: yes for numeric conversions
        return false;
    }

    public boolean isAssignableFrom(BlueObject value) {
        //TODO: support numeric conversions, subclasses and other stuff
        return value.getClazz() == this;
    }

    public Map<BluescriptFunction.FunctionKey, ? extends AnyFunction> getConstructors() {
        return constructors;
    }
}
