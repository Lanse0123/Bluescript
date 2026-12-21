package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BuiltinClassManager;

import java.math.BigInteger;

public class BigInt extends Numeric {
    private BigInteger value;

    public BigInt(BigInteger value) {
        super(BuiltinClassManager.bigIntClass);
        this.value = value;
    }

    @BluescriptMethod
    public BigInt(BlueLong other) {
        super(BuiltinClassManager.bigIntClass);
        this.value = BigInteger.valueOf(other.javaValue());
    }

    @BluescriptMethod
    public BigInt(BlueUnsignedLong other) {
        super(BuiltinClassManager.bigIntClass);
        this.value = other.javaValue();
    }

    @BluescriptMethod
    public BigInt(BlueInt other) {
        super(BuiltinClassManager.bigIntClass);
        this.value = BigInteger.valueOf(other.javaValue());
    }

    @BluescriptMethod
    public BigInt(BlueUnsignedInt other) {
        super(BuiltinClassManager.bigIntClass);
        this.value = BigInteger.valueOf(other.javaValue());
    }

    @BluescriptMethod
    public BigInt(BlueShort other) {
        super(BuiltinClassManager.bigIntClass);
        this.value = BigInteger.valueOf(other.javaValue());
    }

    @BluescriptMethod
    public BigInt(BlueUnsignedShort other) {
        super(BuiltinClassManager.bigIntClass);
        this.value = BigInteger.valueOf(other.javaValue());
    }

    @BluescriptMethod
    public BigInt(BlueByte other) {
        super(BuiltinClassManager.bigIntClass);
        this.value = BigInteger.valueOf(other.javaValue());
    }

    @BluescriptMethod
    public BigInt(BlueUnsignedByte other) {
        super(BuiltinClassManager.bigIntClass);
        this.value = BigInteger.valueOf(other.javaValue());
    }

    @BluescriptMethod
    public BigInt(Signal other) {
        super(BuiltinClassManager.bigIntClass);
        this.value = BigInteger.valueOf(other.javaValue());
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
        return new BigDub(function.applyBigInteger.apply(value));
    }

    @Override
    @BluescriptMethod
    public BigInt abs() {
        return new BigInt(value.abs());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
