package lanse.bluescript.types.primitives.string;

import lanse.bluescript.types.BlueClass;

public class BlueStringClass extends BlueClass {
    public BlueStringClass() {
        super("string", BlueString.class);
    }

    public BlueString string(String text) {
        return new BlueString(text);
    }

}
