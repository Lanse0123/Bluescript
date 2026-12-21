package lanse.bluescript;

import lanse.bluescript.builtinmacros.BuiltinMacro;
import lanse.bluescript.editor.BlueScriptException;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.keywordlike.BluescriptKeywords;
import lanse.bluescript.keywordlike.BytescriptTypes;
import lanse.bluescript.types.*;
import lanse.bluescript.types.builtin.*;
import lanse.bluescript.types.builtin.numeric.*;
import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;
import java.util.*;

// interprets a file
public class BlueScriptInterpreter {

    public record ParameterData(String name, BlueClass expectedType, boolean isFinal) {
        public VariableCollection.VariableData resolve(BlueObject value) throws UnlocatedBlueScriptException {
            return new VariableCollection.VariableData(expectedType, value, isFinal);
        }
    }

    private final BlueProgramInterpreter programInterpreter;
    //this is what should not have been reassigned, so go undo that when variables go missing next
    private VariableCollection globals = null;
    private final Map<BluescriptFunction.FunctionKey, AnyFunction> functions = new HashMap<>();
    private final BlueScriptParser.Node program;
    private BlueObject lastReturnValue = null;

    public BlueScriptInterpreter(BlueProgramInterpreter programInterpreter, BlueScriptParser.Node program) {
        this.programInterpreter = programInterpreter;
        this.program = program;
    }

    private enum Flow {
        NORMAL,
        BREAK,
        CONTINUE,
        RETURN
    }

    public void run() {
        Flow flow = execute(program, new VariableCollection());

        if (flow != Flow.NORMAL) {
            //TODO: this can only tell us the location of the program, not the break - can we somehow get that anyways?
            throw error(flow.name().toLowerCase(Locale.ROOT) + " used outside a loop", program);
        }
    }

