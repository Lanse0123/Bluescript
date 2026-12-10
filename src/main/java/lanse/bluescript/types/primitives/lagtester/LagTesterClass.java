package lanse.bluescript.types.primitives.lagtester;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.List;
import java.util.Map;

public class LagTesterClass extends BlueClass {
    public LagTesterClass() {
        super("lagtest", Map.of(
                new BlueScriptInterpreter.FunctionKey("start", List.of()),
                (AnyFunction.NoArgsPrivilegedFunction) lagTester -> ((LagTester) lagTester).start(),
                new BlueScriptInterpreter.FunctionKey("stop", List.of()),
                (AnyFunction.NoArgsPrivilegedFunction) lagTester -> ((LagTester) lagTester).stop()
        ));
    }

    @Override
    public BlueObject newInstance(List<BlueObject> arguments) {
        return null;
    }
}
