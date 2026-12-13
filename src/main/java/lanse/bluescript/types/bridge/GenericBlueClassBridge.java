
package lanse.bluescript.types.bridge;

import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BluescriptFunction;
import lanse.bluescript.types.primitives.BuiltinClassManager;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GenericBlueClassBridge {

    private static final String BASE_LIB_PATH = "/bluelib/";

    private static final Pattern FUNCTION_PATTERN = Pattern.compile(
            "privileged\\s+(solitary\\s+)?function\\s+(\\w+)\\s*\\(\\s*\\)\\s*(?:returns\\s+(\\w+)\\s*)?;"
    );

    public static void linkStandardLibraryBlueScriptFileStuff(String fileName, BlueClass blueClazz, Class<? extends BlueObject> blueObjectClazz) {
        try {
            String resourceName = BASE_LIB_PATH + fileName + ".bs";

            InputStream stream = GenericBlueClassBridge.class.getResourceAsStream(resourceName);

            if (stream == null) {
                return;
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
                String returnTypeName = matcher.group(3);

                Method javaMethod = blueObjectClazz.getMethod(functionName);

                BluescriptFunction.FunctionKey key = new BluescriptFunction.FunctionKey(isStatic, functionName, List.of(), resolveReturnType(returnTypeName));

                AnyFunction implementation;

                if (returnTypeName == null) {
                    implementation = (AnyFunction.NoArgsPrivilegedFunction) object -> {
                        try {
                            javaMethod.invoke(object);
                        } catch (Exception e) {
                            throw new RuntimeException("Failed to execute privileged function: " + functionName, e);
                        }
                    };
                } else if (isStatic) {
                    implementation = (AnyFunction.StaticOneArgOneReturn) object -> {
                        try {
                            return (BlueObject) javaMethod.invoke(null, object);
                        } catch (Exception e) {
                            throw new RuntimeException("Failed to execute privileged function: " + functionName, e);
                        }
                    };
                } else {
                    implementation = (AnyFunction.NoArgsOneReturnPrivilegedFunction) object -> {
                        try {
                            return (BlueObject) javaMethod.invoke(object);
                        } catch (Exception e) {
                            throw new RuntimeException("Failed to execute privileged function: " + functionName, e);
                        }
                    };
                }

                if (isStatic) {
                    blueClazz.getStaticMethods().put(key, implementation);
                } else {
                    blueClazz.getMethods().put(key, implementation);
                }
            }

        } catch (Exception e) {
            Logger.getGlobal().log(Level.INFO, "Failed to load standard library class: " + fileName, e);
        }
    }

    private static BlueClass resolveReturnType(String typeName) {
        if (typeName == null) return null;
        return BuiltinClassManager.getClass(typeName);
    }
}
