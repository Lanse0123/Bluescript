package lanse.bluescript;

import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

public class VariableCollection {
    private static class VariableData {
        private String type;
        private Object value;

        public VariableData(String type, Object value) {
            this.type = type;
            this.value = value;
        }

        private String type() {
            return type;
        }

        private Object value() {
            return value;
        }
    }

    private final VariableCollection parent;
    private final Map<String, VariableData> variables;

    public VariableCollection() {
        parent = null;
        variables = new HashMap<>();
    }

    private VariableCollection(VariableCollection parent) {
        this.parent = parent;
        variables = new HashMap<>();
    }

    private VariableCollection(VariableCollection parent, Map<String, Object> newVariables) {
        this.parent = parent;
        variables = new HashMap<>();
        for (Map.Entry<String, Object> variable : newVariables.entrySet()) {
            variables.put(variable.getKey(), new VariableData(BluescriptClass.typeName(variable.getValue()), variable.getValue()));
        }
    }

    public VariableCollection childScope() {
        return new VariableCollection(this);
    }

    public VariableCollection childScope(Map<String, Object> arguments) {
        return new VariableCollection(this, arguments);
    }

    private VariableData getWithFallback(BlueScriptParser.Node node) {
        VariableData data = variables.get(node.value());
        if (data == null && parent != null) {
            data = parent.getWithFallback(node);
        }
        if (data == null) {
            throw new RuntimeException("Cannot find variable " + node.value() + " at line " + node.line());
        };
        return data;
    }

    public boolean variableExists(String variableName) {
        return variables.containsKey(variableName) || (parent != null && parent.variableExists(variableName));
    }

    public String getVariableType(BlueScriptParser.Node node) {
        return getWithFallback(node).type;
    }

    public Object getVariableValue(BlueScriptParser.Node node) {
        return getWithFallback(node).value;
    }

    @Nullable
    public Object update(BlueScriptParser.Node target, Object value) {
        if (!variableExists(target.value())) {
            throw new RuntimeException("Variable " + target.value() + " already exists - cannot assign (at line " + target.line() + ")");
        }

        VariableData data = getWithFallback(target);
        String type = data.type;

        if (BlueScriptUtils.isNumericType(type) || type.equals("var")) {
            value = convertToType(type, value);
        }

        data.value = value;
        return value;
    }

    @Nullable
    public Object create(BlueScriptParser.Node target, String type, Object value) {
        if (variableExists(target.value())) {
            throw new RuntimeException("Variable " + target.value() + " already exists - cannot create (at line " + target.line() + ")");
        }
        if (BlueScriptUtils.isNumericType(type) || type.equals("var")) {
            value = convertToType(type, value);
        }
        variables.put(target.value(), new VariableData(type, value));
        return value;
    }

    @Nullable
    public Object create(String variableName, String type, Object value) {
        if (variableExists(variableName)) {
            throw new RuntimeException("Variable " + variableName + " already exists - cannot create");
        }
        if (BlueScriptUtils.isNumericType(type) || type.equals("var")) {
            value = convertToType(type, value);
        }

        variables.put(variableName, new VariableData(type, value));
        return value;
    }

    @Nullable
    public Object assign(BlueScriptParser.Node target, String type, Object value) {
        if (variableExists(target.value())) {
            return update(target, value);
        }
        else {
            return create(target, type, value);
        }
    }

    private Object convertToType(String type, Object value) {
        if (value == null) {
            return null;
        }

        if (type.equals("var")) {
            return value;
        }

        if (!(value instanceof Number number)) {
            throw new RuntimeException("Expected a number for " + type + ", found: " + value);
        }

        return switch (type) {
            case "byte" -> number.byteValue();
            case "short" -> number.shortValue();
            case "int" -> number.intValue();
            case "long" -> number.longValue();
            case "float" -> number.floatValue();
            case "double" -> number.doubleValue();
            case "signal" -> Signal.valueOf(number);

            case "bigint" -> {
                if (number instanceof BigInteger bigInteger) {
                    yield bigInteger;
                }

                if (number instanceof BigDecimal bigDecimal) {
                    yield bigDecimal.toBigInteger();
                }

                yield new BigDecimal(number.toString()).toBigInteger();
            }

            case "bigdub" -> {
                if (number instanceof BigDecimal bigDecimal) {
                    yield bigDecimal;
                }

                yield new BigDecimal(number.toString());
            }

            default -> value;
        };
    }
}
