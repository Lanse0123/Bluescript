package lanse.bluescript.types.primitives.string;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.BuiltinCreator;
import lanse.bluescript.types.primitives.bool.Bool;
import lanse.bluescript.types.primitives.numbers.I32;
import lanse.bluescript.types.primitives.numbers.U32;

public class BlueString extends BlueObject {
    private final String text;

    public BlueString(String text) {
        super(BuiltinClassManager.getStringClass());
        this.text = text;
    }

    public BlueString(BlueString other) {
        super(BuiltinClassManager.getStringClass());
        this.text = other.text;
    }

    public BlueString concat(String other) {
        return new BlueString(text + other);
    }

    @BluescriptMethod
    public BlueString concat(BlueString other) {
        return new BlueString(text + other.text);
    }

    @BluescriptMethod
    public BlueString lowercase() {
        return new BlueString(text.toLowerCase());
    }

    @BluescriptMethod
    public BlueString uppercase() {
        return new BlueString(text.toUpperCase());
    }

    @BluescriptMethod
    public BlueString reverse() {
        return new BlueString(new StringBuilder(text).reverse().toString());
    }

    @BluescriptMethod
    public I32 length() {
        return BuiltinCreator.builtinI32(text.length());
    }

    @BluescriptMethod
    public char getCharAt(U32 index){
        return text.charAt(index.javaSignedIntValue());
    }

    @BluescriptMethod
    public Bool isEmpty(){
        return BuiltinCreator.builtinBool(text.isEmpty());
    }

    @Override
    public String toString() {
        return text;
    }

    public int compareTo(BlueString y) {
        return text.compareTo(y.text);
    }
}
