
package lanse.bluescript.types.primitives;

import lanse.bluescript.BlueProgramInterpreter;
import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueClassObject;
import lanse.bluescript.types.BlueClassObjectClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.user.BlueEnumClass;
import lanse.bluescript.types.user.BlueEnumObject;
import lanse.bluescript.types.user.BluescriptClass;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClassManager {

    private final Map<String, BlueEnumClass> enums = new HashMap<>();
    private final Map<String, BlueClass> classes = new HashMap<>();

    private final BlueClassObjectClass classObjectClass;

    public ClassManager(BlueProgramInterpreter programInterpreter) {
        classObjectClass = new BlueClassObjectClass(programInterpreter);
    }

    public BlueEnumObject createEnumObject(String enumClass, String variant, List<BlueObject> args) throws UnlocatedBlueScriptException {
        BlueEnumClass clazz = enums.get(enumClass);

        if (clazz == null) {
            throw BlueScriptInterpreter.error("Unknown class " + enumClass);
        }

        return clazz.createEnum(variant, args);
    }

    public BlueClassObject createClassObject(String objectClass) {
        return classObjectClass.createClassObject(this, getClass(objectClass));
    }

    public BlueClassObject createClassObject(BlueClass objectClass) {
        return classObjectClass.createClassObject(this, objectClass);
    }

    //TODO: handle generic over var (i.e. List<var>)
    public BlueClass getClass(String type) {
        if (type.equals("void")) {
            return null;
        }

        BlueClass clazz = findClass(type);

        if (clazz == null) {
            throw new RuntimeException("Unable to find class " + type);
        }
        return clazz;
    }

    private BlueClass findClass(String type) {
        type = BuiltinClassManager.normalizeType(type);

        BlueClass builtin = BuiltinClassManager.getClass(type);

        if (builtin != null) {
            return builtin;
        }

        if (type.equals(classObjectClass.getName())) {
            return classObjectClass;
        }

        return classes.get(type);
    }

    public void addClass(String name, BluescriptClass bluescriptClass) {
        classes.putIfAbsent(name, bluescriptClass);
        String[] parts = name.split("\\.");
        if (parts.length >= 2 && parts[parts.length-1].equals(parts[parts.length-2])) {
            addClass(name.substring(0, name.lastIndexOf(".")), bluescriptClass);
        }
    }

    public void addEnum(String name, BlueEnumClass enumClass) {
        enums.putIfAbsent(name, enumClass);
        classes.putIfAbsent(name, enumClass);
        String[] parts = name.split("\\.");
        if (parts.length >= 2 && parts[parts.length-1].equals(parts[parts.length-2])) {
            addEnum(name.substring(0, name.lastIndexOf(".")), enumClass);
        }
    }

    public BlueClassObjectClass getClassObjectClass() {
        return classObjectClass;
    }

}
