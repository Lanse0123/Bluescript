package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.ClassManager;

import java.math.BigDecimal;
import java.util.Scanner;

public class Input extends BuiltinMacro {
    //TODO: somewhere more generic?
    private static final Scanner scanner = new Scanner(System.in);

    @Override
    public BlueObject execute(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode) {
        new Print().execute(interpreter, argumentContext, callNode);

        String input = scanner.nextLine();
        try {
            return ClassManager.BuiltinCreator.builtinBigDub(new BigDecimal(input));
        } catch (NumberFormatException e) {
            return ClassManager.BuiltinCreator.builtinString(input);
        }
    }
}
