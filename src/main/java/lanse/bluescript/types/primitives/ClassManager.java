
package lanse.bluescript.types.primitives;

import lanse.bluescript.BlueProgramInterpreter;
import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueClassObject;
import lanse.bluescript.types.BlueClassObjectClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.bool.Bool;
import lanse.bluescript.types.primitives.list.BlueList;
import lanse.bluescript.types.primitives.map.BlueMap;
import lanse.bluescript.types.primitives.map.BlueMapPool;
import lanse.bluescript.types.primitives.numbers.*;
import lanse.bluescript.types.primitives.string.BlueString;
import lanse.bluescript.types.primitives.string.BlueStringClass;
import lanse.bluescript.types.primitives.threads.BlueThreadClass;
import lanse.bluescript.types.user.BlueEnumClass;
import lanse.bluescript.types.user.BlueEnumObject;
import lanse.bluescript.types.user.BluescriptClass;

import java.math.BigDecimal;
import java.math.BigInteger;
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

    // Don't call from outside BlueProgramInterpreter, since we need to make sure the class is loaded.
    public BlueObject createObject(String objectClass, List<BlueObject> args) throws UnlocatedBlueScriptException {
        BlueClass clazz = findClass(objectClass);

        if (clazz == null) {
            throw BlueScriptInterpreter.error("Unknown class " + objectClass);
        }

        return clazz.newInstance(args, null);
    }

    public BlueEnumObject createEnumObject(String enumClass, String variant, List<BlueObject> args) throws UnlocatedBlueScriptException {
        BlueEnumClass clazz = enums.get(enumClass);

        if (clazz == null) {
            throw BlueScriptInterpreter.error("Unknown class " + enumClass);
        }

        return clazz.createEnum(variant, args);
    }

    public BlueClassObject createClassObject(String objectClass) {
        return classObjectClass.createClassObject(getClass(objectClass));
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

    public BuiltinCreator builtinCreator() {
        return new BuiltinCreator();
    }

    public BuiltinClassGetter builtinClassGetter() {
        return new BuiltinClassGetter();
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

    public static class BuiltinClassGetter {

        public BlueStringClass getStringClass() {
            return BuiltinClassManager.getStringClass();
        }

        public BlueThreadClass getThreadClass() {
            return BuiltinClassManager.getThreadClass();
        }
    }

    public static class BuiltinCreator {

        private BuiltinCreator() {}

        public BlueString builtinString(String text) {
            return BuiltinClassManager.getStringClass().string(text);
        }

        public F32 builtinF32(float value) {
            return BuiltinClassManager.getF32Class().builtin(value);
        }

        public F64 builtinF64(double value) {
            return BuiltinClassManager.getF64Class().builtin(value);
        }

        public I32 builtinI32(int value) {
            return BuiltinClassManager.getI32Class().builtin(value);
        }

        public I64 builtinI64(long value) {
            return BuiltinClassManager.getI64Class().builtin(value);
        }

        public U8 builtinU8(byte value) {
            return BuiltinClassManager.getU8Class().builtin(value);
        }

        public BigInt builtinBigInteger(BigInteger value) {
            return BuiltinClassManager.getBigIntClass().builtin(value);
        }

        public BigDub builtinBigDub(BigDecimal value) {
            return BuiltinClassManager.getBigDubClass().builtin(value);
        }

        public Bool builtinBool(boolean value) {
            return BuiltinClassManager.getBoolClass().builtin(value);
        }

        public BlueList builtinList(List<BlueObject> list) {
            return BuiltinClassManager.getBlueListClass().newInstance(list, null);
        }

        public BlueMap builtinMap(Map<BlueObject, BlueObject> values) {
            return BuiltinClassManager.getBlueMapClass().newMap(values);
        }

        public BlueMapPool builtinMapPool(Map<BlueObject, BlueList> values) {
            return BuiltinClassManager.getBlueMapPoolClass().newPool(values);
        }
    }
}
