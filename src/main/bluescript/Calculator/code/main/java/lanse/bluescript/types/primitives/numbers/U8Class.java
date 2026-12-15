package lanse.bluescript.types.primitives.numbers;

public class U8Class extends NumericClass {
    public U8Class() {
        super("u8", U8.class);
    }

    public U8 builtin(byte value) {
        return new U8(value);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
