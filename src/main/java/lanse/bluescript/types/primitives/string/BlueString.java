package lanse.bluescript.types.primitives.string;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

public class BlueString extends BlueObject {
    private final String text;

    public BlueString(BlueClass clazz, String text) {
        super(clazz);
        this.text = text;
    }

    public BlueString(BlueClass clazz, BlueString other) {
        super(clazz);
        this.text = other.text;
    }

    public BlueString concat(String other) {
        return new BlueString(getClazz(), text + other);
    }

    public BlueString concat(BlueString other) {
        return new BlueString(getClazz(), text + other.text);
    }

    public BlueString lowercase() {
        return new BlueString(getClazz(), text.toLowerCase());
    }

    public BlueString uppercase() {
        return new BlueString(getClazz(), text.toUpperCase());
    }

    @Override
    public String toString() {
        return text;
    }

    public int compareTo(BlueString y) {
        return text.compareTo(y.text);
    }
}
