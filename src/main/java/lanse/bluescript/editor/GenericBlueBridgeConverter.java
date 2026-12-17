
package lanse.bluescript.editor;

import lanse.bluescript.types.graphics.BlueGraphics;
import lanse.bluescript.types.primitives.list.BlueArray;
import lanse.bluescript.types.primitives.list.BlueList;

import java.awt.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.stream.Collectors;

public class GenericBlueBridgeConverter {

    public static void main(String[] args) {
        convert(BlueArray.class);
    }

    public static void convert(Class<?> clazz) {
        String className = clazz.getSimpleName();

        System.out.println("privileged class " + className + " {\n");

        for (Constructor<?> constructor : clazz.getDeclaredConstructors()) {
            System.out.println("    privileged function " + className + "(" + args(constructor.getParameters()) + ");\n");
        }

        for (Method method : clazz.getDeclaredMethods()) {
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

        String possibleName = switch (clazz){
            case "BlueObject" -> "object";
            case "String", "BlueString" -> "string";
            case "Character" -> "char";
            case "List" -> "list";
            case "Bool" -> "boolean";
            case "BlueInt" -> "int";
            default -> null;
        };

        if (possibleName != null){
            return possibleName;
        }

        //TODO - make compatible with the rest of the bluescript types

        return type.getSimpleName();
    }
}
