package lanse.bluescript.types;

import lanse.bluescript.types.bridge.GenericBlueClassBridge;

public class PrivilegedBlueClass extends BlueClass {
    public PrivilegedBlueClass(String className, Class<? extends BlueObject> objectClass) {
        super(className, objectClass, GenericBlueClassBridge.linkStandardLibraryBlueScriptFileStuff(className, objectClass));
    }
}
