package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptMathEvaluator;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;

public class Abs extends BuiltinMacro {
    @Override
    public Object execute(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode) {
        if (callNode.children().size() != 2) {
            throw BlueScriptInterpreter.error("abs requires one argument", callNode);
        }

        Object argument = interpreter.evaluate(callNode.children().get(1), argumentContext);

        return BlueScriptMathEvaluator.evaluateAbs(argument, callNode.line());
    }
}
