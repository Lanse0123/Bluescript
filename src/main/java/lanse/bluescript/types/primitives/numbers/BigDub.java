package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.primitives.ClassManager;

import java.math.BigDecimal;

public class BigDub extends Numeric {
    private BigDecimal value;

    public BigDub(BlueClass clazz, BigDecimal value) {
        super(clazz);
        this.value = value;
    }

    public BigDub(BlueClass clazz, BigDub other) {
        super(clazz);
        this.value = other.value;
    }

    public BigDub add(int rhs) {
        return new BigDub(getClazz(), value.add(BigDecimal.valueOf(rhs)));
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

    public BigDub evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function, ClassManager.BuiltinCreator builtinCreator) {
        return new BigDub(getClazz(), function.applyBigDecimal.apply(value));
    }

    @Override
    public Numeric abs() {
        return new BigDub(getClazz(), value.abs());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
