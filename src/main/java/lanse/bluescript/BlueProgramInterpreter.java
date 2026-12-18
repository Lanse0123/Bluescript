package lanse.bluescript;

import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.keywordlike.BytescriptTypes;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueClassObject;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BluescriptFunction;
import lanse.bluescript.types.primitives.ClassManager;
import lanse.bluescript.types.user.BlueEnumClass;
import lanse.bluescript.types.user.BlueEnumObject;
import lanse.bluescript.types.user.BluescriptClass;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class BlueProgramInterpreter {
    private Path withPackageRoot(String programID, Path packageRoot) {
        return packageRoot.resolve(programID.replace('.', '/') + ".bs");
    }

    public final String programName;
    private final Set<String> packagesBeingLoaded = Collections.synchronizedSet(new HashSet<>());
    private final List<Path> packageRoots = new ArrayList<>();
    private final Map<String, BlueScriptInterpreter> files = new HashMap<>();
    private final ClassManager classManager = new ClassManager(this);

    public BlueProgramInterpreter(String programName) {
        this.programName = programName;
    }

    public void addPackageRoots(List<Path> packageRoots) {
        this.packageRoots.addAll(packageRoots);
    }

    public void run(String mainProgram, boolean closeOnEnd) {
        BlueScriptInterpreter interpreter = getInterpreter(mainProgram);
        interpreter.run();

        if (closeOnEnd){
            Main.bexInterpreters.remove(this);
        }
    }

    public BlueEnumObject createEnumObject(String enumClass, String variant, List<BlueObject> args) throws UnlocatedBlueScriptException {
        loadInterpreterForClass(enumClass);
        return classManager.createEnumObject(enumClass, variant, args);
    }

    public BlueClass getBlueClass(String type) {
        loadInterpreterForClass(type);
        return classManager.getClass(type);
    }

    public BlueClassObject getClassObject(String type) {
        loadInterpreterForClass(type);
        return classManager.createClassObject(type);
    }

    public BlueClassObject getClassObject(BlueClass type) {
        loadInterpreterForClass(type.getName());
        return classManager.createClassObject(type);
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
        if (packagesBeingLoaded.contains(program)) {
            throw new RuntimeException("Cannot recursively load " + program + " (TODO: we need to avoid this better)");
        }
        packagesBeingLoaded.add(program);
        for (Path packagePath : packageRoots) {
//            System.out.println("Checking " + withPackageRoot(program, packagePath));
            if (Files.exists(withPackageRoot(program, packagePath))) {
                BlueScriptParser.Node root = BlueScriptParser.compileFile(program, withPackageRoot(program, packagePath), this);
                handleScriptLoad(root, program);
                packagesBeingLoaded.remove(program);
                return new BlueScriptInterpreter(this, root);
            }
        }
        packagesBeingLoaded.remove(program);
        return null;
    }

    private void handleScriptLoad(BlueScriptParser.Node root, String program) {
        for (BlueScriptParser.Node node : root.dfs()) {
            if (node.type() == BytescriptTypes.CLASS) {
                handleClassLoad(node, program);
            }
            if (node.type() == BytescriptTypes.ENUM) {
                handleEnumLoad(node, program);
            }
        }
    }

    private void handleClassLoad(BlueScriptParser.Node node, String program) {
        EnumSet<BluescriptClass.ClassModifiers> modifiers = EnumSet.noneOf(BluescriptClass.ClassModifiers.class);
        String[] description = node.value().split(" ");
        for (int i = 0; i < description.length - 1; i++) {
            modifiers.add(BluescriptClass.ClassModifiers.valueOf(description[i].toUpperCase(Locale.ROOT)));
        }

        String name = program + "." + description[description.length - 1];
        List<BlueScriptParser.Node> methodDeclarations = new ArrayList<>();
        List<BlueScriptParser.Node> fieldDeclarations = new ArrayList<>();
        for (BlueScriptParser.Node child : node.children().getFirst().children()) {
            if (child.type() == BytescriptTypes.FUNCTION) {
                methodDeclarations.add(child);
            }
            if (child.type() == BytescriptTypes.DECLARE) {
                fieldDeclarations.add(child);
            }
        }
        BluescriptFunction.FunctionMap methods = createMethodDefinitions(methodDeclarations);
        Map<String, BlueClass> fields = createFieldMap(fieldDeclarations);
        classManager.addClass(name, new BluescriptClass(name, modifiers, fields, methods));
    }

    private void handleEnumLoad(BlueScriptParser.Node node, String program) {
        //TODO: what modifiers can we even put on an enum?
        EnumSet<BluescriptClass.ClassModifiers> modifiers = EnumSet.noneOf(BluescriptClass.ClassModifiers.class);
        String[] description = node.value().split(" ");
        for (int i = 0; i < description.length - 1; i++) {
            modifiers.add(BluescriptClass.ClassModifiers.valueOf(description[i].toUpperCase(Locale.ROOT)));
        }

        String name = program + "." + description[description.length - 1];
        List<BlueScriptParser.Node> methodDeclarations = new ArrayList<>();
        Map<String, List<BlueScriptInterpreter.ParameterData>> variantMap = new HashMap<>();
        for (BlueScriptParser.Node child : node.children().getFirst().children()) {
            if (child.type() == BytescriptTypes.FUNCTION) {
                methodDeclarations.add(child);
            }
            if (child.type() == BytescriptTypes.VARIANT) {
                List<BlueScriptInterpreter.ParameterData> variantValues = new ArrayList<>(child.children().size());
                for (BlueScriptParser.Node parameter : child.children()) {
                    variantValues.add(new BlueScriptInterpreter.ParameterData(parameter.value(), getBlueClass(parameter.children().getFirst().value()), false));
                }
                variantMap.put(child.value(), variantValues);
            }
        }
        BluescriptFunction.FunctionMap methods = createMethodDefinitions(methodDeclarations);
        classManager.addEnum(name, new BlueEnumClass(name, variantMap, methods));
    }

    @NotNull
    private BluescriptFunction.FunctionMap createMethodDefinitions(List<BlueScriptParser.Node> methodDeclarations) {
        BluescriptFunction.FunctionMap methods = new BluescriptFunction.FunctionMap();
        for (BlueScriptParser.Node function : methodDeclarations) {
            //TODO: allow classes to reference later-defined classes or themselves in their arguments
            List<BlueScriptInterpreter.ParameterData> parameters = new ArrayList<>(function.children().size() - 1);
            for (int i = 0; i < function.children().size() - 1; i++) {
                String parameterName = function.children().get(i).value();
                BlueClass parameterType = getBlueClass(function.children().get(i).children().getFirst().value());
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
        return methods;
    }

    private Map<String, BlueClass> createFieldMap(List<BlueScriptParser.Node> fieldDeclarations) {
        Map<String, BlueClass> fields = new HashMap<>();
        for (BlueScriptParser.Node field : fieldDeclarations) {
            //TODO: allow classes to reference later-defined classes or themselves
            String[] declaration = field.children().getFirst().value().split(" ");
            //TODO: parse solitary (boolean) and access, and store those in the returned map
            fields.put(declaration[1], getBlueClass(declaration[0]));
        }
        return fields;
    }
}
