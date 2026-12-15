package lanse.bluescript.types.primitives.bool;

import lanse.bluescript.types.BlueClass;

public class BoolClass extends BlueClass {
    public BoolClass() {
        super("boolean", Bool.class);
    }

    public Bool builtin(boolean value) {
        return new Bool(value);
    }

}
