package lanse.bluescript.types;

import lanse.bluescript.BlueProgramInterpreter;
import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.editor.UnlocatedBlueScriptException;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class BluescriptFunction {
    public record FunctionKey(boolean isStatic, String name, List<BlueClass> types, BlueClass returnType) {
        public FunctionKey(String name, List<BlueClass> types) {
            this(false, name, types, null);
        }
        public static FunctionKey parse(String[] nameAndOtherStuff, List<BlueClass> types, BlueProgramInterpreter programInterpreter) throws UnlocatedBlueScriptException {
            return switch (nameAndOtherStuff.length) {
                case 1 -> new FunctionKey(nameAndOtherStuff[0], types);
                case 4 -> {
                    boolean solitary = Boolean.parseBoolean(nameAndOtherStuff[0]);
                    String access = nameAndOtherStuff[1];
                    BlueClass returnType = programInterpreter.getClass(nameAndOtherStuff[2]);
                    String name = nameAndOtherStuff[3];
                    yield new FunctionKey(solitary, name, types, returnType);
                }
                default -> throw BlueScriptInterpreter.error("Invalid function name and types: " + Arrays.toString(nameAndOtherStuff));
            };
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof FunctionKey other && Objects.equals(name, other.name) && Objects.equals(types, other.types);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, types);
        }
    }

    public record FunctionDefinition(List<BlueScriptInterpreter.ParameterData> parameters, BlueScriptParser.Node body) implements AnyFunction {}
}
