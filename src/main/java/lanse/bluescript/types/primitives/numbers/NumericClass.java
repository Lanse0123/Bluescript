package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.types.BlueClass;

public abstract class NumericClass extends BlueClass {
    protected NumericClass(String className, Class<? extends Numeric> objectClass) {
        super(className, objectClass);
    }

    public abstract Numeric fromBytes(byte[] bytes);
}
