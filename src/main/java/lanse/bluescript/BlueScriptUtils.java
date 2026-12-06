package lanse.bluescript;

import java.math.BigDecimal;
import java.math.BigInteger;

public class BlueScriptUtils {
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
