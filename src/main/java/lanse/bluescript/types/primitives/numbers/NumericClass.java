package lanse.bluescript.types.primitives.numbers;

import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BluescriptFunction;

import java.util.List;
import java.util.Map;

public abstract class NumericClass extends BlueClass {
    protected NumericClass(String className, Map<BluescriptFunction.FunctionKey, ? extends AnyFunction> methods) {
        super(className, methods);
    }

    @Override
    public abstract Numeric newInstance(List<BlueObject> arguments, BlueClass subclass);

    public abstract Numeric fromBytes(byte[] bytes);
}
