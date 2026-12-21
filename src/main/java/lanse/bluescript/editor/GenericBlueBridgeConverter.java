
package lanse.bluescript.editor;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BuiltinClassManager;
import lanse.bluescript.types.builtin.numeric.Signal;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.stream.Collectors;

public class GenericBlueBridgeConverter {

    public static void main(String[] args) {
        convert(Signal.class);
    }

    public static void convert(Class<? extends BlueObject> clazz) {
        String className = BuiltinClassManager.getObjectClassName(clazz);

        try {
            //Wait for other errors to pass us by since I run this from Intellij, so I can't redirect the output and error separately
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        System.out.println("privileged class " + className + " {\n");

        for (Constructor<?> constructor : clazz.getDeclaredConstructors()) {
            if (!constructor.isAnnotationPresent(BluescriptMethod.class)) {
                continue;
            }
            System.out.println("    privileged function " + className + "(" + args(constructor.getParameters()) + ");\n");
        }

        for (Method method : clazz.getDeclaredMethods()) {
            // We will handle our own covariance, thank you very much
            if (method.isBridge()) {
                continue;
            }
            if (!method.isAnnotationPresent(BluescriptMethod.class)) {
                continue;
            }
            boolean isStatic = Modifier.isStatic(method.getModifiers());
            String prefix = isStatic ? "    privileged solitary function " : "    privileged function ";
            System.out.println(prefix + method.getName() + "(" + args(method.getParameters()) + ")" + retType(method) + ";\n");
        }

        System.out.println("}");
    }

    private static String args(Parameter[] parameters) {
        return Arrays.stream(parameters).map(parameter -> convertType(parameter.getType())).collect(Collectors.joining(", "));
    }

    private static String retType(Method method) {
        Class<?> returnType = method.getReturnType();

        if (returnType == void.class) {
            return "";
        }

        return " returns " + convertType(returnType);
    }

    private static String convertType(Class<?> type) {
        String clazz = type.getSimpleName();

        if (clazz.contains("[]")){
            //TODO - this is wrong for 2d arrays and stuff I think
            return "array";
        }

        //TODO - instead of this, if BuiltinClassManager.classes.contains(clazz) then use the class's built in name instead.
        try {
            Class<? extends BlueObject> objectClass = type.asSubclass(BlueObject.class);
            return BuiltinClassManager.getObjectClassName(objectClass);
        }
        catch (ClassCastException e) {
            throw new RuntimeException("Attempting to convert class " + type.getSimpleName() + " to a BlueObject subclass, but it is not.", e);
        }

//        String possibleName = switch (clazz){
//            case "BlueObject" -> "object";
//            case "String", "BlueString" -> "string";
//            case "Character" -> "char";
//            case "List" -> "list";
//            case "Bool" -> "boolean";
//            case "BlueInt" -> "int";
//            default -> null;
//        };
//
//        if (possibleName != null){
//            return possibleName;
//        }
//
//        //TODO - make compatible with the rest of the bluescript types
//
//        return type.getSimpleName();
    }
}
