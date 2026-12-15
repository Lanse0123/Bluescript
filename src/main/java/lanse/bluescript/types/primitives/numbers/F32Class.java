package lanse.bluescript.types.primitives.numbers;

public class F32Class extends NumericClass {
    public F32Class() {
        super("f32", F32.class);
    }

    public F32 builtin(float value) {
        return new F32(value);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
