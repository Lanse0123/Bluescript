package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;
import lanse.bluescript.keywordlike.BuiltinTrigLikeFunctions;

public class Acos extends TrigLikeFunction {
    @Override
    public Object execute(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode) {
        return executeTrigLikeFunction(interpreter, argumentContext, callNode, BuiltinTrigLikeFunctions.ACOS);
    }
}
