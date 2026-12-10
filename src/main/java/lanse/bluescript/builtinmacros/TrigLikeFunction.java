package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptMathEvaluator;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;
import lanse.bluescript.types.BlueObject;

public abstract class TrigLikeFunction extends BuiltinMacro {
    protected BlueObject executeTrigLikeFunction(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode, BuiltinTrigLikeFunctions function) {
        if (callNode.children().size() != 2) {
            throw BlueScriptInterpreter.error(function.name() + " requires one argument", callNode);
        }

        BlueObject argument = interpreter.evaluate(callNode.children().get(1), argumentContext);

        return BlueScriptMathEvaluator.evaluateMath(function, argument, callNode.line(), interpreter.builtinCreator());
    }
}
