package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.BlueObject;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

public class NumericParser {

    private static final List<NumericParseDetails> parseOrder = List.of(
            new NumericParseDetails("B", BlueByte::parse, BlueUnsignedByte::parse),
            new NumericParseDetails("S", BlueShort::parse, BlueUnsignedShort::parse),
            new NumericParseDetails("I", BlueInt::parse, BlueUnsignedInt::parse),
            new NumericParseDetails("L", BlueLong::parse, BlueUnsignedLong::parse)
    );

    public static BlueObject parseGenericNumber(String text) throws UnlocatedBlueScriptException {
        Numeric decimal = tryParseDecimal(text);
        if (decimal != null) return decimal;

        //TODO: don't default to this (since it saturates), but have a way to specify it
        try {
            return Signal.parse(text);
        }
        catch (NumberFormatException _) {}

        for (NumericParseDetails parser : parseOrder) {
            Numeric result = parser.tryParseForType(text);
            if (result != null) return result;
        }

        for (NumericParseDetails parser : parseOrder) {
            try {
                return parser.parseImplicit(text);
            } catch (UnlocatedBlueScriptException _) {
                // We're only _trying_ this, move on to the next bigger if it fails
                // TODO: try-catch can be slow, but is it slower than creating a new BigInteger when unneeded?
            }
        }

        if (text.endsWith("U")) {
            //TODO: umm, UnsignedBigInt next ig?
            throw BlueScriptInterpreter.error("ubigint not implemented yet, sorry :(");
        }
        try {
            return new BigInt(new BigInteger(text));
        }
        catch (NumberFormatException e) {
            throw BlueScriptInterpreter.error("Invalid number: " + text);
        }
    }

    @Nullable
    private static Numeric tryParseDecimal(String text) {
        boolean isDecimal = text.contains(".") || text.contains("e") || text.contains("E");
        boolean negative = text.startsWith("-");
        boolean infinite = text.matches("[-+]?([Ii]nf(inity?)|∞)");
        boolean nan = text.equalsIgnoreCase("NaN");

        if (nan) {
            return new BlueFloat(Float.NaN);
        }

        if (infinite) {
            return new BlueFloat(negative ? Float.NEGATIVE_INFINITY : Float.POSITIVE_INFINITY);
        }

        if (isDecimal) {
            boolean isFloat = text.endsWith("F");
            String number = isFloat ? text.substring(0, text.length() - 1) : text;

            if (isFloat) {
                float value = Float.parseFloat(number);
                if (!Float.isFinite(value) || !Float.toString(value).equals(number)) {
                    //TODO: should we try BlueDouble instead first?
                    return new BigDub(new BigDecimal(number));
                }

                return new BlueFloat(value);
            }

            double value = Double.parseDouble(number);
            if (!Double.isFinite(value) || !Double.toString(value).equals(number)) {
                return new BigDub(new BigDecimal(number));
            }

            return new BlueDouble(value);
        }

        return null;
    }

    @FunctionalInterface
    private interface NumericParse {
        Numeric parse(String text) throws UnlocatedBlueScriptException;
    }

    private record NumericParseDetails(String suffix, NumericParse signedConstructor,
                                       NumericParse unsignedConstructor) {
        private Numeric tryParseForType(String text) throws UnlocatedBlueScriptException {
            if (text.endsWith(suffix())) {
                String number = text.substring(0, text.length() - suffix().length());
                return parseImplicit(number);
            }
            else {
                return null;
            }
        }

        private Numeric parseImplicit(String number) throws UnlocatedBlueScriptException {
            if (number.endsWith("U")) {
                number = number.substring(0, number.length() - 1);
                return unsignedConstructor().parse(number);
            }
            else {
                return signedConstructor().parse(number);
            }
        }
    }
}