    //Because yes, everything here is in COBOL-CASE (DASH-CASE), because screw readability for low level languages hehe
    //TODO: accept hostObject
    private Flow execute(BlueScriptParser.Node node, VariableCollection arguments) {
        switch (node.type()) {
            case PROGRAM -> {
                globals = arguments.childScope();
                for (BlueScriptParser.Node child : node.children()) {
                    Flow flow = execute(child, globals);

                    if (flow != Flow.NORMAL) {
                        return flow;
                    }
                }
            }
            case BLOCK, CLASS, ENUM -> {
                VariableCollection childVariables = arguments.childScope();
                for (BlueScriptParser.Node child : node.children()) {
                    Flow flow = execute(child, childVariables);

                    if (flow != Flow.NORMAL) {
                        return flow;
                    }
                }
            }

            case FUNCTION -> {
                String functionName = node.value();
                BlueScriptParser.Node body = node.children().getLast();

                List<BlueClass> functionArguments = new ArrayList<>(node.children().size() - 1);
                List<ParameterData> functionArgumentNames = new ArrayList<>(node.children().size() - 1);
                for (int i = 0; i < node.children().size() - 1; i++) {
                    BlueClass paramClass = programInterpreter.getBlueClass(node.children().get(i).children().getFirst().value());
                    functionArguments.add(paramClass);
                    functionArgumentNames.add(new ParameterData(node.children().get(i).value(), paramClass, false));
                }
                BluescriptFunction.FunctionKey functionKey = new BluescriptFunction.FunctionKey(functionName, functionArguments);
                BluescriptFunction.FunctionDefinition functionDefinition = new BluescriptFunction.FunctionDefinition(functionArgumentNames, body);

                functions.put(functionKey, functionDefinition);
            }

            case DECLARE -> {
                for (BlueScriptParser.Node variable : node.children()) {
                    String[] declaration = variable.value().split(" ", 2);

                    //TODO: bluescript-custom null value
                    BlueObject value = null;
                    if (!variable.children().isEmpty()) {
                        BlueScriptParser.Node initializer = variable.children().getFirst();

                        value = evaluate(initializer, arguments);
                    }

                    String rawClass = declaration[0];
                    BlueClass type;
                    if (rawClass.equals("var")) {
                        if (value == null) {
                            throw error("'var' requires an assignment on the right, but none was provided", variable);
                        }
                        else {
                            type = value.getClazz();
                        }
                    }
                    else {
                        type = programInterpreter.getBlueClass(rawClass);
                    }
                    String name = declaration[1];

                    try {
                        arguments.create(name, type, value);
                    } catch (UnlocatedBlueScriptException e) {
                        throw locateError(e, variable);
                    }
                }
            }

            case IF -> {
                VariableCollection ifVariables = arguments.childScope();
                // There's no way it matters if I clone the scope for the inner blocks, right?
                if (truthy(evaluate(node.children().get(0), ifVariables), node)) {
                    return execute(node.children().get(1), ifVariables);
                } else if (node.children().size() > 2) {
                    return execute(node.children().get(2), ifVariables);
                }
            }

            case SWITCH -> {
                BlueScriptParser.Node switchValueNode = node.children().getFirst();
                BlueObject switchValue = evaluate(switchValueNode, arguments);

                BlueScriptParser.Node defaultCase = null;
                BlueScriptParser.Node matchingCase = null;

                // Find the matching case but ignore the first child because he is the oldest and put all our focus into our other children
                for (BlueScriptParser.Node caseNode : node.children().subList(1, node.children().size())) {
                    BlueScriptParser.Node caseValue = caseNode.children().getFirst();

                    if (caseValue.type().equals(BytescriptTypes.DEFAULT)) {
                        defaultCase = caseNode;
                        continue;
                    }

                    BlueObject caseObject = evaluate(caseValue, arguments);
                    if (switchValue.equals(caseObject)) {
                        matchingCase = caseNode;
                        break;
                    }
                }

                if (matchingCase == null) {
                    matchingCase = defaultCase;
                }

                if (matchingCase != null) {
                    Flow flow = execute(matchingCase.children().get(1), arguments.childScope());

                    if (flow == Flow.RETURN) {
                        return Flow.RETURN;
                    }
                    if (flow == Flow.BREAK) {
                        return Flow.NORMAL;
                    }
                    if (flow == Flow.CONTINUE) {
                        return Flow.CONTINUE;
                    }
                }
            }

            case LOOP -> {
                BlueScriptParser.Node countNode = node.children().get(0);
                BlueScriptParser.Node body = node.children().get(1);

                BlueObject value = evaluate(countNode, arguments);

                if (!(value instanceof Numeric number)) {
                    throw error("Expected a number for loop count", node);
                }

                if (value.toString().equals("Infinity")) {
                    while (true) {
                        Flow flow = execute(body, arguments.childScope());

                        if (flow == Flow.BREAK) {
                            break;
                        }
                        if (flow == Flow.RETURN) {
                            return Flow.RETURN;
                        }
                    }
                }

                //TODO: optimize for when it can be a long or smaller
                BigInt count = new BigInt(new BigInteger(value.toString()));

//                try {
//                    count = new BigDecimal(number.toString()).longValueExact();
//                } catch (ArithmeticException | NumberFormatException e) {
//                    throw error("Loop count must be a whole number within the long range", node);
//                }

                if (count.isNegative()) {
                    throw error("Loop count cannot be negative", node);
                }

                BigInt current = new BigInt(BigInteger.ZERO);
                while (current.compareTo(count) < 0) {
                    Flow flow = execute(body, arguments.childScope());

                    if (flow == Flow.BREAK) {
                        break;
                    }
                    if (flow == Flow.RETURN) {
                        return Flow.RETURN;
                    }

                    current.increment();
                    // CONTINUE proceeds to the next iteration.
                }
            }

            case WHILE -> {
                BlueScriptParser.Node condition = node.children().get(0);
                BlueScriptParser.Node body = node.children().get(1);

                VariableCollection whileVariables = arguments.childScope();

                while (truthy(evaluate(condition, whileVariables), node)) {
                    Flow flow = execute(body, whileVariables.childScope());

                    if (flow == Flow.BREAK) {
                        break;
                    }
                    if (flow == Flow.RETURN) {
                        return Flow.RETURN;
                    }

                    // CONTINUE naturally rechecks the condition.
                }
            }

            case FOR -> {
                BlueScriptParser.Node initializer = node.children().get(0);
                BlueScriptParser.Node condition = node.children().get(1);
                BlueScriptParser.Node update = node.children().get(2);
                BlueScriptParser.Node body = node.children().get(3);

                VariableCollection forVariables = arguments.childScope();

                Flow initFlow = execute(initializer, forVariables);

                if (initFlow != Flow.NORMAL) {
                    return initFlow;
                }

                while (truthy(evaluate(condition, forVariables), node)) {
                    Flow flow = execute(body, forVariables.childScope());

                    if (flow == Flow.BREAK) {
                        break;
                    }
                    if (flow == Flow.RETURN) {
                        return Flow.RETURN;
                    }

                    // Both NORMAL and CONTINUE execute the update.
                    if (!update.type().equals(BytescriptTypes.EMPTY)) {
                        evaluate(update, forVariables);
                    }
                }
            }

            case FOREACH -> {
                BlueScriptParser.Node variable = node.children().get(0);
                BlueScriptParser.Node iterable = node.children().get(1);
                BlueScriptParser.Node body = node.children().get(2);

                VariableCollection foreachVariables = arguments.childScope();

                BlueObject iterableObject = evaluate(iterable, foreachVariables);

                if (!(iterableObject instanceof BlueList) && !(iterableObject instanceof BlueArray)) {
                    throw new RuntimeException("Cannot iterate over a non-list value");
                }

                VariableCollection iterationVariables = foreachVariables.childScope();

                execute(variable, iterationVariables);

                //TODO - big dumb and copy pasted
                if (iterableObject instanceof BlueList list) {
                    for (BlueObject element : list) {

                        iterationVariables.update(variable.children().getFirst(), element, true);

                        Flow flow = execute(body, iterationVariables);

                        if (flow == Flow.BREAK) {
                            break;
                        }

                        if (flow == Flow.RETURN) {
                            return Flow.RETURN;
                        }

                        // CONTINUE naturally advances to the next element.
                    }
                }
                else {
                    BlueArray array = (BlueArray) iterableObject;
                    for (BlueObject element : array) {

                        iterationVariables.update(variable.children().getFirst(), element, true);

                        Flow flow = execute(body, iterationVariables);

                        if (flow == Flow.BREAK) {
                            break;
                        }

                        if (flow == Flow.RETURN) {
                            return Flow.RETURN;
                        }

                        // CONTINUE naturally advances to the next element.
                    }
                }
            }

            case SPAWN -> programInterpreter.getInterpreter(node.value()).run();

            case RUN -> {
                BlueScriptParser.Node variableName = node.children().getFirst();
                BlueObject variableValue = arguments.getVariableValue(variableName);

                BlueScriptParser.Node body = node.children().get(1);

                if (variableValue instanceof GenericThread thread) {
                    thread.addTask(() -> execute(body, arguments.childScope()));
                }
                else {
                    throw error("Cannot call run on non-thread variable of class " + variableValue.getClazz().getName(), node);
                }
            }

            case BREAK -> {
                return Flow.BREAK;
            }

            case CONTINUE -> {
                return Flow.CONTINUE;
            }

            case EXPRESSION -> evaluate(node.children().getFirst(), arguments);

            case EMPTY -> {
                // Nothing to execute.
            }

            case KILL -> {
                String variable = node.value();

                arguments.delete(variable);

                //TODO - remove variable from the variable collection
            }

            case STOP -> {
                //TODO - instead of this, it should stop the thread it is on. IE if its in the main thread, it acts as if
                // it is doing System.exit, if it is on a different thread it just stops that thread's task
                if (node.children().isEmpty()) {
                    System.exit(0);
                }

//                Object target = evaluate(node.children().getFirst(), arguments);
//
//                if (target instanceof LagTester) {
//                    lagTester.finishfinish();
//                } else if (target instanceof BlueThread thread){
//                    //TODO - stop that thread task
//
//                } else {
//                    throw error("Cannot stop " + target, node);
//                }
            }

            case RETURN -> {
                lastReturnValue = evaluate(node.children().getFirst(), arguments);
                return Flow.RETURN;
            }

            case TRY -> {
                try {
                    VariableCollection childVariables = arguments.childScope();
                    for (BlueScriptParser.Node child : node.children()) {
                        Flow flow = execute(child, childVariables);

                        if (flow != Flow.NORMAL) {
                            return flow;
                        }
                    }
                } catch (Exception e){
                    e.printStackTrace();
                    //TODO - if CATCH is the next node after block, run it's node
                }
            }

            case CATCH -> {
                //TODO - if name is present, set the exception message to it (or something)
                VariableCollection childVariables = arguments.childScope();
                for (BlueScriptParser.Node child : node.children()) {
                    Flow flow = execute(child, childVariables);

                    if (flow != Flow.NORMAL) {
                        return flow;
                    }
                }
            }

            case VARIANT -> {}

            default -> throw error("Unsupported statement: " + node.type(), node);
        }

        return Flow.NORMAL;
    }

