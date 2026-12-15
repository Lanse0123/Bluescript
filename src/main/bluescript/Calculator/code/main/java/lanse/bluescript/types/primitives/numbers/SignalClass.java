package lanse.bluescript.types.primitives.numbers;

public class SignalClass extends NumericClass {
    public SignalClass() {
        super("signal", Signal.class);
    }

    @Override
    public Numeric fromBytes(byte[] bytes) {
        return null;
    }
}
