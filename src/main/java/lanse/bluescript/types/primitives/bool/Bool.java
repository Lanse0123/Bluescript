package lanse.bluescript.types.primitives.bool;

import lanse.bluescript.types.BlueObject;

public class Bool extends BlueObject {
    private final boolean value;

    public Bool(BoolClass clazz, boolean value) {
        super(clazz);
        this.value = value;
    }

    public Bool(BoolClass clazz, Bool other) {
        super(clazz);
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
