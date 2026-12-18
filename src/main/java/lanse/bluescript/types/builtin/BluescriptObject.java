package lanse.bluescript.types.builtin;

import lanse.bluescript.VariableCollection;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.Map;
import java.util.stream.Collectors;

public class BluescriptObject extends BlueObject {
    private final VariableCollection fields;

    public BluescriptObject(BluescriptClass clazz, Map<String, BlueClass> args, VariableCollection globals) {
        super(clazz);
        this.fields = globals.childScope(args.entrySet().stream().collect(Collectors.toMap(entry -> entry.getKey(),
            entry -> {
                try {
                    return new VariableCollection.VariableData(entry.getValue(), null, false);
                } catch (UnlocatedBlueScriptException e) {
                    throw new RuntimeException(e);
                }
            }
        )));
    }

    public VariableCollection createMethodScope(Map<String, VariableCollection.VariableData> resolvedParameters) {
        return fields.childScope(resolvedParameters);
    }

    @Override
    public String toString() {
        return getClazz().getName() + " " + fields.toString();
    }
}
