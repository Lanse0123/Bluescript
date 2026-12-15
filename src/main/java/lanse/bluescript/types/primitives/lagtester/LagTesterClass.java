package lanse.bluescript.types.primitives.lagtester;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.primitives.string.BlueStringClass;

public class LagTesterClass extends BlueClass {
    public LagTesterClass() {
        super("lagtest", LagTester.class);
    }

    @Override
    public boolean hasImplicitConstructorFor(BlueClass other) {
        return other instanceof BlueStringClass;
    }

}
