package lanse.bluescript.keywordlike;

import java.math.BigDecimal;
import java.math.BigInteger;

public enum BinaryMathOperator {
    ADD("+", (Integer::sum), Float::sum, Long::sum, Double::sum, BigInteger::add, BigDecimal::add),
    SUB("-", (l, r) -> l - r, (l, r) -> l - r, (l, r) -> l - r, (l, r) -> l - r, BigInteger::subtract, BigDecimal::subtract),
    MUL("*", (l, r) -> l * r, (l, r) -> l * r, (l, r) -> l * r, (l, r) -> l * r, BigInteger::multiply, BigDecimal::multiply),
    DIV("/", (l, r) -> l / r, (l, r) -> l / r, (l, r) -> l / r, (l, r) -> l / r, BigInteger::divide, BigDecimal::divide),
    MOD("%", (l, r) -> l % r, (l, r) -> l % r, (l, r) -> l % r, (l, r) -> l % r, BigInteger::mod, BigDecimal::remainder); //TODO: remainder is not modulo!

    BinaryMathOperator(String symbol, Operation<Integer> applyInteger, Operation<Float> applyFloat, Operation<Long> applyLong, Operation<Double> applyDouble, Operation<BigInteger> applyBigInteger, Operation<BigDecimal> applyBigDecimal) {
        this.symbol = symbol;
        this.applyInteger = applyInteger;
        this.applyFloat = applyFloat;
        this.applyLong = applyLong;
        this.applyDouble = applyDouble;
        this.applyBigInteger = applyBigInteger;
        this.applyBigDecimal = applyBigDecimal;
    }

    public interface Operation<T> {
        T apply(T l, T r);
    }

    public final String symbol;
    public final Operation<Integer> applyInteger;
    public final Operation<Float> applyFloat;
    public final Operation<Long> applyLong;
    public final Operation<Double> applyDouble;
    public final Operation<BigInteger> applyBigInteger;
    public final Operation<BigDecimal> applyBigDecimal;
}
