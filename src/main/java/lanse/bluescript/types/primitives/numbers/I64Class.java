package lanse.bluescript.types.primitives.numbers;

public class I64Class extends NumericClass {
    public I64Class() {
        super("i64", I64.class);
    }

    public I64 builtin(long value) {
        return new I64(value);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
