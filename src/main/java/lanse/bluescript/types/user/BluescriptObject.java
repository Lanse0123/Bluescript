package lanse.bluescript.types.user;

import lanse.bluescript.types.BlueObject;

import java.util.Map;

public class BluescriptObject extends BlueObject {
    private final Map<String, BlueObject> fields;

    public BluescriptObject(BluescriptClass clazz, Map<String, BlueObject> args) {
        super(clazz);
        this.fields = args;
    }

    @Override
    public String toString() {
        return getClazz().getName() + " " + fields.toString();
    }
}
