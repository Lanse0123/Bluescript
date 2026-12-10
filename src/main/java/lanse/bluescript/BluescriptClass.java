package lanse.bluescript;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BluescriptFunction;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BluescriptClass extends BlueClass {
    private final String className;
    private final Map<String, BlueClass> fieldNamesToTypes;

    private final Map<BluescriptFunction.FunctionKey, BluescriptFunction.FunctionDefinition> methods;
    private final Map<BluescriptFunction.FunctionKey, BluescriptFunction.FunctionDefinition> constructors;

    public BluescriptClass(String className, Map<String, BlueClass> fieldNamesToTypes, Map<BluescriptFunction.FunctionKey, BluescriptFunction.FunctionDefinition> methods) {
        super(className, methods);
        this.constructors = methods.entrySet().stream().filter(entry -> entry.getKey().name().equals(className)).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        this.methods = methods.entrySet().stream().filter(entry -> !entry.getKey().name().equals(className)).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        this.className = className;
        this.fieldNamesToTypes = fieldNamesToTypes;
    }

    public String getName() {
        return className;
    }

    public BluescriptObject newInstance(List<BlueObject> arguments) {
        BluescriptFunction.FunctionDefinition constructorDefinition = (BluescriptFunction.FunctionDefinition) BlueScriptInterpreter.getFunctionDefinition(arguments, className, constructors);
        Map<String, VariableCollection.VariableData> resolvedFunctionParameters = BlueScriptInterpreter.createResolvedFunctionParameters(arguments, constructorDefinition);
        return newInstance(resolvedFunctionParameters);
    }

    public BluescriptObject newInstance(Map<String, VariableCollection.VariableData> namedArgs) {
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
                    throw new RuntimeException("Mismatched types: expected " + fieldType + " but got " + value.getClass().getSimpleName());
                }
            }
        }
//        if (!namedArgs.isEmpty()) {
//            throw new RuntimeException("Unhandled argument(s): " + namedArgs.keySet());
//        }
        return new BluescriptObject(this, realArgs);
    }

    public Map<BluescriptFunction.FunctionKey, BluescriptFunction.FunctionDefinition> getMethods() {
        return methods;
    }

}