    //Because yes, everything here is in COBOL-CASE (DASH-CASE), because screw readability for low level languages hehe
    public BlueObject evaluate(BlueScriptParser.Node node, VariableCollection arguments) {
        return switch (node.type()) {
            case NUMBER -> {
                String text = node.value();

                try {
                    yield NumericParser.parseGenericNumber(text);
                } catch (UnlocatedBlueScriptException e) {
                    throw locateError(e, node);
                }
            }

            //TODO: string interning for optimization
            case STRING -> new BlueString(node.value());

            case LITERAL -> BluescriptKeywords.literals.get(node).supplier.get();

            case RANDOM -> BluescriptKeywords.randoms.get(node).supplier.get();

            case NAME -> {
                //TODO - try catch is slow, also fix
                try {
                    yield arguments.getVariableValue(node);
                } catch (Exception ignored){
                    yield programInterpreter.getClassObject(node.value());
                }
            }

            case BINARY -> {
                String operator = node.value();

                if (BluescriptKeywords.assignmentMathOperators.contains(operator)) {
                    BlueObject oldValue = evaluate(node.children().getFirst(), arguments);
                    BlueObject value = evaluate(node.children().get(1), arguments);

                    // TODO: why can we not just call with a direct operator instead of having to reconstruct the string
                    // Please refactor so that can happen :)
                    String mathOperator = BluescriptKeywords.assignmentMathOperators.get(operator).operator.symbol;
                    value = BlueScriptMathEvaluator.evaluateBinary(oldValue, value, mathOperator);

                    value = assignTo(node, value, arguments);

                    yield value;
                }
                if (operator.equals("=")) {
                    BlueObject value = evaluate(node.children().get(1), arguments);

                    value = assignTo(node, value, arguments);

                    yield value;
                }

                BlueObject left = evaluate(node.children().get(0), arguments);

                //Simple optimization for AND and OR operations, same way java does it to reduce redundant checks
                if (operator.equals("AND") || operator.equals("OR")) {
                    if (!(left instanceof Bool value)) {
                        throw error("Expected boolean for " + operator, node);
                    }

                    if (operator.equals("AND") && !value.value()) {
                        yield new Bool(false);
                    }

                    if (operator.equals("OR") && value.value()) {
                        yield new Bool(true);
                    }
                }

                BlueObject right = evaluate(node.children().get(1), arguments);

                //TODO: support user-defined operator overloading
                if (left instanceof BlueString leftString && right instanceof BlueString rightString) {
                    yield leftString.concat(rightString);
                }

                yield BlueScriptMathEvaluator.evaluateBinary(left, right, operator);
            }

            case LIST -> {
                List<BlueObject> values = new ArrayList<>();

                for (BlueScriptParser.Node child : node.children()) {
                    values.add(evaluate(child, arguments));
                }

                yield new BlueList(values);
            }

            case MAP -> {
                Map<BlueObject, BlueObject> values = new LinkedHashMap<>();
                Map<BlueObject, BlueList> poolValues = new LinkedHashMap<>();

                for (BlueScriptParser.Node entry : node.children()) {
                    BlueObject key = evaluate(entry.children().get(0), arguments);
                    BlueObject value = evaluate(entry.children().get(1), arguments);

                    if (poolValues != null && value instanceof BlueList list) {
                        poolValues.put(key, list);
                    }
                    else {
                        poolValues = null;
                    }

                    values.put(key, value);
                }

                if (poolValues != null) {
                    yield new BlueMapPool(poolValues);
                }
                else {
                    yield new BlueMap(values);
                }
            }

            case INDEX -> {
                BlueObject target = evaluate(node.children().get(0), arguments);
                BlueObject index = evaluate(node.children().get(1), arguments);

                if (target instanceof BlueList list) {
                    //TODO: support other numbers for this so we don't have to keep annotating them as int explicitly
                    if (index instanceof BlueUnsignedInt number) {
                        if (number.javaSignedIntValue() >= list.javaSize()) {
                            throw error("List index out of bounds: " + number, node);
                        }

                        yield list.get(number);
                    } else if (index instanceof BlueInt number) {
                        if (number.javaIntValue() < 0 || number.javaIntValue() >= list.javaSize()) {
                            throw error("List index out of bounds: " + number, node);
                        }

                        yield list.get(number);
                    } else {
                        throw error("List index must be a number", node);
                    }

                } else if (target instanceof BlueMap map) {
                    yield map.get(index);
                } else if (target instanceof BlueMapPool mapPool) {
                    yield mapPool.get(index);
                }

                throw error("Cannot index " + target, node);
            }

            case POSTFIX -> {
                String operator = node.value();
                BlueScriptParser.Node target = node.children().getFirst();

                if (!target.type().equals(BytescriptTypes.NAME)) {
                    throw error("Postfix " + operator + " requires a variable", node);
                }

                BlueObject oldValue = arguments.getVariableValue(target);

                if (!(oldValue instanceof Numeric number)) {
                    throw error("Postfix " + operator + " requires a number but got " + oldValue.getClazz().getName(), node);
                }

                if (operator.length() < 2 || (!operator.matches("\\++") && !operator.matches("-+"))) {
                    throw error("Unsupported postfix operator: " + operator, node);
                }

                int offset = operator.length() - 1;

                if (operator.charAt(0) == '-') {
                    offset = -offset;
                }

                Numeric newValue = number.add(offset);

                arguments.update(target, newValue, false);
                yield oldValue;
            }

            case CALL -> {
                List<BlueScriptParser.Node> children = node.children();
                BlueScriptParser.Node function = children.getFirst();

                String funValue = function.value();

                if (BuiltinMacro.isBuiltinMacro(funValue)) {
                    if (!function.type().equals(BytescriptTypes.NAME)) {
                        throw error("Unknown function, got a " + function.type(), node);
                    }

                    yield BuiltinMacro.getMacro(funValue).execute(this, arguments, node);
                } else {
                    List<BlueObject> functionArguments = children.stream().skip(1).map(arg -> evaluate(arg, arguments)).toList();
                    Map.Entry<BluescriptFunction.FunctionKey, ? extends AnyFunction> definition;
                    BlueObject hostObject;

                    try {
                        if (function.type().equals(BytescriptTypes.NAME)) {
                            hostObject = null;
                            definition = getFunction(functionArguments, funValue, functions);
                        } else if (function.type().equals(BytescriptTypes.MEMBER)) {
                            hostObject = evaluate(function.children().getFirst(), arguments);
                            definition = getFunction(functionArguments, funValue, hostObject.getMethods());
                        } else {
                            throw error("Unknown function, got a " + function.type(), node);
                        }

                        yield executeAnyFunction(definition, hostObject, functionArguments, false);

                    } catch (UnlocatedBlueScriptException e) {
                        throw locateError(e, node);
                    }
                }
            }

            case NEW -> {
                String className = node.value();

                if (programInterpreter.getBlueClass(className) instanceof BlueEnumClass enumClass) {
                    BlueScriptParser.Node variant = node.children().getFirst();

                    if (variant.type() != BytescriptTypes.MEMBER) {
                        throw error("Cannot create an enum without a variant", variant);
                    }

                    List<BlueObject> args = variant.children().stream().map(arg -> evaluate(arg, arguments)).toList();

                    try {
                        yield programInterpreter.createEnumObject(className, variant.value(), args);
                    } catch (UnlocatedBlueScriptException e) {
                        throw locateError(e, node);
                    }
                }

                try {
                    BlueClass clazz = programInterpreter.getBlueClass(className);
                    List<BlueObject> args = node.children().stream().map(arg -> evaluate(arg, arguments)).toList();

                    Map.Entry<BluescriptFunction.FunctionKey, ? extends AnyFunction> constructor = getFunction(args, clazz.getSimpleName(), clazz.getConstructors());

                    yield executeAnyFunction(constructor, programInterpreter.getClassObject(clazz), args, true);
                } catch (UnlocatedBlueScriptException e) {
                    throw locateError(e, node);
                }
            }

            default -> throw error("Unsupported expression: " + node.type(), node);
        };
    }

