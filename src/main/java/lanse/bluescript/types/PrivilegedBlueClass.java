package lanse.bluescript.types;

public class PrivilegedBlueClass extends BlueClass {

    public PrivilegedBlueClass(String className, Class<? extends BlueObject> objectClass) {
        super(className, objectClass, (MethodSet) null);
    }

    public void initialize() {
        MethodSet methodSet = GenericBlueClassBridge.linkStandardLibraryBlueScriptFileStuff(this.getName(), this.objectClass());

        if (methodSet != null) {
            this.methods = methodSet.methods();
            this.staticMethods = methodSet.staticMethods();
            this.constructors = methodSet.constructors();
        }
    }
}
