package lanse.bluescript.types.primitives.threads;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.primitives.string.BlueStringClass;

public class BlueThreadClass extends BlueClass {
    public BlueThreadClass() {
        super("thread", BlueThread.class);
    }

    @Override
    public boolean hasImplicitConstructorFor(BlueClass other) {
        return other instanceof BlueStringClass;
    }

}
