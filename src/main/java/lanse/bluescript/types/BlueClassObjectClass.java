package lanse.bluescript.types;

import lanse.bluescript.BlueProgramInterpreter;
import lanse.bluescript.types.primitives.ClassManager;

import java.util.Map;

public class BlueClassObjectClass extends BlueClass {
    private final BlueProgramInterpreter programInterpreter;

    public BlueClassObjectClass(BlueProgramInterpreter programInterpreter) {
        //TODO: I'm fairly sure this is horribly wrong
        super("class", BlueClassObject.class, new MethodSet("", Map.of()));
        this.programInterpreter = programInterpreter;
    }

    public BlueClassObject createClassObject(ClassManager classManager, BlueClass clazz) {
        return new BlueClassObject(classManager, clazz);
    }
}
