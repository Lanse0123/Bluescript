package lanse.bluescript.types;

public sealed interface AnyFunction permits AnyFunction.NoArgsOneReturnPrivilegedFunction, AnyFunction.NoArgsPrivilegedFunction, BluescriptFunction.FunctionDefinition {
    @FunctionalInterface
    non-sealed interface NoArgsPrivilegedFunction extends AnyFunction {
        void execute(BlueObject object);
    }
    non-sealed interface NoArgsOneReturnPrivilegedFunction extends AnyFunction {
        BlueObject execute(BlueObject object);
    }
}
