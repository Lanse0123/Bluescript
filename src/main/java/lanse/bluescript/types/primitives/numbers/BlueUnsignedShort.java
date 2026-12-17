package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.primitives.BuiltinClassManager;

public class BlueUnsignedShort extends Numeric {
    //WARNING: do not expose this value directly because java treats it as signed!
    private short value;

    public BlueUnsignedShort(BlueUnsignedShort other) {
        super(BuiltinClassManager.getUShortClass());
        this.value = other.value;
    }

    public BlueUnsignedShort(short value) {
        super(BuiltinClassManager.getUShortClass());
        this.value = value;
    }

    @Override
    public Numeric add(int amount) {
        return null;
    }

    @Override
    public Numeric evaluateTrigLikeFunction(BuiltinTrigLikeFunctions function) {
        return null;
    }

    @Override
    public Number javaValue() {
        return null;
    }

    @Override
    public Numeric abs() {
        return null;
    }

    @Override
    public String toString() {
        return "";
    }
}
