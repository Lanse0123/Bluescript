package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptMathEvaluator;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.numbers.Numeric;

public class Abs extends BuiltinMacro {
    @Override
    public BlueObject execute(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode) {
        if (callNode.children().size() != 2) {
            throw BlueScriptInterpreter.error("abs requires one argument", callNode);
        }

        BlueObject argument = interpreter.evaluate(callNode.children().get(1), argumentContext);

        if (!(argument instanceof Numeric number)) {
            throw BlueScriptInterpreter.error("abs requires a number", callNode);
        }
        return number.abs();
    }
}
