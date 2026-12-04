package lanse.bluescript;

import lanse.bluescript.keywordlike.BluescriptKeywords;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Objects;

/** Written by Lanse
 * <br><br>
 * Binary Operator evaluation was becoming too big, so I moved it to it's own class so I can stop seeing it... **/
public class BlueScriptMathEvaluator {

    public static Object evaluateBinary(Object left, Object right, String operator) {
        if (BluescriptKeywords.booleanLogicOperators.contains(operator)) {
            if (!(left instanceof Boolean a) || !(right instanceof Boolean b)) {
                throw error("Expected booleans for " + operator);
            }

            return BluescriptKeywords.booleanLogicOperators.get(operator).operation.apply(a, b);
        }

        //TODO: move into a ComparisonOperator class / enum
        if (!(left instanceof Number a) || !(right instanceof Number b)) {
            if (operator.equals("==")) {
                return Objects.equals(left, right);
            }

            if (operator.equals("!=")) {
                return !Objects.equals(left, right);
            }

            throw error("Expected numbers for " + operator);
        }

        boolean bitwise = switch (operator) {
            case "bor", "bxor", "band", "blshift", "brshift", "burshift" -> true;
            default -> false;
        };

        if (bitwise) {
            //All bitwise operations work on the actual bits instead of being safe. This leads to weird results
            // when doing stuff on floats, doubles, and BigDecimals.
            if (a instanceof BigDecimal || b instanceof BigDecimal) {
                //TODO - this shouldnt be to double value, it shouldnt be a long. it should be a bigDecimal...
                long x = Double.doubleToRawLongBits(a.doubleValue());
                long y = Double.doubleToRawLongBits(b.doubleValue());
                int shift = b.intValue();

                long bits = switch (operator) {
                    case "bor" -> x | y;
                    case "bxor" -> x ^ y;
                    case "band" -> x & y;
                    case "blshift" -> x << shift;
                    case "brshift" -> x >> shift;
                    case "burshift" -> x >>> shift;
                    default -> throw error("Unsupported operator: " + operator);
                };

                double result = Double.longBitsToDouble(bits);

                if (!Double.isFinite(result)) {
                    //TODO - instead of this, return null or infinity or something
                    throw error("Bitwise operation produced a non-finite BigDecimal");
                }

                return BigDecimal.valueOf(result);
            }

            if (a instanceof BigInteger || b instanceof BigInteger) {
                BigInteger x = new BigInteger(a.toString());
                BigInteger y = new BigInteger(b.toString());

                return switch (operator) {
                    case "bor" -> x.or(y);
                    case "bxor" -> x.xor(y);
                    case "band" -> x.and(y);
                    case "blshift" -> x.shiftLeft(y.intValueExact());
                    case "brshift" -> x.shiftRight(y.intValueExact());
                    case "burshift" -> throw new RuntimeException("Unsigned right shift requires a fixed-width integer");
                    default -> throw error("Unsupported operator: " + operator);
                };
            }

            if (a instanceof Double || b instanceof Double) {
                long x = Double.doubleToRawLongBits(a.doubleValue());
                long y = Double.doubleToRawLongBits(b.doubleValue());
                int shift = b.intValue();

                long bits = switch (operator) {
                    case "bor" -> x | y;
                    case "bxor" -> x ^ y;
                    case "band" -> x & y;
                    case "blshift" -> x << shift;
                    case "brshift" -> x >> shift;
                    case "burshift" -> x >>> shift;
                    default -> throw error("Unsupported operator: " + operator);
                };

                return Double.longBitsToDouble(bits);
            }

            if (a instanceof Float || b instanceof Float) {
                int x = Float.floatToRawIntBits(a.floatValue());
                int y = Float.floatToRawIntBits(b.floatValue());
                int shift = b.intValue();

                int bits = switch (operator) {
                    case "bor" -> x | y;
                    case "bxor" -> x ^ y;
                    case "band" -> x & y;
                    case "blshift" -> x << shift;
                    case "brshift" -> x >> shift;
                    case "burshift" -> x >>> shift;
                    default -> throw error("Unsupported operator: " + operator);
                };

                return Float.intBitsToFloat(bits);
            }

            if (a instanceof Long || b instanceof Long) {
                long x = a.longValue();
                long y = b.longValue();

                return switch (operator) {
                    case "bor" -> x | y;
                    case "bxor" -> x ^ y;
                    case "band" -> x & y;
                    case "blshift" -> x << y;
                    case "brshift" -> x >> y;
                    case "burshift" -> x >>> y;
                    default -> throw error("Unsupported operator: " + operator);
                };
            }

            int x = a.intValue();
            int y = b.intValue();

            return switch (operator) {
                case "bor" -> x | y;
                case "bxor" -> x ^ y;
                case "band" -> x & y;
                case "blshift" -> x << y;
                case "brshift" -> x >> y;
                case "burshift" -> x >>> y;
                default -> throw error("Unsupported operator: " + operator);
            };
        }
        else {
            if (a instanceof BigDecimal || b instanceof BigDecimal) {
                BigDecimal x = new BigDecimal(a.toString());
                BigDecimal y = new BigDecimal(b.toString());

                if (BluescriptKeywords.binaryMathOperators.contains(operator)) {
                    return BluescriptKeywords.binaryMathOperators.get(operator).applyBigDecimal.apply(x, y);
                } else if (BluescriptKeywords.numericComparisonOperators.contains(operator)) {
                    return BluescriptKeywords.numericComparisonOperators.get(operator).applyBigDecimal.apply(x, y);
                }
                throw error("Unsupported operator: " + operator);
            }

            if (a instanceof BigInteger || b instanceof BigInteger) {
                BigInteger x = new BigInteger(a.toString());
                BigInteger y = new BigInteger(b.toString());

                if (BluescriptKeywords.binaryMathOperators.contains(operator)) {
                    return BluescriptKeywords.binaryMathOperators.get(operator).applyBigInteger.apply(x, y);
                } else if (BluescriptKeywords.numericComparisonOperators.contains(operator)) {
                    return BluescriptKeywords.numericComparisonOperators.get(operator).applyBigInteger.apply(x, y);
                }
                throw error("Unsupported operator: " + operator);
            }

            if (a instanceof Double || b instanceof Double) {
                double x = a.doubleValue();
                double y = b.doubleValue();

                if (BluescriptKeywords.binaryMathOperators.contains(operator)) {
                    return BluescriptKeywords.binaryMathOperators.get(operator).applyDouble.apply(x, y);
                } else if (BluescriptKeywords.numericComparisonOperators.contains(operator)) {
                    return BluescriptKeywords.numericComparisonOperators.get(operator).applyDouble.apply(x, y);
                }
                throw error("Unsupported operator: " + operator);
            }

            if (a instanceof Float || b instanceof Float) {
                float x = a.floatValue();
                float y = b.floatValue();

                if (BluescriptKeywords.binaryMathOperators.contains(operator)) {
                    return BluescriptKeywords.binaryMathOperators.get(operator).applyFloat.apply(x, y);
                } else if (BluescriptKeywords.numericComparisonOperators.contains(operator)) {
                    return BluescriptKeywords.numericComparisonOperators.get(operator).applyFloat.apply(x, y);
                }
                throw error("Unsupported operator: " + operator);
            }

            if (a instanceof Long || b instanceof Long) {
                long x = a.longValue();
                long y = b.longValue();

                if (BluescriptKeywords.binaryMathOperators.contains(operator)) {
                    return BluescriptKeywords.binaryMathOperators.get(operator).applyLong.apply(x, y);
                } else if (BluescriptKeywords.numericComparisonOperators.contains(operator)) {
                    return BluescriptKeywords.numericComparisonOperators.get(operator).applyLong.apply(x, y);
                }
                throw error("Unsupported operator: " + operator);
            }
        }

        int x = a.intValue();
        int y = b.intValue();

        Integer result;
        if (BluescriptKeywords.numericComparisonOperators.contains(operator)) {
            return BluescriptKeywords.numericComparisonOperators.get(operator).applyInteger.apply(x, y);
        } else if (BluescriptKeywords.binaryMathOperators.contains(operator)) {
            result = BluescriptKeywords.binaryMathOperators.get(operator).applyInteger.apply(x, y);
        }
        else {
            throw error("Unsupported operator: " + operator);
        }

        int value = result;

        //Autocorrected by Java, cool when statements
        return switch (a) {
            case Signal _ when b instanceof Signal -> Signal.valueOf(value);
            case Byte _ when b instanceof Byte -> (byte) value;
            case Short _ when b instanceof Short -> (short) value;
            default -> value;
        };
    }

