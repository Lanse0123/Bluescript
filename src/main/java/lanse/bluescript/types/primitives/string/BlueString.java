package lanse.bluescript.types.primitives.string;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.ClassManager;
import lanse.bluescript.types.primitives.bool.Bool;
import lanse.bluescript.types.primitives.numbers.I32;
import lanse.bluescript.types.primitives.numbers.U32;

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

    @BluescriptMethod
    public BlueString concat(BlueString other) {
        return new BlueString(getClazz(), text + other.text);
    }

    @BluescriptMethod
    public BlueString lowercase() {
        return new BlueString(getClazz(), text.toLowerCase());
    }

    @BluescriptMethod
    public BlueString uppercase() {
        return new BlueString(getClazz(), text.toUpperCase());
    }

    @BluescriptMethod
    public BlueString reverse() {
        return new BlueString(getClazz(), new StringBuilder(text).reverse().toString());
    }

    @BluescriptMethod
    public I32 length() {
        return ClassManager.BuiltinCreator.builtinI32(text.length());
    }

    @BluescriptMethod
    public char getCharAt(U32 index){
        return text.charAt(index.javaSignedIntValue());
    }

    @BluescriptMethod
    public Bool isEmpty(){
        return ClassManager.BuiltinCreator.builtinBool(text.isEmpty());
    }

    @Override
    public String toString() {
        return text;
    }

    public int compareTo(BlueString y) {
        return text.compareTo(y.text);
    }
}
