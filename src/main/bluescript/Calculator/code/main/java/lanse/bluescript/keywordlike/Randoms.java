package lanse.bluescript.keywordlike;

import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.Signal;
import lanse.bluescript.types.primitives.numbers.*;

import java.util.Locale;
import java.util.Random;
import java.util.function.Supplier;

public enum Randoms {
    SIGNAL(() -> new lanse.bluescript.types.primitives.numbers.Signal((byte) RandomContainer.RANDOM.nextInt(Signal.MAX_VALUE + 1))),
    BYTE(() -> new U8((byte) RandomContainer.RANDOM.nextInt(Byte.MAX_VALUE + 1))),
    //TODO: need class
//    SHORT(() -> new I16(RandomContainer.RANDOM.nextInt(Short.MAX_VALUE + 1))),
    INT(() -> new I32(RandomContainer.RANDOM.nextInt())),
    LONG(() -> new I64(RandomContainer.RANDOM.nextLong())),
    FLOAT(() -> new F32(RandomContainer.RANDOM.nextFloat())),
    DOUBLE(() -> new F64(RandomContainer.RANDOM.nextDouble()));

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
