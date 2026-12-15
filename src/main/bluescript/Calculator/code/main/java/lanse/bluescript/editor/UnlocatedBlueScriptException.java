package lanse.bluescript.editor;

/** Written by James
 * <br><br>
 * Similar usage to BlueScriptException, except it doesn't know where it was
 * thrown from so it must be caught and rethrown by someone who does know. **/
public class UnlocatedBlueScriptException extends Exception {
    public UnlocatedBlueScriptException(String message) {
        super(message);
    }
}
