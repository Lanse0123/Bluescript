package lanse.bluescript.types.primitives;

import lanse.bluescript.BlueProgramInterpreter;
import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.stack.BlueStackClass;
import lanse.bluescript.types.user.BlueEnumClass;
import lanse.bluescript.types.user.BlueEnumObject;
import lanse.bluescript.types.user.BluescriptClass;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueClassObject;
import lanse.bluescript.types.BlueClassObjectClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.gametypes.textures.TextureKeyClass;
import lanse.bluescript.types.primitives.bool.Bool;
import lanse.bluescript.types.primitives.bool.BoolClass;
import lanse.bluescript.types.primitives.lagtester.LagTesterClass;
import lanse.bluescript.types.primitives.list.BlueList;
import lanse.bluescript.types.primitives.list.BlueListClass;
import lanse.bluescript.types.primitives.map.BlueMap;
import lanse.bluescript.types.primitives.map.BlueMapClass;
import lanse.bluescript.types.primitives.map.BlueMapPool;
import lanse.bluescript.types.primitives.map.BlueMapPoolClass;
import lanse.bluescript.types.primitives.numbers.*;
import lanse.bluescript.types.primitives.string.BlueString;
import lanse.bluescript.types.primitives.string.BlueStringClass;
import lanse.bluescript.types.primitives.threads.BlueThreadClass;
import lanse.bluescript.types.primitives.threads.BlueThreadPoolClass;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClassManager {
    private final Map<String, BlueEnumClass> enums = new HashMap<>();
    private final Map<String, BlueClass> classes = new HashMap<>();
    private final BlueClassObjectClass classObjectClass;
    private final BoolClass boolClass = new BoolClass();
    private final BlueStringClass stringClass = new BlueStringClass();
    private final F32Class f32Class = new F32Class();
    private final F64Class f64Class = new F64Class();
    private final I32Class i32Class = new I32Class();
    private final I64Class i64Class = new I64Class();
    private final U8Class u8Class = new U8Class();
    private final BigIntClass bigIntClass = new BigIntClass();
    private final BigDubClass bigDubClass = new BigDubClass();
    private final BlueListClass blueListClass = new BlueListClass();
    private final BlueMapClass blueMapClass = new BlueMapClass();
    private final BlueMapPoolClass blueMapPoolClass = new BlueMapPoolClass();
    private final BlueThreadClass blueThreadClass = new BlueThreadClass();

    private final Map<String, String> typeAliases = Map.of(
            "byte", "u8",
            "int", "i32",
            "long", "i64",
            "float", "f32",
            "double", "f64"
    );

    public ClassManager(BlueProgramInterpreter programInterpreter) {
        classObjectClass = new BlueClassObjectClass(programInterpreter);
        registerClasses(
                classObjectClass,
                boolClass, stringClass,
                f32Class, f64Class,
                i32Class, i64Class,
                u8Class,
                new U32Class(), new U64Class(),
                new SignalClass(),
                bigIntClass, bigDubClass,
                blueListClass, blueMapClass, blueMapPoolClass,
                new LagTesterClass(), blueThreadClass, new BlueThreadPoolClass(blueThreadClass),
                new TextureKeyClass(new BuiltinClassGetter(this)),
                new BlueStackClass()
        );
    }

    private void registerClasses(BlueClass... blueClasses) {
        for (BlueClass blueClass : blueClasses) {
            classes.put(blueClass.getName(), blueClass);
        }
    }

    //Don't call from outside BlueProgramInterpreter, since we need to make sure the class is loaded
    public BlueObject createObject(String objectClass, List<BlueObject> args) throws UnlocatedBlueScriptException {
        if (!classes.containsKey(objectClass)) {
            throw BlueScriptInterpreter.error("Unknown class " + objectClass);
        }
        return classes.get(objectClass).newInstance(args, null);
    }

    public BlueEnumObject createEnumObject(String enumClass, String variant, List<BlueObject> args) throws UnlocatedBlueScriptException {
        if (!enums.containsKey(enumClass)) {
            throw BlueScriptInterpreter.error("Unknown class " + enumClass);
        }
        return enums.get(enumClass).createEnum(variant, args);
    }

    public BlueClassObject createClassObject(String objectClass) {
        return classObjectClass.createClassObject(getClass(objectClass));
    }

    public BlueClass getClass(String type) {
        //TODO: handle generic over var (i.e. List<var>)
        if (typeAliases.containsKey(type)) {
            type = typeAliases.get(type);
        }
        if (type.equals("void")) {
            return null;
        }
        BlueClass clazz = classes.get(type);
        if (clazz == null) {
            throw new RuntimeException("Unable to find class " + type);
        }
        return clazz;
    }

    public BuiltinCreator builtinCreator() {
        return new BuiltinCreator(this);
    }

    public BuiltinClassGetter builtinClassGetter() {
        return new BuiltinClassGetter(this);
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
        private final ClassManager classManager;

        private BuiltinClassGetter(ClassManager classManager) {
            this.classManager = classManager;
        }

        public BlueStringClass getStringClass() {
            return classManager.stringClass;
        }

        public BlueThreadClass getThreadClass() {
            return classManager.blueThreadClass;
        }
    }

    public static class BuiltinCreator {
        private final ClassManager classManager;
        private BuiltinCreator(ClassManager classManager) {
            this.classManager = classManager;
        }

        public BlueString builtinString(String text) {
            return classManager.stringClass.string(text);
        }

        public F32 builtinF32(float value) {
            return classManager.f32Class.builtin(value);
        }

        public F64 builtinF64(double value) {
            return classManager.f64Class.builtin(value);
        }

        public I32 builtinI32(int value) {
            return classManager.i32Class.builtin(value);
        }

        public I64 builtinI64(long value) {
            return classManager.i64Class.builtin(value);
        }

        public U8 builtinU8(byte value) {
            return classManager.u8Class.builtin(value);
        }

        public BigInt builtinBigInteger(BigInteger value) {
            return classManager.bigIntClass.builtin(value);
        }

        public BigDub builtinBigDub(BigDecimal value) {
            return classManager.bigDubClass.builtin(value);
        }

        public Bool builtinBool(boolean value) {
            return classManager.boolClass.builtin(value);
        }

        public BlueList builtinList(List<BlueObject> list) {
            return classManager.blueListClass.newInstance(list, null);
        }

        public BlueMap builtinMap(Map<BlueObject, BlueObject> values) {
            return classManager.blueMapClass.newMap(values);
        }

        public BlueMapPool builtinMapPool(Map<BlueObject, BlueList> values) {
            return classManager.blueMapPoolClass.newPool(values);
        }
    }
}
