package lanse.bluescript.editor;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BluescriptFunction;
import lanse.bluescript.types.gametypes.textures.TextureKeyClass;

public class BlueBridgeConverter {

    public static void main(String[] args){
        TextureKeyClass clazz = new TextureKeyClass();
        String className = clazz.getName();

        System.out.println("privileged class " + className + " {\n");

        for (BluescriptFunction.FunctionKey constructor : clazz.getConstructors().keySet()){
            System.out.println("    privileged " + constructor.name() + "(" + args(constructor) + ")" + retType(constructor) + ";");
            System.out.println();
        }

        for (BluescriptFunction.FunctionKey method : clazz.getMethods().keySet()){
            System.out.println("    privileged function " + method.name() + "(" + args(method) + ")" + retType(method) + ";");
            System.out.println();
        }

        for (BluescriptFunction.FunctionKey staticMethod : clazz.getStaticMethods().keySet()){
            System.out.println("    privileged solitary function " + staticMethod.name() + "(" + args(staticMethod) + ")" + retType(staticMethod) + ";");
            System.out.println();
        }

        System.out.println("}");
    }

    private static String args(BluescriptFunction.FunctionKey function) {
        return String.join(", ", (Iterable<String>) function.types().stream().map(BlueClass::getName)::iterator);
    }

    private static String retType(BluescriptFunction.FunctionKey function) {
        if (function.returnType() == null) {
            return "";
        }
        else {
            return " returns " + function.returnType().getName();
        }
    }
}
