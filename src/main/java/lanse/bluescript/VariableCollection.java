package lanse.bluescript;

import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

public class VariableCollection {
    public static class VariableData {
        private final BlueClass declaredType;
        private BlueObject object;
        private final boolean isFinal;

        public VariableData(BlueClass declaredType, BlueObject object, boolean isFinal) throws UnlocatedBlueScriptException {
            this.declaredType = declaredType;
            this.object = doImplicitConversion(object);
            this.isFinal = isFinal;
        }

        private BlueObject update(BlueObject newValue) throws UnlocatedBlueScriptException {
            if (isFinal) {
                throw BlueScriptInterpreter.error("Cannot assign to final / const variable!");
            }
            newValue = doImplicitConversion(newValue);
            object = newValue;
            return newValue;
        }

        private BlueObject doImplicitConversion(BlueObject newValue) throws UnlocatedBlueScriptException {
            //TODO: numeric conversions
            if (newValue == null) {
                return null;
            }
            if (declaredType.hasImplicitConstructorFor(newValue.getClazz())) {
                try {
                    newValue = declaredType.objectClass().getConstructor(newValue.getClass()).newInstance(newValue);
                } catch (InstantiationException e) {
                    throw BlueScriptInterpreter.error("Implicit constructor " + declaredType.getSimpleName() + "(" + newValue.getClazz().getSimpleName() + ") declared but " + declaredType.objectClass().getSimpleName() + " is abstract: should" + newValue.getClazz().getSimpleName() + " extend it instead?");
                } catch (IllegalAccessException e) {
                    throw BlueScriptInterpreter.error("Implicit constructor " + declaredType.getSimpleName() + "(" + newValue.getClazz().getSimpleName() + ") declared but not accessible: it should probably be public");
                } catch (InvocationTargetException e) {
                    throw BlueScriptInterpreter.error(e.getCause().getMessage());
                } catch (NoSuchMethodException e) {
                    throw BlueScriptInterpreter.error("Implicit constructor " + declaredType.getSimpleName() + "(" + newValue.getClazz().getSimpleName() + ") declared but does not exist");
                }
            }
            if (declaredType.isAssignableFrom(newValue)) {
                return newValue;
            }
            throw BlueScriptInterpreter.error("Unable to assign " + newValue.getClazz() + " to a " + declaredType);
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
        }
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
            throw BlueScriptInterpreter.error("Variable " + target.value() + " already exists - cannot assign (at line " + target.line() + ")", target);
        }

        try {
            return getWithFallback(target).update(value);
        } catch (UnlocatedBlueScriptException e) {
            throw BlueScriptInterpreter.locateError(e, target);
        }
    }

    public void create(String variableName, BlueClass type, BlueObject value) throws UnlocatedBlueScriptException {
        if (variableExists(variableName)) {
            throw BlueScriptInterpreter.error("Variable " + variableName + " already exists - cannot create");
        }

        variables.put(variableName, new VariableData(type, value, false));
    }
}
