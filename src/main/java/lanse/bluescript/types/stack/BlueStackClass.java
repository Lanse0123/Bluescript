package lanse.bluescript.types.stack;

import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BluescriptFunction;
import lanse.bluescript.types.primitives.bool.BoolClass;
import lanse.bluescript.types.primitives.numbers.U32Class;
import lanse.bluescript.types.primitives.string.BlueString;

import java.util.List;
import java.util.Map;

public class BlueStackClass extends BlueClass{

    public BlueStackClass() {
        super("Stack", Map.of());
        getMethods().put(
                //TODO - is this the good way how to return a U32 class?
                new BluescriptFunction.FunctionKey(false, "size", List.of(), new U32Class()),
                (AnyFunction.NoArgsOneReturnPrivilegedFunction) blueStack -> ((BlueStack) blueStack).size()
        );
        getMethods().put(
                new BluescriptFunction.FunctionKey(false, "clear", List.of(), this),
                (AnyFunction.NoArgsPrivilegedFunction) blueStack -> ((BlueStack) blueStack).clear()
        );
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
