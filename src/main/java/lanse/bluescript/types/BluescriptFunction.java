package lanse.bluescript.types;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;

import java.util.List;

public class BluescriptFunction {
    public record FunctionKey(String name, List<BlueClass> types) {}

    public record FunctionDefinition(List<BlueScriptInterpreter.ParameterData> parameters, BlueScriptParser.Node body) implements AnyFunction {}
}
