package lanse.bluescript.types.builtin.numeric;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

public abstract class Numeric extends BlueObject {
    public Numeric(BlueClass clazz) {
        super(clazz);
    }

    public abstract Numeric add(int amount);

    public abstract Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function);

    public abstract Number javaValue();

    public abstract Numeric abs();
}
