package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BuiltinClassManager;

import java.math.BigDecimal;

public class BigDub extends Numeric {
    private BigDecimal value;

    public BigDub(BigDecimal value) {
        super(BuiltinClassManager.bigDubClass);
        this.value = value;
    }

    @BluescriptMethod
    public BigDub(BlueDouble other) {
        super(BuiltinClassManager.bigDubClass);
        this.value = new BigDecimal(other.javaValue());
    }

    @BluescriptMethod
    public BigDub(BlueFloat other) {
        super(BuiltinClassManager.bigDubClass);
        this.value = new BigDecimal(other.javaValue());
    }

    @BluescriptMethod
    public BigDub(BigInt other) {
        super(BuiltinClassManager.bigDubClass);
        this.value = new BigDecimal(other.javaValue());
    }

    @BluescriptMethod
    public BigDub(BlueLong other) {
        super(BuiltinClassManager.bigDubClass);
        this.value = new BigDecimal(other.javaValue());
    }

    @BluescriptMethod
    public BigDub(BlueUnsignedLong other) {
        super(BuiltinClassManager.bigDubClass);
        this.value = new BigDecimal(other.javaValue());
    }

    @BluescriptMethod
    public BigDub(BlueInt other) {
        super(BuiltinClassManager.bigDubClass);
        this.value = new BigDecimal(other.javaValue());
    }

    @BluescriptMethod
    public BigDub(BlueUnsignedInt other) {
        super(BuiltinClassManager.bigDubClass);
        this.value = new BigDecimal(other.javaValue());
    }

    @BluescriptMethod
    public BigDub(BlueShort other) {
        super(BuiltinClassManager.bigDubClass);
        this.value = new BigDecimal(other.javaValue());
    }

    @BluescriptMethod
    public BigDub(BlueUnsignedShort other) {
        super(BuiltinClassManager.bigDubClass);
        this.value = new BigDecimal(other.javaValue());
    }

    @BluescriptMethod
    public BigDub(BlueByte other) {
        super(BuiltinClassManager.bigDubClass);
        this.value = new BigDecimal(other.javaValue());
    }

    @BluescriptMethod
    public BigDub(BlueUnsignedByte other) {
        super(BuiltinClassManager.bigDubClass);
        this.value = new BigDecimal(other.javaValue());
    }

    @BluescriptMethod
    public BigDub(Signal other) {
        super(BuiltinClassManager.bigDubClass);
        this.value = new BigDecimal(other.javaValue());
    }

    public BigDub add(int rhs) {
        return new BigDub(value.add(BigDecimal.valueOf(rhs)));
    }

    @Override
    public BigDecimal javaValue() {
        return value;
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof BigDub bigDub)) return false;

        return value.equals(bigDub.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    public int compareTo(BigDub other) {
        return value.compareTo(other.value);
    }

    public BigDub evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return new BigDub(function.applyBigDecimal.apply(value));
    }

    @Override
    @BluescriptMethod
    public BigDub abs() {
        return new BigDub(value.abs());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
