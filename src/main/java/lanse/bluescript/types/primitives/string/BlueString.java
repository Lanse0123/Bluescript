package lanse.bluescript.types.primitives.string;

import lanse.bluescript.types.BlueObject;

public class BlueString extends BlueObject {
    private final String text;

    public BlueString(BlueStringClass clazz, String text) {
        super(clazz);
        this.text = text;
    }

    public BlueString(BlueStringClass clazz, BlueString other) {
        super(clazz);
        this.text = other.text;
    }

    public BlueString concat(String other) {
        return new BlueString((BlueStringClass) getClazz(), text + other);
    }

    public BlueString concat(BlueString other) {
        return new BlueString((BlueStringClass) getClazz(), text + other.text);
    }

    @Override
    public String toString() {
        return text;
    }

    public int compareTo(BlueString y) {
        return text.compareTo(y.text);
    }
}
