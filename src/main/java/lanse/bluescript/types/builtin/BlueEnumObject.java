package lanse.bluescript.types.builtin;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.List;

public class BlueEnumObject extends BlueObject {
    private String currentVariant;
    private List<BlueObject> currentValue;

    public BlueEnumObject(BlueClass clazz, String initialVariant, List<BlueObject> initialValue) {
        super(clazz);
        currentVariant = initialVariant;
        currentValue = initialValue;
    }

    @Override
    public String toString() {
        return getClazz().getName() + "." + currentVariant + "[" + currentValue + "]";
    }
}
