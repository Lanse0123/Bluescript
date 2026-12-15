package lanse.bluescript.keywordlike;

import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.Signal;
import lanse.bluescript.types.primitives.BuiltinCreator;

import java.util.Locale;
import java.util.Random;
import java.util.function.Supplier;

public enum Randoms {
    SIGNAL(() -> BuiltinCreator.builtinF64(RandomContainer.RANDOM.nextInt(Signal.MAX_VALUE + 1))),
    BYTE(() -> BuiltinCreator.builtinF64(RandomContainer.RANDOM.nextInt(Byte.MAX_VALUE + 1))),
    SHORT(() -> BuiltinCreator.builtinF64(RandomContainer.RANDOM.nextInt(Short.MAX_VALUE + 1))),
    INT(() -> BuiltinCreator.builtinI32(RandomContainer.RANDOM.nextInt())),
    LONG(() -> BuiltinCreator.builtinI64(RandomContainer.RANDOM.nextLong())),
    FLOAT(() -> BuiltinCreator.builtinF32(RandomContainer.RANDOM.nextFloat())),
    DOUBLE(() -> BuiltinCreator.builtinF64(RandomContainer.RANDOM.nextDouble()));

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
