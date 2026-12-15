package lanse.bluescript.types;

import lanse.bluescript.BlueProgramInterpreter;
import lanse.bluescript.types.primitives.ClassManager;

public class BlueClassObjectClass extends BlueClass {
    private final BlueProgramInterpreter programInterpreter;

    public BlueClassObjectClass(BlueProgramInterpreter programInterpreter) {
        super("class", BlueClassObject.class);
        this.programInterpreter = programInterpreter;
    }

    public BlueClassObject createClassObject(ClassManager classManager, BlueClass clazz) {
        return new BlueClassObject(classManager, clazz);
    }

}
