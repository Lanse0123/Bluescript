package lanse.bluescript.types.builtin;

import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BuiltinClassManager;

public class Bool extends BlueObject {
    private final boolean value;

    public Bool(boolean value) {
        super(BuiltinClassManager.boolClass);
        this.value = value;
    }

    public Bool(Bool other) {
        super(BuiltinClassManager.boolClass);
        this.value = other.value;
    }

    public boolean value() {
        return value;
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof Bool bool)) return false;

        return value == bool.value;
    }

    @Override
    public int hashCode() {
        return Boolean.hashCode(value);
    }

    @Override
    public String toString() {
        return Boolean.toString(value);
    }
}
