package lanse.bluescript.keywordlike;

import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.bool.Bool;
import lanse.bluescript.types.primitives.numbers.BlueDouble;

import java.util.Random;
import java.util.function.Supplier;

public enum Literals {
    TRUE("true", () -> new Bool(true)),
    FALSE("false", () -> new Bool(false)),
    MAYBE("maybe", () -> new Bool(RandomContainer.RANDOM.nextBoolean())),
    PROBABLY("probably", () -> new Bool(RandomContainer.RANDOM.nextInt(100) < 95)),
    UNLIKELY("unlikely", () -> new Bool(RandomContainer.RANDOM.nextInt(100) > 95)),
    NULL("null", () -> null),
    UNDEFINED("undefined", () -> null),
    PI("PI", () -> new BlueDouble(Math.PI)),
    E("E", () -> new BlueDouble(Math.E)),
    TAU("TAU", () -> new BlueDouble(Math.TAU));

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
