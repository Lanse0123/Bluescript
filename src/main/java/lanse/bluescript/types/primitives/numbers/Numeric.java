package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.ClassManager;

import java.math.BigDecimal;
import java.math.BigInteger;

public abstract class Numeric extends BlueObject {
    public Numeric(BlueClass clazz) {
        super(clazz);
    }

    public abstract Numeric add(int amount);

    public static BlueObject parseGenericNumber(String text, ClassManager.BuiltinCreator builtinCreator) throws UnlocatedBlueScriptException {
        boolean isDecimal = text.contains(".") || text.contains("e") || text.contains("E");

        if (isDecimal) {
            boolean isFloat = text.endsWith("F");
            String number = isFloat ? text.substring(0, text.length() - 1) : text;

            if (isFloat) {
                float value = Float.parseFloat(number);
                if (!Float.isFinite(value) || !Float.toString(value).equals(number)) {
                    return builtinCreator.builtinBigDub(new BigDecimal(number));
                }

                return builtinCreator.builtinF32(value);
            }

            double value = Double.parseDouble(number);
            if (!Double.isFinite(value) || !Double.toString(value).equals(number)) {
                return builtinCreator.builtinBigDub(new BigDecimal(number));
            }

            return builtinCreator.builtinF64(value);
        }

        if (text.endsWith("L")) {
            String number = text.substring(0, text.length() - 1);

            try {
                return builtinCreator.builtinI64(Long.parseLong(number));
            } catch (NumberFormatException e) {
                return builtinCreator.builtinBigInteger(new BigInteger(number));
            }
        }

        if (text.endsWith("B")) {
            String number = text.substring(0, text.length() - 1);

            try {
                return builtinCreator.builtinU8(Byte.parseByte(number));
            } catch (NumberFormatException e) {
                throw BlueScriptInterpreter.error("Invalid byte literal format: " + e.getMessage());
            }
        }

        //TODO - try catch is slow
        try {
            return builtinCreator.builtinI32(Integer.parseInt(text));
        } catch (NumberFormatException e) {
            return builtinCreator.builtinBigInteger(new BigInteger(text));
        }
    }

    public abstract Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function, ClassManager.BuiltinCreator builtinCreator);

    public abstract Number javaValue();

    public abstract Numeric abs();
}