    public static Object evaluateAbs(Object argument, int line) {
        if (!(argument instanceof Number number)) {
            throw error("abs expects a number at line" + line);
        }

        return switch (number) {
            case BigDecimal n -> n.abs();
            case BigInteger n -> n.abs();
            case Double n -> Math.abs(n);
            case Float n -> Math.abs(n);
            case Long n -> Math.absExact(n);
            case Integer n -> Math.absExact(n);
            case Short n -> (short) Math.abs(n);
            case Byte n -> (byte) Math.abs(n);
            case Signal n -> n;
            default -> unsupportedNumberType(line, number);
        };
    }

    public static Object evaluateMath(BuiltinTrigLikeFunctions function, Object argument, int line) {
        if (!(argument instanceof Number number)) {
            throw error("abs expects a number at line" + line);
        }

        return switch (number) {
            case BigDecimal n -> function.applyBigDecimal.apply(n);
            case BigInteger n -> function.applyBigInteger.apply(n);
            case Float _, Double _ -> function.applyDouble.apply(number.doubleValue());
            case Long _, Integer _, Short _, Byte _, Signal _ -> function.applyLong.applyAsDouble(number.longValue());
            default -> unsupportedNumberType(line, number);
        };
    }

    private static Object unsupportedNumberType(int line, Number number) {
        throw error("Unsupported number type " + number.getClass().getSimpleName() + " at line " + line);
    }

    private static RuntimeException error(String message) {
        return new RuntimeException(message);
    }
}