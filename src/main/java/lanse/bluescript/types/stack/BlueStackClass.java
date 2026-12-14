package lanse.bluescript.types.stack;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.List;

public class BlueStackClass extends BlueClass{

    public BlueStackClass() {
        super("Stack", BlueStack.class);
    }

    @Override
    public BlueObject newInstance(List<BlueObject> arguments, BlueClass subclass) {
//        if (!arguments.isEmpty()) {
//            throw new RuntimeException("Expected 0 arguments for creating a Stack, but got " + arguments.size());
//        }
//        return new BlueStack(this);
        return null;
    }
}
