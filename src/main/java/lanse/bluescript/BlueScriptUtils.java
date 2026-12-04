package lanse.bluescript;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

public class BlueScriptUtils {

    protected static void sortList(List<?> list, int line) {
        List<Object> values = (List<Object>) list;

        values.sort((a, b) -> {
            if (a == b) {
                return 0;
            }

            if (a == null) {
                return 1;
            }

            if (b == null) {
                return -1;
            }

            //Autocorrected by Java, cool when keywords
            switch (a) {
                case Number x when b instanceof Number y -> {
                    if (x instanceof BigDecimal || y instanceof BigDecimal) {
                        BigDecimal left = x instanceof BigDecimal d ? d : new BigDecimal(x.toString());
                        BigDecimal right = y instanceof BigDecimal d ? d : new BigDecimal(y.toString());
                        return left.compareTo(right);
                    }

                    if (x instanceof BigInteger || y instanceof BigInteger) {
                        if (x instanceof Double || y instanceof Double || x instanceof Float || y instanceof Float) {
                            return Double.compare(x.doubleValue(), y.doubleValue());
                        }

                        BigInteger left = x instanceof BigInteger i ? i : BigInteger.valueOf(x.longValue());
                        BigInteger right = y instanceof BigInteger i ? i : BigInteger.valueOf(y.longValue());
                        return left.compareTo(right);
                    }

                    if (x instanceof Double || y instanceof Double || x instanceof Float || y instanceof Float) {
                        return Double.compare(x.doubleValue(), y.doubleValue());
                    }

                    return Long.compare(x.longValue(), y.longValue());
                }
                case String x when b instanceof String y -> {
                    return x.compareTo(y);
                }
                case Boolean x when b instanceof Boolean y -> {
                    return Boolean.compare(x, y);
                }
                default -> {}
            }

            throw new RuntimeException("Cannot sort " + a.getClass().getSimpleName() + " with " + b.getClass().getSimpleName() + " at line " + line);
        });
    }

    protected static boolean isNumericType(String type) {
        return switch (type) {
            case "byte", "short", "int", "long", "float", "double", "bigint", "bigdub", "signal" -> true;
            default -> false;
        };
    }

    protected static Object parseNumber(String type, String text) {
        return switch (type) {
            case "byte" -> Byte.parseByte(text);
            case "short" -> Short.parseShort(text);
            case "int" -> Integer.parseInt(text);
            case "long" -> Long.parseLong(text);
            case "float" -> Float.parseFloat(text);
            case "double" -> Double.parseDouble(text);
            case "bigint" -> new BigInteger(text);
            case "bigdub" -> new BigDecimal(text);
            case "signal" -> Signal.parseSignal(text);
            default -> throw new RuntimeException("Unknown numeric type: " + type);
        };
    }
}
