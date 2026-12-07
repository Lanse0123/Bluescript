package lanse.bluescript;

import java.util.Map;

public class BluescriptObject {
    private final BluescriptClass clazz;
    private final Map<String, Object> fields;

    public BluescriptObject(BluescriptClass clazz, Map<String, Object> args) {
        this.clazz = clazz;
        this.fields = args;
    }

    public BluescriptClass getClazz() {
        return clazz;
    }
}
