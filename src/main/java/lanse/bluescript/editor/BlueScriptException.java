package lanse.bluescript.editor;

import lanse.bluescript.BlueScriptParser;

/** Written by Lanse
 * <br><br>
 * I hated the error handling, and also look how cool the electric symbol for Exception classes is!
 * This will hopefully make it easier to underline errors in red. **/
public class BlueScriptException extends RuntimeException {

    private final int line;
    private final int column;

    public BlueScriptException(String message, int line, int column) {
        super(message);
        this.line = line;
        this.column = column;
    }

    public BlueScriptException(String message, BlueScriptParser.Node node) {
        super(message + " at line " + node.line());
        this.line = node.line();
        this.column = 0; //TODO - WRONG
    }

    public BlueScriptException(UnlocatedBlueScriptException cause, BlueScriptParser.Node node) {
        super(cause.getMessage() + " at line " + node.line(), cause);
        this.line = node.line();
        this.column = 0; //TODO - WRONG
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }
}