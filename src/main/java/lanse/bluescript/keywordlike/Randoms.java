package lanse.bluescript.keywordlike;

import lanse.bluescript.Signal;

import java.util.Locale;
import java.util.Random;
import java.util.function.Supplier;

public enum Randoms {
    SIGNAL(() -> RandomContainer.RANDOM.nextInt(Signal.MAX_VALUE + 1)),
    BYTE(() -> RandomContainer.RANDOM.nextInt(Byte.MAX_VALUE + 1)),
    SHORT(() -> RandomContainer.RANDOM.nextInt(Short.MAX_VALUE + 1)),
    INT(RandomContainer.RANDOM::nextInt),
    LONG(RandomContainer.RANDOM::nextLong),
    FLOAT(RandomContainer.RANDOM::nextFloat),
    DOUBLE(RandomContainer.RANDOM::nextDouble);

    private static class RandomContainer {
        private static final Random RANDOM = new Random();
    }

    Randoms(Supplier<Object> supplier) {
        this.name = "random" + name().toLowerCase(Locale.ROOT);
        this.supplier = supplier;
    }

    public final String name;
    public final Supplier<Object> supplier;
}
