package lanse.bluescript.types;

/** Written by Lanse
 * <br><br>
 * A number from 0 to 32. **/
public final class Signal extends Number {
    public static final int MAX_VALUE = 32;
    private final byte value; // it fits here so why not

    private Signal(byte value) {
        this.value = (byte) Math.clamp(value, 0, 32);
    }

    public static Signal valueOf(Number number) {
        byte value = number.byteValue(); // since we clamp anyway, it's fine to silently clamp values to the byte range first
        return new Signal(value);
    }

    public static Signal parseSignal(String text) {
        return new Signal(Byte.parseByte(text));
    }

    @Override
    public int intValue() {
        return value;
    }

    @Override
    public long longValue() {
        return value;
    }

    @Override
    public float floatValue() {
        return value;
    }

    @Override
    public double doubleValue() {
        return value;
    }

    @Override
    public String toString() {
        return Byte.toString(value);
    }
}