package lanse.bluescript.types.user;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.VariableCollection;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BluescriptFunction;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BluescriptClass extends BlueClass {
    public enum ClassModifiers {ABSTRACT}
    private final EnumSet<ClassModifiers> modifiers;

    private final String className;
    private final Map<String, BlueClass> fieldNamesToTypes;

    public BluescriptClass(String className, EnumSet<ClassModifiers> modifiers, Map<String, BlueClass> fieldNamesToTypes, BluescriptFunction.FunctionMap methods) {
        super(className, methods.map());
        this.modifiers = modifiers;
        this.className = className;
        this.fieldNamesToTypes = fieldNamesToTypes;
    }

    public String getName() {
        return className;
    }

    public BluescriptObject newInstance(List<BlueObject> arguments, BlueClass subclass) throws UnlocatedBlueScriptException {
        if (subclass == null && modifiers.contains(ClassModifiers.ABSTRACT)) {
            throw BlueScriptInterpreter.error("Not allowed to instantiate abstract class " + getName());
        }
        BluescriptFunction.FunctionDefinition constructorDefinition = (BluescriptFunction.FunctionDefinition) BlueScriptInterpreter.getFunctionDefinition(arguments, className, getConstructors());
        Map<String, VariableCollection.VariableData> resolvedFunctionParameters = BlueScriptInterpreter.createResolvedFunctionParameters(arguments, constructorDefinition);
        return newInstance(resolvedFunctionParameters);
    }

    private BluescriptObject newInstance(Map<String, VariableCollection.VariableData> namedArgs) {
        Map<String, BlueObject> realArgs = new HashMap<>();
        for (Map.Entry<String, BlueClass> field : fieldNamesToTypes.entrySet()) {
            String fieldName = field.getKey();
            BlueClass fieldType = field.getValue();
            VariableCollection.VariableData value = namedArgs.remove(fieldName);
            if (value == null) {
                throw new RuntimeException("No argument provided for " + fieldName);
            }
            else {
                if (fieldType.isAssignableFrom(value.getObject())) {
                    realArgs.put(fieldName, value.getObject());
                }
                else {
                    //TODO: util function for getting readable type name
                    throw new RuntimeException("Mismatched types: expected " + fieldType + " but got " + value.getObject().getClazz().getName());
                }
            }
        }
//        if (!namedArgs.isEmpty()) {
//            throw new RuntimeException("Unhandled argument(s): " + namedArgs.keySet());
//        }
        return new BluescriptObject(this, realArgs);
    }
}
