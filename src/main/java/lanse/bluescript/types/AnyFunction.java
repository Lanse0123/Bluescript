package lanse.bluescript.types;

/** Written by James
 * <br><br>
 * Note from Lanse: WTF??? Also since when was Java like COBOL with dash case? **/
public sealed interface AnyFunction permits AnyFunction.NoArgsOneReturnPrivilegedFunction, AnyFunction.NoArgsPrivilegedFunction, AnyFunction.StaticOneArgOneReturn, BluescriptFunction.FunctionDefinition {

    @FunctionalInterface
    non-sealed interface NoArgsPrivilegedFunction extends AnyFunction {
        void execute(BlueObject object);
    }

    @FunctionalInterface
    non-sealed interface NoArgsOneReturnPrivilegedFunction extends AnyFunction {
        BlueObject execute(BlueObject object);
    }

    @FunctionalInterface
    non-sealed interface StaticOneArgOneReturn extends AnyFunction {
        BlueObject execute(BlueObject object);
    }
}
