package lanse.bluescript.types;

import lanse.bluescript.BlueProgramInterpreter;
import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class BluescriptFunction {
    public record FunctionKey(boolean isStatic, String name, List<BlueClass> types, BlueClass returnType) {
        public FunctionKey(String name, List<BlueClass> types) {
            this(false, name, types, null);
        }
        public static FunctionKey parse(String[] nameAndOtherStuff, List<BlueClass> types, BlueProgramInterpreter programInterpreter) throws UnlocatedBlueScriptException {
            return switch (nameAndOtherStuff.length) {
                case 1 -> new FunctionKey(nameAndOtherStuff[0], types);
                //TODO: handle missing entries (eg. "solitary field i = 10" or "private [non-solitary] name = "Lance");
                case 4 -> {
                    boolean solitary = Boolean.parseBoolean(nameAndOtherStuff[0]);
                    String access = nameAndOtherStuff[1];
                    BlueClass returnType = programInterpreter.getBlueClass(nameAndOtherStuff[2]);
                    String name = nameAndOtherStuff[3];
                    yield new FunctionKey(solitary, name, types, returnType);
                }
                default -> throw BlueScriptInterpreter.error("Invalid function name and types: " + Arrays.toString(nameAndOtherStuff));
            };
        }

        public boolean canBeCalledWith(List<BlueObject> arguments) {
            if (types.size() != arguments.size()) {
                return false;
            }
            for (int i = 0; i < types.size(); i++) {
                if (!types.get(i).isAssignableFrom(arguments.get(i))) {
                    return false;
                }
            }
            return true;
        }

        public List<BlueObject> convertArguments(List<BlueObject> arguments, BlueScriptInterpreter interpreter) throws UnlocatedBlueScriptException {
            if (types.size() != arguments.size()) {
                throw BlueScriptInterpreter.error("Calling " + name + " with wrong number of arguments: expected " + types.size() + " but got " + arguments.size());
            }
            List<BlueObject> converted = new ArrayList<>(types.size());
            for (int i = 0; i < types.size(); i++) {
                converted.add(types.get(i).convertToSelf(arguments.get(i), interpreter));
            }
            return converted;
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

    public record FunctionDefinition(List<BlueScriptInterpreter.ParameterData> parameters, BlueScriptParser.Node body) implements AnyFunction {
        @NotNull
        public Map<String, VariableCollection.VariableData> createResolvedFunctionParameters(List<BlueObject> functionArguments) throws UnlocatedBlueScriptException {
            Map<String, VariableCollection.VariableData> resolvedFunctionParameters = new HashMap<>(functionArguments.size());
            for (int i = 0; i < functionArguments.size(); i++) {
                resolvedFunctionParameters.put(parameters().get(i).name(), parameters().get(i).resolve(functionArguments.get(i)));
            }
            return resolvedFunctionParameters;
        }
    }

    public static class FunctionMap {
        private final Map<FunctionKey, FunctionDefinition> map;

        public FunctionMap() {
            this.map = new HashMap<>();
        }

        public void put(FunctionKey functionKey, FunctionDefinition functionDefinition) {
            map.put(functionKey, functionDefinition);
        }

        public Map<FunctionKey, FunctionDefinition> map() {
            return map;
        }
    }
}
