package lanse.bluescript.types.primitives.numbers;

public class F64Class extends NumericClass {
    public F64Class() {
        super("f64", F64.class);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }

    public F64 builtin(double value) {
        return new F64(value);
    }
}
