
package lanse.bluescript.types;

import lanse.bluescript.types.builtin.*;
import lanse.bluescript.types.builtin.brainfart.BlueBrainFuck;
import lanse.bluescript.types.builtin.numeric.*;
import lanse.bluescript.types.builtin.numeric.Signal;

import java.util.HashMap;
import java.util.Map;

public final class BuiltinClassManager {

    private static final Map<String, BlueClass> classes = new HashMap<>();
    //TODO: literally only needed for the bridge, can we disable otherwise?
    private static final Map<Class<? extends BlueObject>, String> names = new HashMap<>();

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
    public static final PrivilegedBlueClass dateClass;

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
        dateClass = new PrivilegedBlueClass("Date", BlueDate.class);
        registerClasses(lagTesterClass, textureKeyClass, stackClass, threadClass, threadPoolClass, graphicsClass, brainFartClass, dateClass);
        initializeClasses(lagTesterClass, textureKeyClass, stackClass, threadClass, threadPoolClass, graphicsClass, brainFartClass, dateClass);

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
                names.put(blueClass.objectClass(), blueClass.getName());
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

    public static String getObjectClassName(Class<? extends BlueObject> object) {
        return names.get(object);
    }
}