    public BlueObject executeAnyFunction(Map.Entry<BluescriptFunction.FunctionKey, ? extends AnyFunction> definition, BlueObject hostObject, List<BlueObject> functionArguments, boolean fromNewExpression) throws UnlocatedBlueScriptException {
        return switch (definition.getValue()) {
            case AnyFunction.Privileged privileged -> {
                    try {
                        yield privileged.execute(hostObject, definition.getKey().convertArguments(functionArguments, this).toArray(BlueObject[]::new));
                    }
                    catch (IllegalArgumentException e) {
                        throw error("Invalid argument passed to privileged method: " + e.getMessage());
                    }
            }

            case BluescriptFunction.FunctionDefinition functionDefinition -> {
                Map<String, VariableCollection.VariableData> resolvedFunctionParameters = functionDefinition.createResolvedFunctionParameters(functionArguments);
                //TODO: if hostObject has fields, add them above (shadowed by) resolvedFunctionParameters
                if (fromNewExpression) {
                    BluescriptClass clazz = (BluescriptClass) ((BlueClassObject) hostObject).getValue();
                    BluescriptObject object = new BluescriptObject(clazz, clazz.fieldNamesToTypes(), globals);
                    execute(functionDefinition.body(), object.createMethodScope(resolvedFunctionParameters));
                    yield object;
                }
                else {
                    if (hostObject instanceof BluescriptObject bluescriptObject) {
                        execute(functionDefinition.body(), bluescriptObject.createMethodScope(resolvedFunctionParameters));
                    }
                    else {
                        execute(functionDefinition.body(), globals.childScope(resolvedFunctionParameters));
                    }
                    yield getAndClearReturnValue();
                }
            }
        };
    }

