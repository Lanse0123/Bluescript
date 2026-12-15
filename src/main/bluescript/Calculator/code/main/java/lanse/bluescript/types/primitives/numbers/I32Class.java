package lanse.bluescript.types.primitives.numbers;

public class I32Class extends NumericClass {
    public I32Class() {
        super("i32", I32.class);
    }

    public I32 builtin(int value) {
        return new I32(value);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
