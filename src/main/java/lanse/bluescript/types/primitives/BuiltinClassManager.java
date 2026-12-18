
package lanse.bluescript.types.primitives;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.PrivilegedBlueClass;
import lanse.bluescript.types.brainfart.BlueBrainFuck;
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

    //TODO - these all need to be loaded once so they arent null, then loaded a 2nd time so they will be in the class list
    public static final PrivilegedBlueClass boolClass = new PrivilegedBlueClass("boolean", Bool.class);
    public static final PrivilegedBlueClass intClass = new PrivilegedBlueClass("int", BlueInt.class);
    public static final PrivilegedBlueClass signalClass = new PrivilegedBlueClass("signal", Signal.class);
    public static final PrivilegedBlueClass floatClass = new PrivilegedBlueClass("float", BlueFloat.class);
    public static final PrivilegedBlueClass doubleClass = new PrivilegedBlueClass("double", BlueDouble.class);
    public static final PrivilegedBlueClass byteClass = new PrivilegedBlueClass("byte", BlueByte.class);
    public static final PrivilegedBlueClass shortClass = new PrivilegedBlueClass("short", BlueShort.class);
    public static final PrivilegedBlueClass longClass = new PrivilegedBlueClass("long", BlueLong.class);
    public static final PrivilegedBlueClass uByteClass = new PrivilegedBlueClass("ubyte", BlueUnsignedByte.class);
    public static final PrivilegedBlueClass uShortClass = new PrivilegedBlueClass("ushort", BlueUnsignedShort.class);
    public static final PrivilegedBlueClass uIntClass = new PrivilegedBlueClass("uint", BlueUnsignedInt.class);
    public static final PrivilegedBlueClass uLongClass = new PrivilegedBlueClass("ulong", BlueUnsignedLong.class);
    public static final PrivilegedBlueClass stringClass = new PrivilegedBlueClass("string", BlueString.class);
    public static final PrivilegedBlueClass bigIntClass = new PrivilegedBlueClass("bigint", BigInt.class);
    public static final PrivilegedBlueClass bigDubClass = new PrivilegedBlueClass("bigdub", BigDub.class);
    public static final PrivilegedBlueClass blueListClass = new PrivilegedBlueClass("list", BlueList.class);
    public static final PrivilegedBlueClass blueArrayClass = new PrivilegedBlueClass("array", BlueList.class);
    public static final PrivilegedBlueClass blueMapClass = new PrivilegedBlueClass("hashmap", BlueMap.class);
    public static final PrivilegedBlueClass blueMapPoolClass = new PrivilegedBlueClass("hashpool", BlueMapPool.class);
    public static final PrivilegedBlueClass lagTesterClass;
    public static final PrivilegedBlueClass threadClass;
    public static final PrivilegedBlueClass threadPoolClass;
    public static final PrivilegedBlueClass textureKeyClass;
    public static final PrivilegedBlueClass stackClass;
    public static final PrivilegedBlueClass brainFartClass;
    public static final PrivilegedBlueClass windowClass;
    public static final PrivilegedBlueClass graphicsClass;
    public static final PrivilegedBlueClass panelClass;

    static {
        //Level 0 classes: no dependencies
        registerClasses(boolClass, stringClass, signalClass, floatClass, doubleClass,
                byteClass, shortClass, intClass, longClass,
                uByteClass, uShortClass, uIntClass, uLongClass,
                bigIntClass, bigDubClass,
                blueListClass, blueArrayClass, blueMapClass, blueMapPoolClass
        );

        initializeClasses(boolClass, stringClass, signalClass, floatClass, doubleClass,
                byteClass, shortClass, intClass, longClass,
                uByteClass, uShortClass, uIntClass, uLongClass,
                bigIntClass, bigDubClass,
                blueListClass, blueArrayClass, blueMapClass, blueMapPoolClass
        );

        //Level 1 classes: can only depend on level 0 classes
        lagTesterClass = new PrivilegedBlueClass("lagtest", LagTester.class);
        textureKeyClass = new PrivilegedBlueClass("TextureKey", TextureKey.class);
        stackClass = new PrivilegedBlueClass("Stack", BlueStack.class);
        brainFartClass = new PrivilegedBlueClass("BrainFuck", BlueBrainFuck.class);
        graphicsClass = new PrivilegedBlueClass("Graphics", BlueGraphics.class);
        threadClass = new PrivilegedBlueClass("thread", BlueThread.class);
        threadPoolClass = new PrivilegedBlueClass("threadpool", BlueThreadPool.class);
        registerClasses(lagTesterClass, textureKeyClass, stackClass, threadClass, threadPoolClass, graphicsClass, brainFartClass);
        initializeClasses(lagTesterClass, textureKeyClass, stackClass, threadClass, threadPoolClass, graphicsClass, brainFartClass);

        //Level 2: this is ridiculous
        panelClass = new PrivilegedBlueClass("Panel", BluePanel.class);
        registerClasses(panelClass);
        initializeClasses(panelClass);

        //Level 3: please
        windowClass = new PrivilegedBlueClass("Window", BlueWindow.class);
        registerClasses(windowClass);
        initializeClasses(windowClass);
    }

    private static void registerClasses(BlueClass... blueClasses) {
        for (BlueClass blueClass : blueClasses) {
            if (blueClass != null) {
                classes.put(blueClass.getName(), blueClass);
            }
        }
    }

    private static void initializeClasses(PrivilegedBlueClass... blueClasses) {
        for (PrivilegedBlueClass blueClass : blueClasses) {
            if (blueClass != null) {
                blueClass.initialize();
            }
        }
    }

    public static BlueClass getClass(String name) {
        return classes.get(name);
    }
}
