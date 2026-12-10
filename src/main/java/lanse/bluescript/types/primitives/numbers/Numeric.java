package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.ClassManager;

public abstract class Numeric extends BlueObject {
    public Numeric(BlueClass clazz) {
        super(clazz);
    }

    public abstract Numeric add(int amount);

    public static BlueObject parseGenericNumber(String text, ClassManager.BuiltinCreator builtinCreator) {
        if (text.contains(".") || text.contains("e") || text.contains("E")) {
            if (text.endsWith("F")) {
                return builtinCreator.builtinF32(Float.parseFloat(text));
            } else {
                return builtinCreator.builtinF64(Double.parseDouble(text));
            }
        }

        if (text.endsWith("L")) {
            return builtinCreator.builtinI64(Long.parseLong(text));
        }
        return builtinCreator.builtinI32(Integer.parseInt(text));
    }

    public abstract Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function, ClassManager.BuiltinCreator builtinCreator);

    public abstract Number javaValue();

    public abstract Numeric abs();
}
