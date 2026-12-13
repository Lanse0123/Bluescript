package lanse.bluescript.types.primitives.string;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.bool.Bool;
import lanse.bluescript.types.primitives.bool.BoolClass;
import lanse.bluescript.types.primitives.numbers.U32;

import javax.annotation.processing.Generated;

@Generated("Functions called from BlueScript Standard Library")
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

    public BlueString reverse() {
        return new BlueString(getClazz(), new StringBuilder(text).reverse().toString());
    }

    public U32 length() {
        return new U32(getClazz(), text.length());
    }

    public char getCharAt(int index){
        return text.charAt(index);
    }

    public Bool isEmpty(){
        return new Bool(new BoolClass(), text.isEmpty());
    }

    @Override
    public String toString() {
        return text;
    }

    public int compareTo(BlueString y) {
        return text.compareTo(y.text);
    }
}
