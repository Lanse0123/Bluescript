package lanse.bluescript.types;

public abstract class BlueObject {
    private final BlueClass clazz;

    public BlueObject(BlueClass clazz) {
        this.clazz = clazz;
    }

    public BlueClass getClazz() {
        return clazz;
    }

    @Override
    public abstract String toString();
}
