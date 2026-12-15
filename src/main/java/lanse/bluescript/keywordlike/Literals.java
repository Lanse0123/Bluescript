package lanse.bluescript.keywordlike;

import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinCreator;

import java.util.Random;
import java.util.function.Supplier;

public enum Literals {
    TRUE("true", () -> BuiltinCreator.builtinBool(true)),
    FALSE("false", () -> BuiltinCreator.builtinBool(false)),
    MAYBE("maybe", () -> BuiltinCreator.builtinBool(RandomContainer.RANDOM.nextBoolean())),
    PROBABLY("probably", () -> BuiltinCreator.builtinBool(RandomContainer.RANDOM.nextInt(100) < 95)),
    UNLIKELY("unlikely", () -> BuiltinCreator.builtinBool(RandomContainer.RANDOM.nextInt(100) > 95)),
    NULL("null", () -> null),
    UNDEFINED("undefined", () -> null),
    PI("PI", () -> BuiltinCreator.builtinF64(Math.PI)),
    E("E", () -> BuiltinCreator.builtinF64(Math.E)),
    TAU("TAU", () -> BuiltinCreator.builtinF64(Math.TAU));

    private static class RandomContainer {
        private static final Random RANDOM = new Random();
    }

    Literals(String name, Supplier<BlueObject> supplier) {
        this.name = name;
        this.supplier = supplier;
    }

    public final String name;
    public final Supplier<BlueObject> supplier;
}
