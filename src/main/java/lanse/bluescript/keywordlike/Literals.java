package lanse.bluescript.keywordlike;

import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.ClassManager;

import java.util.Random;
import java.util.function.Function;

public enum Literals {
    TRUE("true", (builtinCreator) -> builtinCreator.builtinBool(true)),
    FALSE("false", (builtinCreator) -> builtinCreator.builtinBool(false)),
    MAYBE("maybe", (builtinCreator) -> builtinCreator.builtinBool(RandomContainer.RANDOM.nextBoolean())),
    PROBABLY("probably", (builtinCreator) -> builtinCreator.builtinBool(RandomContainer.RANDOM.nextInt(100) < 95)),
    UNLIKELY("unlikely", (builtinCreator) -> builtinCreator.builtinBool(RandomContainer.RANDOM.nextInt(100) > 95)),
    NULL("null", (builtinCreator) -> null),
    UNDEFINED("undefined", (builtinCreator) -> null),
    PI("PI", (builtinCreator) -> builtinCreator.builtinF64(Math.PI)),
    E("E", (builtinCreator) -> builtinCreator.builtinF64(Math.E)),
    TAU("TAU", (builtinCreator) -> builtinCreator.builtinF64(Math.TAU));

    private static class RandomContainer {
        private static final Random RANDOM = new Random();
    }

    Literals(String name, Function<ClassManager.BuiltinCreator, BlueObject> supplier) {
        this.name = name;
        this.supplier = supplier;
    }

    public final String name;
    public final Function<ClassManager.BuiltinCreator, BlueObject> supplier;
}
