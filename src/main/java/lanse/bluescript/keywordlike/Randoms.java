package lanse.bluescript.keywordlike;

import lanse.bluescript.Signal;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.ClassManager;

import java.util.Locale;
import java.util.Random;
import java.util.function.Function;
import java.util.function.Supplier;

public enum Randoms {
    SIGNAL((builtinCreator) -> builtinCreator.builtinF64(RandomContainer.RANDOM.nextInt(Signal.MAX_VALUE + 1))),
    BYTE((builtinCreator) -> builtinCreator.builtinF64(RandomContainer.RANDOM.nextInt(Byte.MAX_VALUE + 1))),
    SHORT((builtinCreator) -> builtinCreator.builtinF64(RandomContainer.RANDOM.nextInt(Short.MAX_VALUE + 1))),
    INT((builtinCreator) -> builtinCreator.builtinI32(RandomContainer.RANDOM.nextInt())),
    LONG((builtinCreator) -> builtinCreator.builtinI64(RandomContainer.RANDOM.nextLong())),
    FLOAT((builtinCreator) -> builtinCreator.builtinF32(RandomContainer.RANDOM.nextFloat())),
    DOUBLE((builtinCreator) -> builtinCreator.builtinF64(RandomContainer.RANDOM.nextDouble()));

    private static class RandomContainer {
        private static final Random RANDOM = new Random();
    }

    Randoms(Function<ClassManager.BuiltinCreator, BlueObject> supplier) {
        this.name = "random" + name().toLowerCase(Locale.ROOT);
        this.supplier = supplier;
    }

    public final String name;
    public final Function<ClassManager.BuiltinCreator, BlueObject> supplier;
}
