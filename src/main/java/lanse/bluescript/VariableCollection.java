package lanse.bluescript;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VariableCollection {
    public static class VariableData {
        private final BlueClass declaredType;
        private BlueObject object;
        private final boolean isFinal = false;

        public VariableData(BlueClass declaredType, BlueObject object, boolean isFinal) {
            this.declaredType = declaredType;
            this.object = doImplicitConversion(object);
        }

        private BlueObject update(BlueObject newValue) {
            if (isFinal) {
                throw new RuntimeException("Cannot assign to final / const variable!");
            }
            newValue = doImplicitConversion(newValue);
            object = newValue;
            return newValue;
        }

        private BlueObject doImplicitConversion(BlueObject newValue) {
            //TODO: numeric conversions
            if (newValue == null) {
                return null;
            }
            if (declaredType.hasImplicitConstructorFor(newValue.getClazz())) {
                newValue = declaredType.newInstance(List.of(newValue), null);
            }
            return newValue;
        }

        //TODO: ugh, public getter
        public BlueObject getObject() {
            return object;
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

    private VariableCollection(VariableCollection parent, Map<String, VariableData> newVariables) {
        this.parent = parent;
        variables = new HashMap<>();
        variables.putAll(newVariables);
    }

    public VariableCollection childScope() {
        return new VariableCollection(this);
    }

    public VariableCollection childScope(Map<String, VariableData> arguments) {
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

    public BlueClass getDeclaredVariableType(BlueScriptParser.Node node) {
        return getWithFallback(node).declaredType;
    }

    public BlueObject getVariableValue(BlueScriptParser.Node node) {
        return getWithFallback(node).object;
    }

    @Nullable
    public BlueObject update(BlueScriptParser.Node target, BlueObject value) {
        if (!variableExists(target.value())) {
            throw new RuntimeException("Variable " + target.value() + " already exists - cannot assign (at line " + target.line() + ")");
        }

        return getWithFallback(target).update(value);
    }

    public void create(String variableName, BlueClass type, BlueObject value) {
        if (variableExists(variableName)) {
            throw new RuntimeException("Variable " + variableName + " already exists - cannot create");
        }

        variables.put(variableName, new VariableData(type, value, false));
    }

    public void create(BlueScriptParser.Node node, BlueClass type, BlueObject value) {
        if (variableExists(node.value())) {
            throw new RuntimeException("Variable " + node.type() + " already exists - cannot create (at line " + node.line() + ")");
        }

        variables.put(node.value(), new VariableData(type, value, false));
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
