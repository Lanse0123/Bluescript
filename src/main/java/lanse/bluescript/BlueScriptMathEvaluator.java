package lanse.bluescript;

import lanse.bluescript.keywordlike.BluescriptKeywords;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.ClassManager;
import lanse.bluescript.types.primitives.bool.Bool;
import lanse.bluescript.types.primitives.numbers.*;
import lanse.bluescript.types.primitives.string.BlueString;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Objects;

/** Written by Lanse
 * <br><br>
 * Binary Operator evaluation was becoming too big, so I moved it to it's own class so I can stop seeing it... **/
public class BlueScriptMathEvaluator {

    public static BlueObject evaluateBinary(BlueObject left, BlueObject right, String operator) {
        if (BluescriptKeywords.booleanLogicOperators.contains(operator)) {
            if (!(left instanceof Bool a) || !(right instanceof Bool b)) {
                throw error("Expected booleans for " + operator);
            }

            return ClassManager.BuiltinCreator.builtinBool(BluescriptKeywords.booleanLogicOperators.get(operator).operation.apply(a.value(), b.value()));
        }

        //TODO: move into a ComparisonOperator class / enum
        if (!(left instanceof Numeric a) || !(right instanceof Numeric b)) {
            if (operator.equals("==")) {
                return ClassManager.BuiltinCreator.builtinBool(Objects.equals(left, right));
            }

            if (operator.equals("!=")) {
                return ClassManager.BuiltinCreator.builtinBool(!Objects.equals(left, right));
            }

            if (operator.equals("+")){
                if (left instanceof BlueString || right instanceof BlueString){
                    return ClassManager.BuiltinCreator.builtinString(left.toString() + right.toString());
                }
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
            if (a instanceof BigDub || b instanceof BigDub) {
                //TODO - this shouldnt be to double value, it shouldnt be a long. it should be a bigDecimal...
                long x = Double.doubleToRawLongBits(a.javaValue().doubleValue());
                long y = Double.doubleToRawLongBits(b.javaValue().doubleValue());
                int shift = b.javaValue().intValue();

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

                return ClassManager.BuiltinCreator.builtinBigDub(BigDecimal.valueOf(result));
            }

            if (a instanceof BigInt || b instanceof BigInt) {
                BigInteger x = new BigInteger(a.toString());
                BigInteger y = new BigInteger(b.toString());

                return ClassManager.BuiltinCreator.builtinBigInteger(switch (operator) {
                    case "bor" -> x.or(y);
                    case "bxor" -> x.xor(y);
                    case "band" -> x.and(y);
                    case "blshift" -> x.shiftLeft(y.intValueExact());
                    case "brshift" -> x.shiftRight(y.intValueExact());
                    case "burshift" -> throw new RuntimeException("Unsigned right shift requires a fixed-width integer");
                    default -> throw error("Unsupported operator: " + operator);
                });
            }

            if (a instanceof F64 || b instanceof F64) {
                long x = Double.doubleToRawLongBits(a.javaValue().doubleValue());
                long y = Double.doubleToRawLongBits(b.javaValue().doubleValue());
                int shift = b.javaValue().intValue();

                long bits = switch (operator) {
                    case "bor" -> x | y;
                    case "bxor" -> x ^ y;
                    case "band" -> x & y;
                    case "blshift" -> x << shift;
                    case "brshift" -> x >> shift;
                    case "burshift" -> x >>> shift;
                    default -> throw error("Unsupported operator: " + operator);
                };

                return ClassManager.BuiltinCreator.builtinF64(Double.longBitsToDouble(bits));
            }

            if (a instanceof F32 || b instanceof F32) {
                int x = Float.floatToRawIntBits(a.javaValue().floatValue());
                int y = Float.floatToRawIntBits(b.javaValue().floatValue());
                int shift = b.javaValue().intValue();

                int bits = switch (operator) {
                    case "bor" -> x | y;
                    case "bxor" -> x ^ y;
                    case "band" -> x & y;
                    case "blshift" -> x << shift;
                    case "brshift" -> x >> shift;
                    case "burshift" -> x >>> shift;
                    default -> throw error("Unsupported operator: " + operator);
                };

                return ClassManager.BuiltinCreator.builtinF32(Float.intBitsToFloat(bits));
            }

            if (a instanceof I64 || b instanceof I64) {
                long x = a.javaValue().longValue();
                long y = b.javaValue().longValue();

                return ClassManager.BuiltinCreator.builtinI64(switch (operator) {
                    case "bor" -> x | y;
                    case "bxor" -> x ^ y;
                    case "band" -> x & y;
                    case "blshift" -> x << y;
                    case "brshift" -> x >> y;
                    case "burshift" -> x >>> y;
                    default -> throw error("Unsupported operator: " + operator);
                });
            }

            int x = a.javaValue().intValue();
            int y = b.javaValue().intValue();

            return ClassManager.BuiltinCreator.builtinI32(switch (operator) {
                case "bor" -> x | y;
                case "bxor" -> x ^ y;
                case "band" -> x & y;
                case "blshift" -> x << y;
                case "brshift" -> x >> y;
                case "burshift" -> x >>> y;
                default -> throw error("Unsupported operator: " + operator);
            });
        }
        else {
            if (a instanceof BigDub || b instanceof BigDub) {
                BigDecimal x = new BigDecimal(a.toString());
                BigDecimal y = new BigDecimal(b.toString());

                if (BluescriptKeywords.binaryMathOperators.contains(operator)) {
                    return ClassManager.BuiltinCreator.builtinBigDub(BluescriptKeywords.binaryMathOperators.get(operator).applyBigDecimal.apply(x, y));
                } else if (BluescriptKeywords.numericComparisonOperators.contains(operator)) {
                    return ClassManager.BuiltinCreator.builtinBool(BluescriptKeywords.numericComparisonOperators.get(operator).applyBigDecimal.apply(x, y));
                }
                throw error("Unsupported operator: " + operator);
            }

            if (a instanceof BigInt || b instanceof BigInt) {
                BigInteger x = new BigInteger(a.toString());
                BigInteger y = new BigInteger(b.toString());

                if (BluescriptKeywords.binaryMathOperators.contains(operator)) {
                    return ClassManager.BuiltinCreator.builtinBigInteger(BluescriptKeywords.binaryMathOperators.get(operator).applyBigInteger.apply(x, y));
                } else if (BluescriptKeywords.numericComparisonOperators.contains(operator)) {
                    return ClassManager.BuiltinCreator.builtinBool(BluescriptKeywords.numericComparisonOperators.get(operator).applyBigInteger.apply(x, y));
                }
                throw error("Unsupported operator: " + operator);
            }

            if (a instanceof F64 || b instanceof F64) {
                double x = a.javaValue().doubleValue();
                double y = b.javaValue().doubleValue();

                if (BluescriptKeywords.binaryMathOperators.contains(operator)) {
                    return ClassManager.BuiltinCreator.builtinF64(BluescriptKeywords.binaryMathOperators.get(operator).applyDouble.apply(x, y));
                } else if (BluescriptKeywords.numericComparisonOperators.contains(operator)) {
                    return ClassManager.BuiltinCreator.builtinBool(BluescriptKeywords.numericComparisonOperators.get(operator).applyDouble.apply(x, y));
                }
                throw error("Unsupported operator: " + operator);
            }

            if (a instanceof F32 || b instanceof F32) {
                float x = a.javaValue().floatValue();
                float y = b.javaValue().floatValue();

                if (BluescriptKeywords.binaryMathOperators.contains(operator)) {
                    return ClassManager.BuiltinCreator.builtinF32(BluescriptKeywords.binaryMathOperators.get(operator).applyFloat.apply(x, y));
                } else if (BluescriptKeywords.numericComparisonOperators.contains(operator)) {
                    return ClassManager.BuiltinCreator.builtinBool(BluescriptKeywords.numericComparisonOperators.get(operator).applyFloat.apply(x, y));
                }
                throw error("Unsupported operator: " + operator);
            }

            if (a instanceof I64 || b instanceof I64) {
                long x = a.javaValue().longValue();
                long y = b.javaValue().longValue();

                if (BluescriptKeywords.binaryMathOperators.contains(operator)) {
                    return ClassManager.BuiltinCreator.builtinI64(BluescriptKeywords.binaryMathOperators.get(operator).applyLong.apply(x, y));
                } else if (BluescriptKeywords.numericComparisonOperators.contains(operator)) {
                    return ClassManager.BuiltinCreator.builtinBool(BluescriptKeywords.numericComparisonOperators.get(operator).applyLong.apply(x, y));
                }
                throw error("Unsupported operator: " + operator);
            }
        }

        int x = a.javaValue().intValue();
        int y = b.javaValue().intValue();

        Integer result;
        if (BluescriptKeywords.numericComparisonOperators.contains(operator)) {
            return ClassManager.BuiltinCreator.builtinBool(BluescriptKeywords.numericComparisonOperators.get(operator).applyInteger.apply(x, y));
        } else if (BluescriptKeywords.binaryMathOperators.contains(operator)) {
            result = BluescriptKeywords.binaryMathOperators.get(operator).applyInteger.apply(x, y);
        }
        else {
            throw error("Unsupported operator: " + operator);
        }

        return ClassManager.BuiltinCreator.builtinI32(result);
//        int value = result;

        //Autocorrected by Java, cool when statements
        //TODO: uncomment so we don't keep promoting things unnecessarily
//        return switch (a) {
//            case Signal _ when b instanceof Signal -> Signal.valueOf(value);
//            case Byte _ when b instanceof Byte -> (byte) value;
//            case Short _ when b instanceof Short -> (short) value;
//            default -> value;
//        };
    }

    public static BlueObject evaluateMath(BuiltinTrigLikeFunctions function, BlueObject argument, int line) {
        if (!(argument instanceof Numeric number)) {
            throw error(function.name() + " expects a number at line" + line);
        }

        return number.evaluateTrigLikeFunction(function);
    }

    private static RuntimeException error(String message) {
        return new RuntimeException(message);
    }
}