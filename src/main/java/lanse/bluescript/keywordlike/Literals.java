package lanse.bluescript.keywordlike;

import java.util.Random;
import java.util.function.Supplier;

public enum Literals {
    TRUE("true", () -> true),
    FALSE("false", () -> false),
    MAYBE("maybe", RandomContainer.RANDOM::nextBoolean),
    PROBABLY("probably", () -> RandomContainer.RANDOM.nextInt(100) < 95),
    UNLIKELY("unlikely", () -> RandomContainer.RANDOM.nextInt(100) > 95),
    NULL("null", () -> null),
    UNDEFINED("undefined", () -> null),
    PI("PI", () -> Math.PI),
    E("E", () -> Math.E),
    TAU("TAU", () -> Math.TAU);

    private static class RandomContainer {
        private static final Random RANDOM = new Random();
    }

    Literals(String name, Supplier<Object> supplier) {
        this.name = name;
        this.supplier = supplier;
    }

    public final String name;
    public final Supplier<Object> supplier;
}
