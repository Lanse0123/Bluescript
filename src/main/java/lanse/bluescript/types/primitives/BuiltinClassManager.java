
package lanse.bluescript.types.primitives;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.gametypes.gui.WindowClass;
import lanse.bluescript.types.gametypes.textures.TextureKeyClass;
import lanse.bluescript.types.primitives.bool.BoolClass;
import lanse.bluescript.types.primitives.lagtester.LagTesterClass;
import lanse.bluescript.types.primitives.list.BlueListClass;
import lanse.bluescript.types.primitives.map.BlueMapClass;
import lanse.bluescript.types.primitives.map.BlueMapPoolClass;
import lanse.bluescript.types.primitives.numbers.*;
import lanse.bluescript.types.primitives.string.BlueStringClass;
import lanse.bluescript.types.primitives.threads.BlueThreadClass;
import lanse.bluescript.types.primitives.threads.BlueThreadPoolClass;
import lanse.bluescript.types.stack.BlueStackClass;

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

    private static final BoolClass boolClass = new BoolClass();
    private static final BlueStringClass stringClass = new BlueStringClass();
    private static final SignalClass signalClass = new SignalClass();
    private static final F32Class f32Class = new F32Class();
    private static final F64Class f64Class = new F64Class();
    private static final I32Class i32Class = new I32Class();
    private static final I64Class i64Class = new I64Class();
    private static final U8Class u8Class = new U8Class();
    private static final U32Class u32Class = new U32Class();
    private static final U64Class u64Class = new U64Class();
    private static final BigIntClass bigIntClass = new BigIntClass();
    private static final BigDubClass bigDubClass = new BigDubClass();
    private static final BlueListClass blueListClass = new BlueListClass();
    private static final BlueMapClass blueMapClass = new BlueMapClass();
    private static final BlueMapPoolClass blueMapPoolClass = new BlueMapPoolClass();
    private static final LagTesterClass lagTesterClass = new LagTesterClass();
    private static final BlueThreadClass blueThreadClass;
    private static final BlueThreadPoolClass blueThreadPoolClass;
    private static final TextureKeyClass textureKeyClass;
    private static final BlueStackClass blueStackClass;
    private static final WindowClass windowClass;

    static {
        //Level 0 classes: no dependencies
        registerClasses(boolClass, stringClass, signalClass, f32Class, f64Class, i32Class, i64Class, u8Class,
                u32Class, u64Class, new SignalClass(), bigIntClass, bigDubClass, blueListClass,
                blueMapClass, blueMapPoolClass, lagTesterClass
        );
        //Level 1 classes: can only depend on level 0 classes
        textureKeyClass = new TextureKeyClass();
        blueStackClass = new BlueStackClass();
        windowClass = new WindowClass();
        blueThreadClass = new BlueThreadClass();
        blueThreadPoolClass = new BlueThreadPoolClass();
        registerClasses(textureKeyClass, blueStackClass, windowClass, blueThreadClass, blueThreadPoolClass);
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

    public static boolean hasClass(String name) {
        if (typeAliases.containsKey(name)) {
            name = typeAliases.get(name);
        }

        return classes.containsKey(name);
    }

    public static String normalizeType(String name) {
        return BuiltinClassManager.typeAliases.getOrDefault(name, name);
    }

    public static BlueStringClass getStringClass() {
        return stringClass;
    }

    public static BlueThreadClass getThreadClass() {
        return blueThreadClass;
    }

    public static BlueThreadPoolClass getThreadPoolClass() {
        return blueThreadPoolClass;
    }

    public static BoolClass getBoolClass() {
        return boolClass;
    }

    public static SignalClass getSignalClass() {
        return signalClass;
    }

    public static F32Class getF32Class() {
        return f32Class;
    }

    public static F64Class getF64Class() {
        return f64Class;
    }

    public static I32Class getI32Class() {
        return i32Class;
    }

    public static I64Class getI64Class() {
        return i64Class;
    }

    public static U8Class getU8Class() {
        return u8Class;
    }

    public static U32Class getU32Class() {
        return u32Class;
    }

    public static U64Class getU64Class() {
        return u64Class;
    }

    public static BigIntClass getBigIntClass() {
        return bigIntClass;
    }

    public static BigDubClass getBigDubClass() {
        return bigDubClass;
    }

    public static BlueListClass getBlueListClass() {
        return blueListClass;
    }

    public static BlueMapClass getBlueMapClass() {
        return blueMapClass;
    }

    public static BlueMapPoolClass getBlueMapPoolClass() {
        return blueMapPoolClass;
    }

    public static TextureKeyClass getTextureKeyClass() {
        return textureKeyClass;
    }

    public static WindowClass getWindowClass() {
        return windowClass;
    }

    public static LagTesterClass getLagTesterClass() {
        return lagTesterClass;
    }

    public static BlueStackClass getBlueStackClass() {
        return blueStackClass;
    }
}
