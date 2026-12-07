package lanse.bluescript;

import lanse.bluescript.keywordlike.BytescriptTypes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BlueProgramInterpreter {
    private Path withPackageRoot(String programID, Path packageRoot) {
        return packageRoot.resolve(programID.replace('.', '/') + ".bs");
    }

    private final List<Path> packageRoots = new ArrayList<>();
    private final Map<String, BlueScriptInterpreter> files = new HashMap<>();
    private final Map<String, BluescriptClass> classes = new HashMap<>();

    public BlueProgramInterpreter() {}

    public void addPackageRoots(List<Path> packageRoots) {
        this.packageRoots.addAll(packageRoots);
    }

    public void run(String mainProgram) {
        BlueScriptInterpreter interpreter = getInterpreter(mainProgram);
        interpreter.run();
    }

    public Object createObject(String objectClass, List<Object> args) {
        loadInterpreterForClass(objectClass);
        return classes.get(objectClass).newInstance(args);
    }

    public boolean hasClass(String type) {
        //TODO: handle generic over var (i.e. List<var>)
        return classes.containsKey(type);
    }

    public boolean isAssignableFrom(String type, BluescriptClass clazz) {
        return clazz.getName().equals(type);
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
                String name = node.value();
                List<BlueScriptParser.Node> methodDeclarations = new ArrayList<>();
                for (BlueScriptParser.Node child : node.children().getFirst().children()) {
                    if (child.type() == BytescriptTypes.FUNCTION) {
                        methodDeclarations.add(child);
                    }
                }
                Map<BlueScriptInterpreter.FunctionKey, BlueScriptInterpreter.FunctionDefinition> methods = new HashMap<>();
                for (BlueScriptParser.Node function : methodDeclarations) {
                    BlueScriptInterpreter.FunctionKey functionKey = new BlueScriptInterpreter.FunctionKey(function.value(), function.children().stream().limit(function.children().size() - 1).map((BlueScriptParser.Node node1) -> node1.children().getFirst().value()).toList());
                    BlueScriptInterpreter.FunctionDefinition functionDefinition = new BlueScriptInterpreter.FunctionDefinition(function.children().stream().limit(function.children().size() - 1).map(BlueScriptParser.Node::value).toList(), function.children().getLast());
                    methods.put(functionKey, functionDefinition);
                }
                classes.put(name, new BluescriptClass(name, Map.of(), methods));
            }
        }
    }
}
