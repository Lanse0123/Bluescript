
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
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GenericBlueClassBridge {

    private static final String BASE_LIB_PATH = "/bluelib/";

    private static final Logger LOGGER = Logger.getLogger(GenericBlueClassBridge.class.getName());

    private static final Pattern FUNCTION_PATTERN = Pattern.compile(
            "privileged\\s+(solitary\\s+)?function\\s+(\\w+)\\s*\\(\\s*([^)]*?)\\s*\\)\\s*(?:returns\\s+(\\w+)\\s*)?;"
    );

    public static BlueClass.MethodSet linkStandardLibraryBlueScriptFileStuff(String fileName, Class<? extends BlueObject> blueObjectClazz) {
        BlueClass.MethodSet methods = new BlueClass.MethodSet(new HashMap<>(), new HashMap<>(), new HashMap<>());

        String resourceName = BASE_LIB_PATH + fileName + ".bs";

        try (InputStream stream = GenericBlueClassBridge.class.getResourceAsStream(resourceName)) {
            if (stream == null) {
                LOGGER.warning("Could not find standard library resource: " + resourceName + "\n");
                return null;
            }

            StringBuilder source = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;

                while ((line = reader.readLine()) != null) {
                    source.append(line).append('\n');
                }
            }

            Matcher matcher = FUNCTION_PATTERN.matcher(source);

            int successful = 0;
            int failed = 0;

            while (matcher.find()) {
                String functionName = matcher.group(2);

                try {
                    linkFunction(fileName, blueObjectClazz, methods, matcher);
                    successful++;

                } catch (Exception e) {
                    failed++;
                    LOGGER.log(Level.WARNING, "Failed to link privileged function " + fileName + "." + functionName + ": " + e.getMessage(), e);
                }
            }

            if (failed > 0) {
                LOGGER.info("Loaded standard library class " + fileName + " (" + successful + " linked, " + failed + " failed)\n");
            }

            return methods;

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to load standard library class: " + fileName, e);
            return null;
        }
    }

    private static void linkFunction(String fileName, Class<? extends BlueObject> blueObjectClazz, BlueClass.MethodSet methods, Matcher matcher) throws Exception {
        boolean isStatic = matcher.group(1) != null;
        String functionName = matcher.group(2);
        String argumentTypesString = matcher.group(3);
        String returnTypeName = matcher.group(4);

        boolean isConstructor = functionName.equals(fileName);

        List<BlueClass> argumentTypes = resolveArgumentTypes(argumentTypesString);
        Class<?>[] javaArgumentArray = argumentTypes.stream().map(BlueClass::objectClass).toArray(Class<?>[]::new);

        Executable javaMethod;
        if (isStatic) {
            if (isConstructor) {
                throw new IllegalArgumentException("Constructors cannot be solitary/static functions!");
            }

            javaMethod = blueObjectClazz.getMethod(functionName, javaArgumentArray);

            if (!Modifier.isStatic(javaMethod.getModifiers())) {
                LOGGER.warning("Privileged implementation of " + functionName + " is not static, despite being marked solitary!");
            }
        } else {
            if (isConstructor) {
                javaMethod = blueObjectClazz.getConstructor(javaArgumentArray);
            } else {
                javaMethod = blueObjectClazz.getMethod(functionName, javaArgumentArray);
                if (Modifier.isStatic(javaMethod.getModifiers())) {
                    LOGGER.warning("Privileged implementation of " + functionName + " is static, despite not being marked solitary!");
                }
            }
        }

        BlueClass returnType = resolveReturnType(returnTypeName);

        BluescriptFunction.FunctionKey key = new BluescriptFunction.FunctionKey(isStatic, functionName, argumentTypes, returnType);

        AnyFunction implementation = AnyFunction.createImplementation(javaMethod, isStatic, argumentTypes.size());

        if (isStatic) {
            methods.staticMethods().put(key, implementation);
        } else if (isConstructor) {
            methods.constructors().put(key, implementation);
        } else {
            methods.methods().put(key, implementation);
        }
    }

    private static List<BlueClass> resolveArgumentTypes(String argumentTypes) {
        if (argumentTypes == null || argumentTypes.isBlank()) {
            return List.of();
        }

        return Arrays.stream(argumentTypes.split(",")).map(String::trim).map(typeName -> {
                    BlueClass type = BuiltinClassManager.getClass(typeName);

                    if (type == null) {
                        throw new IllegalArgumentException("Unknown argument type: " + typeName);
                    }

                    return type;
                })
                .toList();
    }

    private static BlueClass resolveReturnType(String typeName) {
        if (typeName == null) {
            return null;
        }

        BlueClass type = BuiltinClassManager.getClass(typeName);

        if (type == null) {
            throw new IllegalArgumentException("Unknown return type: " + typeName);
        }

        return type;
    }
}
