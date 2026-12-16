
package lanse.bluescript.types.primitives;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.PrivilegedBlueClass;
import lanse.bluescript.types.gametypes.gui.Window;
import lanse.bluescript.types.gametypes.textures.TextureKey;
import lanse.bluescript.types.primitives.bool.Bool;
import lanse.bluescript.types.primitives.lagtester.LagTester;
import lanse.bluescript.types.primitives.list.BlueList;
import lanse.bluescript.types.primitives.map.BlueMap;
import lanse.bluescript.types.primitives.map.BlueMapPool;
import lanse.bluescript.types.primitives.numbers.*;
import lanse.bluescript.types.primitives.string.BlueString;
import lanse.bluescript.types.primitives.threads.BlueThread;
import lanse.bluescript.types.primitives.threads.BlueThreadPool;
import lanse.bluescript.types.stack.BlueStack;

import java.util.HashMap;
import java.util.Map;

public final class BuiltinClassManager {

    public static final Map<String, String> typeAliases = Map.of(
            "byte", "u8",
            "int", "i32",
            "long", "i64",
            "float", "f32",
            "double", "f64"
    );

    private static final Map<String, BlueClass> classes = new HashMap<>();

    private static final PrivilegedBlueClass boolClass = new PrivilegedBlueClass("boolean", Bool.class);
    private static final PrivilegedBlueClass stringClass = new PrivilegedBlueClass("string", BlueString.class);
    private static final PrivilegedBlueClass signalClass = new PrivilegedBlueClass("signal", Signal.class);
    private static final PrivilegedBlueClass f32Class = new PrivilegedBlueClass("f32", F32.class);
    private static final PrivilegedBlueClass f64Class = new PrivilegedBlueClass("f64", F64.class);
    private static final PrivilegedBlueClass i32Class = new PrivilegedBlueClass("i32", I32.class);
    private static final PrivilegedBlueClass i64Class = new PrivilegedBlueClass("i64", I64.class);
    private static final PrivilegedBlueClass u8Class = new PrivilegedBlueClass("u8", U8.class);
    private static final PrivilegedBlueClass u32Class = new PrivilegedBlueClass("u32", U32.class);
    private static final PrivilegedBlueClass u64Class = new PrivilegedBlueClass("u64", U64.class);
    private static final PrivilegedBlueClass bigIntClass = new PrivilegedBlueClass("bigint", BigInt.class);
    private static final PrivilegedBlueClass bigDubClass = new PrivilegedBlueClass("bigdub", BigDub.class);
    private static final PrivilegedBlueClass blueListClass = new PrivilegedBlueClass("list", BlueList.class);
    private static final PrivilegedBlueClass blueMapClass = new PrivilegedBlueClass("hashmap", BlueMap.class);
    private static final PrivilegedBlueClass blueMapPoolClass = new PrivilegedBlueClass("hashpool", BlueMapPool.class);
    private static final PrivilegedBlueClass lagTesterClass;
    private static final PrivilegedBlueClass blueThreadClass;
    private static final PrivilegedBlueClass blueThreadPoolClass;
    private static final PrivilegedBlueClass textureKeyClass;
    private static final PrivilegedBlueClass blueStackClass;
    private static final PrivilegedBlueClass windowClass;

    static {
        //Level 0 classes: no dependencies
        registerClasses(boolClass, stringClass, signalClass, f32Class, f64Class, i32Class, i64Class, u8Class,
                u32Class, u64Class, bigIntClass, bigDubClass, blueListClass,
                blueMapClass, blueMapPoolClass
        );
        //Level 1 classes: can only depend on level 0 classes
        lagTesterClass = new PrivilegedBlueClass("lagtest", LagTester.class);
        textureKeyClass = new PrivilegedBlueClass("TextureKey", TextureKey.class);
        blueStackClass = new PrivilegedBlueClass("Stack", BlueStack.class);
        windowClass = new PrivilegedBlueClass("Window", Window.class);
        blueThreadClass = new PrivilegedBlueClass("thread", BlueThread.class);
        blueThreadPoolClass = new PrivilegedBlueClass("threadpool", BlueThreadPool.class);
        registerClasses(lagTesterClass, textureKeyClass, blueStackClass, windowClass, blueThreadClass, blueThreadPoolClass);
        //TODO: how to have self-referential privileged classes?
    }

    private static void registerClasses(BlueClass... blueClasses) {
        for (BlueClass blueClass : blueClasses) {
            classes.put(blueClass.getName(), blueClass);
        }
    }

    public static BlueClass getClass(String name) {
        if (typeAliases.containsKey(name)) {
            name = typeAliases.get(name);
        }

        return classes.get(name);
    }

    public static String normalizeType(String name) {
        return BuiltinClassManager.typeAliases.getOrDefault(name, name);
    }

    public static PrivilegedBlueClass getStringClass() {
        return stringClass;
    }

    public static PrivilegedBlueClass getThreadClass() {
        return blueThreadClass;
    }

    public static PrivilegedBlueClass getThreadPoolClass() {
        return blueThreadPoolClass;
    }

    public static PrivilegedBlueClass getBoolClass() {
        return boolClass;
    }

    public static PrivilegedBlueClass getSignalClass() {
        return signalClass;
    }

    public static PrivilegedBlueClass getF32Class() {
        return f32Class;
    }

    public static PrivilegedBlueClass getF64Class() {
        return f64Class;
    }

    public static PrivilegedBlueClass getI32Class() {
        return i32Class;
    }

    public static PrivilegedBlueClass getI64Class() {
        return i64Class;
    }

    public static PrivilegedBlueClass getU8Class() {
        return u8Class;
    }

    public static PrivilegedBlueClass getU32Class() {
        return u32Class;
    }

    public static PrivilegedBlueClass getU64Class() {
        return u64Class;
    }

    public static PrivilegedBlueClass getBigIntClass() {
        return bigIntClass;
    }

    public static PrivilegedBlueClass getBigDubClass() {
        return bigDubClass;
    }

    public static PrivilegedBlueClass getBlueListClass() {
        return blueListClass;
    }

    public static PrivilegedBlueClass getBlueMapClass() {
        return blueMapClass;
    }

    public static PrivilegedBlueClass getBlueMapPoolClass() {
        return blueMapPoolClass;
    }

    public static PrivilegedBlueClass getTextureKeyClass() {
        return textureKeyClass;
    }

    public static PrivilegedBlueClass getWindowClass() {
        return windowClass;
    }

    public static PrivilegedBlueClass getLagTesterClass() {
        return lagTesterClass;
    }

    public static PrivilegedBlueClass getBlueStackClass() {
        return blueStackClass;
    }
}
