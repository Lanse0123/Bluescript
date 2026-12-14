package lanse.bluescript.types.primitives.lagtester;

import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BluescriptFunction;
import lanse.bluescript.types.primitives.string.BlueString;
import lanse.bluescript.types.primitives.string.BlueStringClass;

import java.util.List;
import java.util.Map;

public class LagTesterClass extends BlueClass {
    //    public LagTesterClass() {
//        super("lagtest", Map.of(
//                new BluescriptFunction.FunctionKey("finish", List.of()),
//                (AnyFunction.NoArgsPrivilegedFunction) lagTester -> ((LagTester) lagTester).stop()
//        ));
//    }
    public LagTesterClass() {
        super("lagtest", Map.of(
                new BluescriptFunction.FunctionKey("finish", List.of()), (AnyFunction.Instance0) lagTester -> {
                    ((LagTester) lagTester).stop();
                    return null;
                }
        ));
    }

    @Override
    public boolean hasImplicitConstructorFor(BlueClass other) {
        return other instanceof BlueStringClass;
    }

    @Override
    public BlueObject newInstance(List<BlueObject> arguments, BlueClass subclass) {
        if (arguments.size() != 1) {
            throw new RuntimeException("Expected exactly 1 argument for creating a lagtester, but got " + arguments.size());
        }
        BlueObject argument = arguments.getFirst();
        if (!(argument instanceof BlueString string)) {
            throw new RuntimeException("Cannot assign a " + argument.getClazz().getName() + " to a lagtester.");
        }
        return new LagTester(this, string);
    }
}
