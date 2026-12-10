package lanse.bluescript.keywordlike;

import ch.obermuhlner.math.big.BigDecimalMath;
import lanse.bluescript.types.primitives.numbers.BigDub;
import lanse.bluescript.types.primitives.numbers.BigInt;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.function.Function;
import java.util.function.LongToDoubleFunction;

public enum BuiltinTrigLikeFunctions {
    SIN("sin", Math::sin, Math::sin, i -> BigDecimalMath.sin(new BigDecimal(i), Constants.TRIG_PRECISION), d -> BigDecimalMath.sin(d, Constants.TRIG_PRECISION)),
    COS("cos", Math::cos, Math::cos, i -> BigDecimalMath.cos(new BigDecimal(i), Constants.TRIG_PRECISION), d -> BigDecimalMath.cos(d, Constants.TRIG_PRECISION)),
    TAN("tan", Math::tan, Math::tan, i -> BigDecimalMath.tan(new BigDecimal(i), Constants.TRIG_PRECISION), d -> BigDecimalMath.tan(d, Constants.TRIG_PRECISION)),
    ASIN("asin", Math::asin, Math::asin, i -> BigDecimalMath.asin(new BigDecimal(i), Constants.TRIG_PRECISION), d -> BigDecimalMath.asin(d, Constants.TRIG_PRECISION)),
    ACOS("acos", Math::acos, Math::acos, i -> BigDecimalMath.acos(new BigDecimal(i), Constants.TRIG_PRECISION), d -> BigDecimalMath.acos(d, Constants.TRIG_PRECISION)),
    ATAN("atan", Math::atan, Math::atan, i -> BigDecimalMath.atan(new BigDecimal(i), Constants.TRIG_PRECISION), d -> BigDecimalMath.atan(d, Constants.TRIG_PRECISION)),
    SQRT("sqrt", Math::sqrt, Math::sqrt, i -> BigDecimalMath.sqrt(new BigDecimal(i), Constants.TRIG_PRECISION), d -> BigDecimalMath.sqrt(d, Constants.TRIG_PRECISION)),
    LOG("log", Math::log, Math::log, i -> BigDecimalMath.log(new BigDecimal(i), Constants.TRIG_PRECISION), d -> BigDecimalMath.log(d, Constants.TRIG_PRECISION));

    BuiltinTrigLikeFunctions(String name, LongToDoubleFunction applyLong, DoubleToDoubleFunction applyDouble, Function<BigInteger, BigDecimal> applyBigInteger, Function<BigDecimal, BigDecimal> applyBigDecimal) {
        this.name = name;
        this.applyLong = applyLong;
        this.applyDouble = applyDouble;
        this.applyBigInteger = applyBigInteger;
        this.applyBigDecimal = applyBigDecimal;
    }

    public interface DoubleToDoubleFunction {
        double apply(double n);
    }

    public final String name;
    public final LongToDoubleFunction applyLong;
    public final DoubleToDoubleFunction applyDouble;
    public final Function<BigInteger, BigDecimal> applyBigInteger;
    public final Function<BigDecimal, BigDecimal> applyBigDecimal;

    //note, you cannot refactor this out of the nested class, it just won't work so don't even try
    //although ig it could go to an entirely separate class
    private static class Constants {
        //TODO: is DECIMAL128 the right math context?
        public static final MathContext TRIG_PRECISION = MathContext.DECIMAL128;
    }
}
