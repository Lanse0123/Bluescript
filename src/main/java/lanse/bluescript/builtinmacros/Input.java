package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;

import java.math.BigDecimal;
import java.util.Scanner;

public class Input extends BuiltinMacro {
    //TODO: somewhere more generic?
    private static final Scanner scanner = new Scanner(System.in);

    @Override
    public Object execute(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode) {
        new Print().execute(interpreter, argumentContext, callNode);

        String input = scanner.nextLine();
        try {
            return new BigDecimal(input);
        } catch (NumberFormatException e) {
            return input;
        }
    }
}
