package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;
import lanse.bluescript.types.BlueObject;
import org.atteo.classindex.ClassIndex;
import org.atteo.classindex.IndexSubclasses;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@IndexSubclasses
public abstract class BuiltinMacro {
    private static final Map<String, Class<? extends BuiltinMacro>> BUILTIN_FUNCTION_REGISTRY = new HashMap<>();

    public static void initMacroMap() {
        ClassIndex.getSubclasses(BuiltinMacro.class).forEach(functionClass -> {
            BUILTIN_FUNCTION_REGISTRY.put(functionClass.getSimpleName().toLowerCase(Locale.ROOT), functionClass);
        });
    }

    public static boolean isBuiltinMacro(String name) {
        return BUILTIN_FUNCTION_REGISTRY.containsKey(name);
    }

    public static BuiltinMacro getMacro(String name) {
        try {
            return BUILTIN_FUNCTION_REGISTRY.get(name).getConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            //TODO: make an in-language exception by returning some special ControlFlow
            throw new RuntimeException(e);
        }
    }

    public abstract BlueObject execute(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode);
}
