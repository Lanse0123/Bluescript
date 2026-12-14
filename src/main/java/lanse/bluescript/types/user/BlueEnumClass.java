package lanse.bluescript.types.user;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BluescriptFunction;

import java.util.List;
import java.util.Map;

public class BlueEnumClass extends BlueClass {
    private final Map<String, List<BlueScriptInterpreter.ParameterData>> variants;

    public BlueEnumClass(String className, Map<String, List<BlueScriptInterpreter.ParameterData>> variants, BluescriptFunction.FunctionMap methods) {
        super(className, BlueEnumObject.class, methods.map());
        this.variants = variants;
    }

    public BlueEnumObject createEnum(String variant, List<BlueObject> values) throws UnlocatedBlueScriptException {
        if (!variants.containsKey(variant)) {
            throw BlueScriptInterpreter.error("Unknown variant " + variant + " for enum " + getName());
        }
        List<BlueScriptInterpreter.ParameterData> expectedTypes = variants.get(variant);
        if (expectedTypes.size() != values.size()) {
            throw BlueScriptInterpreter.error("Cannot assign " + values.size() + " arguments: expected exactly " + expectedTypes.size());
        }
        for (int i = 0; i < values.size(); i++) {
            if (!expectedTypes.get(i).expectedType().isAssignableFrom(values.get(i))) {
                throw BlueScriptInterpreter.error("Cannot convert " + values.get(i) + " from " + values.get(i).getClazz().getName() + " to " + expectedTypes.get(i).expectedType().getName());
            }
        }
        return new BlueEnumObject(this, variant, values);
    }

    @Override
    public BlueObject newInstance(List<BlueObject> arguments, BlueClass subclass) throws UnlocatedBlueScriptException {
        throw BlueScriptInterpreter.error("Cannot create an enum with new (would need to know the variant, and that is different syntax)");
    }
}
