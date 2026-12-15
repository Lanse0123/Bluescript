package lanse.bluescript.keywordlike;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Objects;

public enum NumericComparisonOperator {
    LT("<", (l, r) -> l < r, (l, r) -> l < r, (l, r) -> l < r, (l, r) -> l < r, (l, r) -> l.compareTo(r) < 0, (l, r) -> l.compareTo(r) < 0),
    GT(">", (l, r) -> l > r, (l, r) -> l > r, (l, r) -> l > r, (l, r) -> l > r, (l, r) -> l.compareTo(r) > 0, (l, r) -> l.compareTo(r) > 0),
    LTE("<=", (l, r) -> l <= r, (l, r) -> l <= r, (l, r) -> l <= r, (l, r) -> l <= r, (l, r) -> l.compareTo(r) <= 0, (l, r) -> l.compareTo(r) <= 0),
    GTE(">=", (l, r) -> l >= r, (l, r) -> l >= r, (l, r) -> l >= r, (l, r) -> l >= r, (l, r) -> l.compareTo(r) >= 0, (l, r) -> l.compareTo(r) >= 0),
    EQ("==", Objects::equals, Objects::equals, Objects::equals, Objects::equals, (l, r) -> l.compareTo(r) == 0, (l, r) -> l.compareTo(r) == 0),
    NEQ("!=", (l, r) -> !Objects.equals(l, r), (l, r) -> !Objects.equals(l, r), (l, r) -> !Objects.equals(l, r), (l, r) -> !Objects.equals(l, r), (l, r) -> l.compareTo(r) != 0, (l, r) -> l.compareTo(r) != 0);

    NumericComparisonOperator(String symbol, Operation<Integer> applyInteger, Operation<Float> applyFloat, Operation<Long> applyLong, Operation<Double> applyDouble, Operation<BigInteger> applyBigInteger, Operation<BigDecimal> applyBigDecimal) {
        this.symbol = symbol;
        this.applyInteger = applyInteger;
        this.applyFloat = applyFloat;
        this.applyLong = applyLong;
        this.applyDouble = applyDouble;
        this.applyBigInteger = applyBigInteger;
        this.applyBigDecimal = applyBigDecimal;
    }

    public interface Operation<T> {
        boolean apply(T l, T r);
    }

    public final String symbol;
    public final Operation<Integer> applyInteger;
    public final Operation<Float> applyFloat;
    public final Operation<Long> applyLong;
    public final Operation<Double> applyDouble;
    public final Operation<BigInteger> applyBigInteger;
    public final Operation<BigDecimal> applyBigDecimal;
}
