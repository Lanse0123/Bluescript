
package lanse.bluescript.types.primitives;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.PrivilegedBlueClass;
import lanse.bluescript.types.gametypes.textures.TextureKey;
import lanse.bluescript.types.graphics.BlueGraphics;
import lanse.bluescript.types.graphics.BluePanel;
import lanse.bluescript.types.graphics.BlueWindow;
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

    private static final Map<String, BlueClass> classes = new HashMap<>();

    private static final PrivilegedBlueClass boolClass = new PrivilegedBlueClass("boolean", Bool.class);
    private static final PrivilegedBlueClass stringClass = new PrivilegedBlueClass("string", BlueString.class);
    private static final PrivilegedBlueClass signalClass = new PrivilegedBlueClass("signal", Signal.class);
    private static final PrivilegedBlueClass floatClass = new PrivilegedBlueClass("float", BlueFloat.class);
    private static final PrivilegedBlueClass doubleClass = new PrivilegedBlueClass("double", BlueDouble.class);
    private static final PrivilegedBlueClass byteClass = new PrivilegedBlueClass("byte", BlueByte.class);
    private static final PrivilegedBlueClass shortClass = new PrivilegedBlueClass("short", BlueShort.class);
    private static final PrivilegedBlueClass intClass = new PrivilegedBlueClass("int", BlueInt.class);
    private static final PrivilegedBlueClass longClass = new PrivilegedBlueClass("long", BlueLong.class);
    private static final PrivilegedBlueClass uByteClass = new PrivilegedBlueClass("ubyte", BlueUnsignedByte.class);
    private static final PrivilegedBlueClass uShortClass = new PrivilegedBlueClass("ushort", BlueUnsignedShort.class);
    private static final PrivilegedBlueClass uIntClass = new PrivilegedBlueClass("uint", BlueUnsignedInt.class);
    private static final PrivilegedBlueClass uLongClass = new PrivilegedBlueClass("ulong", BlueUnsignedLong.class);
    private static final PrivilegedBlueClass bigIntClass = new PrivilegedBlueClass("bigint", BigInt.class);
    private static final PrivilegedBlueClass bigDubClass = new PrivilegedBlueClass("bigdub", BigDub.class);
    private static final PrivilegedBlueClass blueListClass = new PrivilegedBlueClass("list", BlueList.class);
    private static final PrivilegedBlueClass blueMapClass = new PrivilegedBlueClass("hashmap", BlueMap.class);
    private static final PrivilegedBlueClass blueMapPoolClass = new PrivilegedBlueClass("hashpool", BlueMapPool.class);
    private static final PrivilegedBlueClass lagTesterClass;
    private static final PrivilegedBlueClass threadClass;
    private static final PrivilegedBlueClass threadPoolClass;
    private static final PrivilegedBlueClass textureKeyClass;
    private static final PrivilegedBlueClass stackClass;
    private static final PrivilegedBlueClass windowClass;
    private static final PrivilegedBlueClass graphicsClass;
    private static final PrivilegedBlueClass panelClass;

    static {
        //Level 0 classes: no dependencies
        registerClasses(boolClass, stringClass, signalClass, floatClass, doubleClass,
                byteClass, shortClass, intClass, longClass,
                uByteClass, uShortClass, uIntClass, uLongClass,
                bigIntClass, bigDubClass,
                blueListClass, blueMapClass, blueMapPoolClass
        );

        //Level 1 classes: can only depend on level 0 classes
        lagTesterClass = new PrivilegedBlueClass("lagtest", LagTester.class);
        textureKeyClass = new PrivilegedBlueClass("TextureKey", TextureKey.class);
        stackClass = new PrivilegedBlueClass("Stack", BlueStack.class);
        windowClass = new PrivilegedBlueClass("Window", BlueWindow.class);
        graphicsClass = new PrivilegedBlueClass("Graphics", BlueGraphics.class);
        panelClass = new PrivilegedBlueClass("Panel", BluePanel.class);
        threadClass = new PrivilegedBlueClass("thread", BlueThread.class);
        threadPoolClass = new PrivilegedBlueClass("threadpool", BlueThreadPool.class);
        registerClasses(lagTesterClass, textureKeyClass, stackClass, windowClass, threadClass, threadPoolClass, graphicsClass);
        //TODO: how to have self-referential privileged classes?
    }

    private static void registerClasses(BlueClass... blueClasses) {
        for (BlueClass blueClass : blueClasses) {
            classes.put(blueClass.getName(), blueClass);
        }
    }

    public static BlueClass getClass(String name) {
        return classes.get(name);
    }

    public static PrivilegedBlueClass getStringClass() {
        return stringClass;
    }

    public static PrivilegedBlueClass getThreadClass() {
        return threadClass;
    }

    public static PrivilegedBlueClass getThreadPoolClass() {
        return threadPoolClass;
    }

    public static PrivilegedBlueClass getBoolClass() {
        return boolClass;
    }

    public static PrivilegedBlueClass getSignalClass() {
        return signalClass;
    }

    public static PrivilegedBlueClass getFloatClass() {
        return floatClass;
    }

    public static PrivilegedBlueClass getDoubleClass() {
        return doubleClass;
    }

    public static PrivilegedBlueClass getByteClass() {
        return byteClass;
    }

    public static PrivilegedBlueClass getShortClass() {
        return shortClass;
    }

    public static PrivilegedBlueClass getIntClass() {
        return intClass;
    }

    public static PrivilegedBlueClass getLongClass() {
        return longClass;
    }

    public static PrivilegedBlueClass getUByteClass() {
        return uByteClass;
    }

    public static PrivilegedBlueClass getUShortClass() {
        return uShortClass;
    }

    public static PrivilegedBlueClass getUIntClass() {
        return uIntClass;
    }

    public static PrivilegedBlueClass getULongClass() {
        return uLongClass;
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

    public static PrivilegedBlueClass getGraphicsClass() {
        return graphicsClass;
    }

    public static PrivilegedBlueClass getLagTesterClass() {
        return lagTesterClass;
    }

    public static PrivilegedBlueClass getStackClass() {
        return stackClass;
    }

    public static BlueClass getPanelClass() {
        return panelClass;
    }
}
