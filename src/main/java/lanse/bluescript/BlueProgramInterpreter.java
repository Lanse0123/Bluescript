package lanse.bluescript;

import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.keywordlike.BytescriptTypes;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueClassObject;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BluescriptFunction;
import lanse.bluescript.types.primitives.ClassManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class BlueProgramInterpreter {
    private Path withPackageRoot(String programID, Path packageRoot) {
        return packageRoot.resolve(programID.replace('.', '/') + ".bs");
    }

    private final List<Path> packageRoots = new ArrayList<>();
    private final Map<String, BlueScriptInterpreter> files = new HashMap<>();
    private final ClassManager classManager = new ClassManager(this);

    public BlueProgramInterpreter() {}

    public void addPackageRoots(List<Path> packageRoots) {
        this.packageRoots.addAll(packageRoots);
    }

    public void run(String mainProgram) {
        BlueScriptInterpreter interpreter = getInterpreter(mainProgram);
        interpreter.run();
    }

    public BlueObject createObject(String objectClass, List<BlueObject> args) throws UnlocatedBlueScriptException {
        loadInterpreterForClass(objectClass);
        return classManager.createObject(objectClass, args);
    }

    public BlueClass getClass(String type) {
        loadInterpreterForClass(type);
        return classManager.getClass(type);
    }

    public BlueClassObject getClassObject(String type) {
        loadInterpreterForClass(type);
        return classManager.createClassObject(type);
    }

    public ClassManager.BuiltinCreator getBuiltinCreator() {
        return classManager.builtinCreator();
    }

    public ClassManager.BuiltinClassGetter getBuiltinClassGetter() {
        return classManager.builtinClassGetter();
    }

    private void loadInterpreterForClass(String objectClass) {
        while (getInterpreter(objectClass) == null && objectClass.indexOf('.') != -1) {
            objectClass = objectClass.substring(0, objectClass.lastIndexOf('.'));
        }
    }

    public BlueScriptInterpreter getInterpreter(String program) {
        return files.computeIfAbsent(program, this::loadProgram);
    }

    public Path getProgramPath(String program) {
        for (Path packageRoot : packageRoots) {
            Path path = withPackageRoot(program, packageRoot);

            if (Files.exists(path)) {
                return path.toAbsolutePath().normalize();
            }
        }

        throw new RuntimeException("Could not find program: " + program);
    }

    // Never call this except through getInterpreter: it loads without getting added to the map
    private BlueScriptInterpreter loadProgram(String program) {
        for (Path packagePath : packageRoots) {
            if (Files.exists(withPackageRoot(program, packagePath))) {
                BlueScriptParser.Node root = BlueScriptParser.compileFile(program, withPackageRoot(program, packagePath));
                handleScriptLoad(root);
                return new BlueScriptInterpreter(this, root);
            }
        }
        return null;
    }

    private void handleScriptLoad(BlueScriptParser.Node root) {
        for (BlueScriptParser.Node node : root.dfs()) {
            if (node.type() == BytescriptTypes.CLASS) {
                EnumSet<BluescriptClass.ClassModifiers> modifiers = EnumSet.noneOf(BluescriptClass.ClassModifiers.class);
                String[] description = node.value().split(" ");
                for (int i = 0; i < description.length - 1; i++) {
                    modifiers.add(BluescriptClass.ClassModifiers.valueOf(description[i].toUpperCase(Locale.ROOT)));
                }

                String name = description[description.length - 1];
                List<BlueScriptParser.Node> methodDeclarations = new ArrayList<>();
                for (BlueScriptParser.Node child : node.children().getFirst().children()) {
                    if (child.type() == BytescriptTypes.FUNCTION) {
                        methodDeclarations.add(child);
                    }
                }
                Map<BluescriptFunction.FunctionKey, BluescriptFunction.FunctionDefinition> methods = new HashMap<>();
                for (BlueScriptParser.Node function : methodDeclarations) {
                    //TODO: allow classes to reference later-defined classes or themselves in their arguments
                    List<BlueScriptInterpreter.ParameterData> parameters = new ArrayList<>(function.children().size() - 1);
                    for (int i = 0; i < function.children().size() - 1; i++) {
                        String parameterName = function.children().get(i).value();
                        BlueClass parameterType = getClass(function.children().get(i).children().getFirst().value());
                        parameters.add(new BlueScriptInterpreter.ParameterData(parameterName, parameterType, false));
                    }
                    try {
                        List<BlueClass> parameterTypes = parameters.stream().map(BlueScriptInterpreter.ParameterData::expectedType).toList();
                        BluescriptFunction.FunctionKey functionKey = BluescriptFunction.FunctionKey.parse(function.value().split(" "), parameterTypes, this);
                        BluescriptFunction.FunctionDefinition functionDefinition = new BluescriptFunction.FunctionDefinition(parameters, function.children().getLast());
                        methods.put(functionKey, functionDefinition);
                    }
                    catch (UnlocatedBlueScriptException e) {
                        throw BlueScriptInterpreter.locateError(e, function);
                    }
                }
                classManager.addClass(name, new BluescriptClass(name, modifiers, Map.of(), methods));
            }
        }
    }
}
