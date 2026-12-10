package lanse.bluescript.types;

import java.util.List;

public interface AnyFunction {
    @FunctionalInterface
    interface NoArgsPrivilegedFunction extends AnyFunction {
        void execute(BlueObject object);
    }
}
