package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.BuiltinCreator;

import java.math.BigInteger;

public class BigInt extends Numeric {
    private BigInteger value;

    public BigInt(BigInteger value) {
        super(BuiltinClassManager.getBigIntClass());
        this.value = value;
    }

    public BigInt(BigInt other) {
        super(BuiltinClassManager.getBigIntClass());
        this.value = other.value;
    }

    public boolean isNegative() {
        return value.signum() < 0;
    }

    public void increment() {
        value = value.add(BigInteger.ONE);
    }

    @Override
    public BigInteger javaValue() {
        return value;
    }

    public BigInt add(int rhs) {
        return new BigInt(value.add(BigInteger.valueOf(rhs)));
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof BigInt bigInt)) return false;

        return value.equals(bigInt.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    public int compareTo(BigInt other) {
        return value.compareTo(other.value);
    }

    public BigDub evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return BuiltinCreator.builtinBigDub(function.applyBigInteger.apply(value));
    }

    @Override
    public Numeric abs() {
        return new BigInt(value.abs());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
