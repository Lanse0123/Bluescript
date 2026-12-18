package lanse.bluescript.types.builtin;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BluescriptFunction;

import java.util.EnumSet;
import java.util.Map;

public class BluescriptClass extends BlueClass {
    public enum ClassModifiers {ABSTRACT}
    private final EnumSet<ClassModifiers> modifiers;

    private final Map<String, BlueClass> fieldNamesToTypes;

    public BluescriptClass(String className, EnumSet<ClassModifiers> modifiers, Map<String, BlueClass> fieldNamesToTypes, BluescriptFunction.FunctionMap methods) {
        super(className, BluescriptObject.class, methods.map());
        this.modifiers = modifiers;
        this.fieldNamesToTypes = fieldNamesToTypes;
    }

    public Map<String, BlueClass> fieldNamesToTypes() {
        return fieldNamesToTypes;
    }
}
