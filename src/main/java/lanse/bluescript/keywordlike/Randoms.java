package lanse.bluescript.keywordlike;

import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.Signal;
import lanse.bluescript.types.primitives.ClassManager;

import java.util.Locale;
import java.util.Random;
import java.util.function.Supplier;

public enum Randoms {
    SIGNAL(() -> ClassManager.BuiltinCreator.builtinF64(RandomContainer.RANDOM.nextInt(Signal.MAX_VALUE + 1))),
    BYTE(() -> ClassManager.BuiltinCreator.builtinF64(RandomContainer.RANDOM.nextInt(Byte.MAX_VALUE + 1))),
    SHORT(() -> ClassManager.BuiltinCreator.builtinF64(RandomContainer.RANDOM.nextInt(Short.MAX_VALUE + 1))),
    INT(() -> ClassManager.BuiltinCreator.builtinI32(RandomContainer.RANDOM.nextInt())),
    LONG(() -> ClassManager.BuiltinCreator.builtinI64(RandomContainer.RANDOM.nextLong())),
    FLOAT(() -> ClassManager.BuiltinCreator.builtinF32(RandomContainer.RANDOM.nextFloat())),
    DOUBLE(() -> ClassManager.BuiltinCreator.builtinF64(RandomContainer.RANDOM.nextDouble()));

    private static class RandomContainer {
        private static final Random RANDOM = new Random();
    }

    Randoms(Supplier<BlueObject> supplier) {
        this.name = "random" + name().toLowerCase(Locale.ROOT);
        this.supplier = supplier;
    }

    public final String name;
    public final Supplier<BlueObject> supplier;
}
