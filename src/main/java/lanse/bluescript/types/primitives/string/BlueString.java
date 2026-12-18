package lanse.bluescript.types.primitives.string;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.bool.Bool;
import lanse.bluescript.types.primitives.numbers.BlueInt;
import lanse.bluescript.types.primitives.numbers.BlueUnsignedInt;

public class BlueString extends BlueObject {
    private final String text;

    public BlueString(String text) {
        super(BuiltinClassManager.stringClass);
        this.text = text;
    }

    public BlueString(BlueString other) {
        super(BuiltinClassManager.stringClass);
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
    public BlueInt length() {
        return new BlueInt(text.length());
    }

//    //TODO - char???
//    @BluescriptMethod
//    public char getCharAt(BlueUnsignedInt index){
//        return text.charAt(index.javaSignedIntValue());
//    }

    @BluescriptMethod
    public Bool isEmpty(){
        return new Bool(text.isEmpty());
    }

    @BluescriptMethod
    public Bool contains(BlueString string){
        return new Bool(text.contains(string.text));
    }

    @BluescriptMethod
    public BlueString subString(BlueInt start){
        return new BlueString(text.substring(start.javaIntValue()));
    }

    @BluescriptMethod
    public BlueString subString(BlueInt start, BlueInt end){
        return new BlueString(text.substring(start.javaIntValue(), end.javaIntValue()));
    }

    @BluescriptMethod
    public BlueString trimEnd(){
        return new BlueString(text.stripTrailing());
    }

    @Override
    public String toString() {
        return text;
    }

    public int compareTo(BlueString y) {
        return text.compareTo(y.text);
    }
}
