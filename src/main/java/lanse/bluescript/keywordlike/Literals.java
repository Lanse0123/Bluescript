package lanse.bluescript.keywordlike;

import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.ClassManager;

import java.util.Random;
import java.util.function.Supplier;

public enum Literals {
    TRUE("true", () -> ClassManager.BuiltinCreator.builtinBool(true)),
    FALSE("false", () -> ClassManager.BuiltinCreator.builtinBool(false)),
    MAYBE("maybe", () -> ClassManager.BuiltinCreator.builtinBool(RandomContainer.RANDOM.nextBoolean())),
    PROBABLY("probably", () -> ClassManager.BuiltinCreator.builtinBool(RandomContainer.RANDOM.nextInt(100) < 95)),
    UNLIKELY("unlikely", () -> ClassManager.BuiltinCreator.builtinBool(RandomContainer.RANDOM.nextInt(100) > 95)),
    NULL("null", () -> null),
    UNDEFINED("undefined", () -> null),
    PI("PI", () -> ClassManager.BuiltinCreator.builtinF64(Math.PI)),
    E("E", () -> ClassManager.BuiltinCreator.builtinF64(Math.E)),
    TAU("TAU", () -> ClassManager.BuiltinCreator.builtinF64(Math.TAU));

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
