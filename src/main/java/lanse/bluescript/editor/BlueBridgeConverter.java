package lanse.bluescript.editor;

import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.primitives.string.BlueStringClass;

public class BlueBridgeConverter {

    public static void main(String[] args){
        BlueStringClass blueStringClass = new BlueStringClass();
        String className = blueStringClass.getName();

        System.out.println("privileged class " + className + " {\n");

        for (AnyFunction constructor : blueStringClass.getConstructors().values()){
            System.out.println("    privileged " + className + "();"); //TODO - needs arguments?
            System.out.println();
        }

        for (AnyFunction method : blueStringClass.getMethods().values()){
            System.out.println("    privileged function " + method.toString() + "();"); //TODO - needs arguements?
            System.out.println();
        }

        for (AnyFunction staticMethod : blueStringClass.getStaticMethods().values()){
            System.out.println("    privileged solitary function " + staticMethod.toString() + "();"); //TODO - needs arguements
            System.out.println();
        }

        System.out.println("}");
    }
}
