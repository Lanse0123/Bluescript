package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.List;

public abstract class NumericClass extends BlueClass {
    protected NumericClass(String className, Class<? extends Numeric> objectClass) {
        super(className, objectClass);
    }

    @Override
    public abstract Numeric newInstance(List<BlueObject> arguments, BlueClass subclass);

    public abstract Numeric fromBytes(byte[] bytes);
}
