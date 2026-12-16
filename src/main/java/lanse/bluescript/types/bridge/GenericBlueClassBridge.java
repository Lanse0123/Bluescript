
package lanse.bluescript.types.bridge;

import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BluescriptFunction;
import lanse.bluescript.types.primitives.BuiltinClassManager;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Executable;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GenericBlueClassBridge {

    private static final String BASE_LIB_PATH = "/bluelib/";

    private static final Pattern FUNCTION_PATTERN = Pattern.compile(
            "privileged\\s+(solitary\\s+)?function\\s+(\\w+)\\s*\\(\\s*([^)]*?)\\s*\\)\\s*(?:returns\\s+(\\w+)\\s*)?;"
    );

    public static BlueClass.MethodSet linkStandardLibraryBlueScriptFileStuff(String fileName, Class<? extends BlueObject> blueObjectClazz) {
        try {
            BlueClass.MethodSet methods = new BlueClass.MethodSet(new HashMap<>(), new HashMap<>(), new HashMap<>());

            String resourceName = BASE_LIB_PATH + fileName + ".bs";

            InputStream stream = GenericBlueClassBridge.class.getResourceAsStream(resourceName);

            if (stream == null) {
                return null;
            }

            StringBuilder source = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
                String line;

                while ((line = reader.readLine()) != null) {
                    source.append(line).append('\n');
                }
            }

            Matcher matcher = FUNCTION_PATTERN.matcher(source);

            while (matcher.find()) {
                boolean isStatic = matcher.group(1) != null;
                String functionName = matcher.group(2);
                String argumentTypesString = matcher.group(3);
                String returnTypeName = matcher.group(4);

                boolean isConstructor = functionName.equals(fileName);

                List<BlueClass> argumentTypes = resolveArgumentTypes(argumentTypesString);
                Class<?>[] javaArgumentArray = argumentTypes.stream().map(BlueClass::objectClass).toArray(Class[]::new);

                Executable javaMethod;
                if (isStatic) {
                    javaMethod = blueObjectClazz.getMethod(functionName, javaArgumentArray);
                    if (!Modifier.isStatic(javaMethod.getModifiers())) {
                        Logger.getGlobal().warning("Privileged implementation of " + functionName + " not static even though BlueScript version is marked as static: this will cause errors when calling it!");
                    }
                }
                else {
                    if (isConstructor) {
                        javaMethod = blueObjectClazz.getConstructor(javaArgumentArray);
                    }
                    else {
                        javaMethod = blueObjectClazz.getMethod(functionName, javaArgumentArray);
                        if (Modifier.isStatic(javaMethod.getModifiers())) {
                            Logger.getGlobal().warning("Privileged implementation of " + functionName + " is static even though BlueScript version is not marked as static: this will cause errors when calling it!");
                        }
                    }
                }

                BluescriptFunction.FunctionKey key = new BluescriptFunction.FunctionKey(isStatic, functionName, argumentTypes, resolveReturnType(returnTypeName));

                AnyFunction implementation = AnyFunction.createImplementation(javaMethod, isStatic, argumentTypes.size());

                if (isStatic) {
                    methods.staticMethods().put(key, implementation);
                } else if (isConstructor) {
                    methods.constructors().put(key, implementation);
                } else {
                    methods.methods().put(key, implementation);
                }
            }
            return methods;

        } catch (Exception e) {
            Logger.getGlobal().log(Level.INFO, "Failed to load standard library class: " + fileName, e);
            return null;
        }
    }

    private static List<BlueClass> resolveArgumentTypes(String argumentTypes) {
        if (argumentTypes == null || argumentTypes.isBlank()) {
            return List.of();
        }

        return Arrays.stream(argumentTypes.split(",")).map(String::trim).map(BuiltinClassManager::getClass).toList();
    }

    private static BlueClass resolveReturnType(String typeName) {
        if (typeName == null) return null;
        return BuiltinClassManager.getClass(typeName);
    }
}
