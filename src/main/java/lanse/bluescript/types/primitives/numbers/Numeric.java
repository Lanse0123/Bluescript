package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.math.BigDecimal;
import java.math.BigInteger;

public abstract class Numeric extends BlueObject {
    public Numeric(BlueClass clazz) {
        super(clazz);
    }

    public abstract Numeric add(int amount);

    public static BlueObject parseGenericNumber(String text) throws UnlocatedBlueScriptException {
        boolean isDecimal = text.contains(".") || text.contains("e") || text.contains("E");

        if (isDecimal) {
            boolean isFloat = text.endsWith("F");
            String number = isFloat ? text.substring(0, text.length() - 1) : text;

            if (isFloat) {
                float value = java.lang.Float.parseFloat(number);
                if (!java.lang.Float.isFinite(value) || !java.lang.Float.toString(value).equals(number)) {
                    return new BigDub(new BigDecimal(number));
                }

                return new BlueFloat(value);
            }

            double value = java.lang.Double.parseDouble(number);
            if (!java.lang.Double.isFinite(value) || !java.lang.Double.toString(value).equals(number)) {
                return new BigDub(new BigDecimal(number));
            }

            return new BlueDouble(value);
        }

        if (text.endsWith("L")) {
            String number = text.substring(0, text.length() - 1);

            try {
                return new BlueLong(Long.parseLong(number));
            } catch (NumberFormatException e) {
                return new BigInt(new BigInteger(number));
            }
        }

        if (text.endsWith("B")) {
            String number = text.substring(0, text.length() - 1);

            try {
                return new BlueByte(Byte.parseByte(number));
            } catch (NumberFormatException e) {
                throw BlueScriptInterpreter.error("Invalid byte literal format: " + e.getMessage());
            }
        }

        //TODO - try catch is slow
        try {
            return new BlueInt(Integer.parseInt(text));
        } catch (NumberFormatException e) {
            return new BigInt(new BigInteger(text));
        }
    }

    public abstract Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function);

    public abstract Number javaValue();

    public abstract Numeric abs();
}
