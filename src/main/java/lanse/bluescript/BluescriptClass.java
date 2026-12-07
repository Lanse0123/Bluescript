package lanse.bluescript;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BluescriptClass {
    private final String className;
    private final Map<String, String> fieldNamesToTypes;

    private final Map<BlueScriptInterpreter.FunctionKey, BlueScriptInterpreter.FunctionDefinition> methods;
    private final Map<BlueScriptInterpreter.FunctionKey, BlueScriptInterpreter.FunctionDefinition> constructors;

    public BluescriptClass(String className, Map<String, String> fieldNamesToTypes, Map<BlueScriptInterpreter.FunctionKey, BlueScriptInterpreter.FunctionDefinition> methods) {
        this.constructors = methods.entrySet().stream().filter(entry -> entry.getKey().name().equals(className)).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        this.methods = methods.entrySet().stream().filter(entry -> !entry.getKey().name().equals(className)).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        this.className = className;
        this.fieldNamesToTypes = fieldNamesToTypes;
    }

    public String getName() {
        return className;
    }

    public BluescriptObject newInstance(List<Object> arguments) {
        BlueScriptInterpreter.FunctionDefinition constructorDefinition = BlueScriptInterpreter.getFunctionDefinition(arguments, className, constructors);
        Map<String, Object> resolvedFunctionParameters = BlueScriptInterpreter.createResolvedFunctionParameters(arguments, constructorDefinition);
        return newInstance(resolvedFunctionParameters);
    }

    public BluescriptObject newInstance(Map<String, Object> namedArgs) {
        Map<String, Object> realArgs = new HashMap<>();
        for (Map.Entry<String, String> field : fieldNamesToTypes.entrySet()) {
            String fieldName = field.getKey();
            String fieldType = field.getValue();
            Object value = namedArgs.remove(fieldName);
            if (value == null) {
                realArgs.put(fieldName, defaultValue(fieldType));
            }
            else {
                if (valueInstanceOfType(fieldType, value)) {
                    realArgs.put(fieldName, value);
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

    public Map<BlueScriptInterpreter.FunctionKey, BlueScriptInterpreter.FunctionDefinition> getMethods() {
        return methods;
    }

    private static boolean valueInstanceOfType(String type, Object value) {
        //TODO: fill out better
        return switch (type) {
            case "byte" -> value instanceof Byte;
            case "short" -> value instanceof Short;
            case "int" -> value instanceof Integer;
            case "long" -> value instanceof Long;
            case "signal" -> value instanceof Signal;
            case "bigint" -> value instanceof BigInteger;
            case "bigdub" -> value instanceof BigDecimal;
            case "float" -> value instanceof Float;
            case "double" -> value instanceof Double;
            case "var" -> false; //TODO: idk
            case "list" -> value instanceof List<?>;
            case "hashmap" -> value instanceof Map<?,?>;
            case "hashpool" -> value instanceof Map<?,?>;
            case "thread" -> false;
            case "threadpool" -> false;
            case "char" -> value instanceof Character;
            case "string" -> value instanceof String;
            case "random" -> false;
            case "boolean" -> value instanceof Boolean;
            default -> false; //TODO: support custom class comparisons
        };

    }

    private static Object defaultValue(String type) {
        //TODO: fill out better
        return switch (type) {
            case "byte" -> (byte) 0;
            case "short" -> (short) 0;
            case "int" -> (int) 0;
            case "long" -> (long) 0;
            case "signal" -> Signal.valueOf(0);
            case "bigint" -> BigInteger.ZERO;
            case "bigdub" -> BigDecimal.ZERO;
            case "float" -> 0f;
            case "double" -> 0d;
            case "var" -> null;
            case "list" -> new ArrayList<>();
            case "hashmap" -> new HashMap<>();
            case "hashpool" -> new HashMap<Object, ArrayList<Object>>();
            case "thread" -> null;
            case "threadpool" -> null;
            case "char" -> '\0';
            case "string" -> "";
            case "random" -> null;
            case "boolean" -> false;
            default -> null;
        };
    }

    public static String typeName(Object value) {
        return switch (value) {
            case Byte _ -> "byte";
            case Integer _ -> "int";
            case String _ -> "string";
            case BluescriptObject o -> o.getClazz().getName();
            case null -> "void";
            default -> throw new RuntimeException("Unknown type " + value.getClass().getSimpleName());
        };
    }
}
