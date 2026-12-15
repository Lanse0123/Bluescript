package lanse.bluescript.types;

import lanse.bluescript.BlueProgramInterpreter;
import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.primitives.ClassManager;
import lanse.bluescript.types.primitives.string.BlueString;

import java.util.List;

public class BlueClassObjectClass extends BlueClass {
    private final BlueProgramInterpreter programInterpreter;

    public BlueClassObjectClass(BlueProgramInterpreter programInterpreter) {
        super("class", BlueClassObject.class);
        this.programInterpreter = programInterpreter;
    }

    public BlueClassObject createClassObject(ClassManager classManager, BlueClass clazz) {
        return new BlueClassObject(classManager, clazz);
    }

    @Override
    public BlueObject newInstance(List<BlueObject> arguments, BlueClass subclass) throws UnlocatedBlueScriptException {
        if (arguments.size() != 1) {
            throw BlueScriptInterpreter.error("Classes can only be constructed with 1 argument but got " + arguments.size());
        }
        if (!(arguments.getFirst() instanceof BlueString string)) {
            throw BlueScriptInterpreter.error("Invalid argument for constructing class: expected string but got " + arguments.getFirst().getClazz().getName());
        }
//        return new BlueClassObject(this, programInterpreter.getClass(string.toString()));
        return null;
    }
}