    private BlueObject getAndClearReturnValue() {
        BlueObject returnValue = lastReturnValue;
        lastReturnValue = null;
        return returnValue;
    }

    @NotNull
    public static Map.Entry<BluescriptFunction.FunctionKey, ? extends AnyFunction> getFunction(List<BlueObject> functionArguments, String funValue, Map<BluescriptFunction.FunctionKey, ? extends AnyFunction> potentialFunctions) throws UnlocatedBlueScriptException {
        List<BlueClass> argumentTypes = functionArguments.stream().map(BlueObject::getClazz).toList();
        for (Map.Entry<BluescriptFunction.FunctionKey, ? extends AnyFunction> function : potentialFunctions.entrySet()) {
            if (function.getKey().name().equals(funValue) && function.getKey().canBeCalledWith(functionArguments)) {
                return function;
            }
        }
        throw error("Unable to find function " + funValue + " for arguments " + functionArguments + " (types=" + argumentTypes + ")");
    }

    private BlueObject assignTo(BlueScriptParser.Node node, BlueObject value, VariableCollection arguments) {
        BlueScriptParser.Node target = node.children().getFirst();

        if (target.type().equals(BytescriptTypes.NAME)) {
            value = arguments.update(target, value, false);
        }
        else if (target.type().equals(BytescriptTypes.INDEX)) {
            BlueObject container = evaluate(target.children().get(0), arguments);
            BlueObject index = evaluate(target.children().get(1), arguments);

            try {
                value = switch (container) {
                    case BlueList list when index instanceof BlueUnsignedInt javaInt -> list.set(javaInt, value);
                    case BlueList list when index instanceof BlueInt javaInt -> list.set(javaInt, value);
                    case BlueMap map -> map.set(index, value);
                    case BlueMapPool mapPool -> mapPool.set(index, value);
                    default ->
                            throw error("Cannot index into a " + container.getClazz().getName() + " with a " + index.getClazz().getName(), target);
                };
            }
            catch (UnlocatedBlueScriptException e) {
                throw locateError(e, node);
            }
        }
        else {
            throw error("Invalid assignment target " + target.type(), target);
        }

        return value;
    }

    private boolean truthy(BlueObject value, BlueScriptParser.Node node) {
        if (value instanceof Bool b) {
            return b.value();
        }
        throw error("Expected a boolean, found: " + value.getClazz().getName(), node);
    }

    public static UnlocatedBlueScriptException error(String message) {
        return new UnlocatedBlueScriptException(message);
    }

    public static BlueScriptException error(String message, BlueScriptParser.Node node) {
        return new BlueScriptException(message, node);
    }

    public static BlueScriptException locateError(UnlocatedBlueScriptException cause, BlueScriptParser.Node node) {
        return new BlueScriptException(cause, node);
    }
}