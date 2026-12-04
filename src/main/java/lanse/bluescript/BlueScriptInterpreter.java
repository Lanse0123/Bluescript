package lanse.bluescript;

import lanse.bluescript.keywordlike.BluescriptKeywords;
import lanse.bluescript.keywordlike.BytescriptTypes;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

// interprets a file
public class BlueScriptInterpreter {

    public record FunctionKey(String name, List<String> types) {}
    public record FunctionDefinition(List<String> parameterNames, BlueScriptParser.Node body) {}

    private final BlueProgramInterpreter programInterpreter;
    //this is what should not have been reassigned, so go undo that when variables go missing next
    private VariableCollection globals = null;
    private final Map<FunctionKey, FunctionDefinition> functions = new HashMap<>();
    private final Scanner scanner = new Scanner(System.in);
    private final BlueScriptParser.Node program;

    //TODO - this lagTester should not be here
    private final LagTester lagTester = new LagTester();

    public BlueScriptInterpreter(BlueProgramInterpreter programInterpreter, BlueScriptParser.Node program) {
        this.programInterpreter = programInterpreter;
        this.program = program;
    }

    private enum Flow {
        NORMAL,
        BREAK,
        CONTINUE
    }

    public void run() {
        Flow flow = execute(program, new VariableCollection());

        if (flow != Flow.NORMAL) {
            throw error(flow.name().toLowerCase(Locale.ROOT) + " used outside a loop");
        }
    }

    //Because yes, everything here is in COBOL-CASE (DASH-CASE), because screw readability for low level languages hehe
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
            case BLOCK, CLASS -> {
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

                List<String> functionArguments = new ArrayList<>(node.children().size() - 1);
                List<String> functionArgumentNames = new ArrayList<>(node.children().size() - 1);
                for (int i = 0; i < node.children().size() - 1; i++) {
                    functionArguments.add(node.children().get(i).children().getFirst().value());
                    functionArgumentNames.add(node.children().get(i).value());
                }
                FunctionKey functionKey = new FunctionKey(functionName, functionArguments);
                FunctionDefinition functionDefinition = new FunctionDefinition(functionArgumentNames, body);

                functions.put(functionKey, functionDefinition);
            }

            case DECLARE -> {
                for (BlueScriptParser.Node variable : node.children()) {
                    String[] declaration = variable.value().split(" ", 2);
                    String type = declaration[0];
                    String name = declaration[1];

                    Object value = null;

                    if (!variable.children().isEmpty()) {
                        BlueScriptParser.Node initializer = variable.children().getFirst();

                        if (initializer.type().equals(BytescriptTypes.NUMBER) && BlueScriptUtils.isNumericType(type)) {
                            value = BlueScriptUtils.parseNumber(type, initializer.value());

                        } else {
                            Object evaluated = evaluate(initializer, arguments);

                            // Collections should not go through numeric conversion because that would be stupid and nobody likes it when they are taking the time to read some code for a language parser or any code in particular to be honest and seeing some parts of it that are incredibly dumb and a waste of time to be reading, as shown by this comment here.
                            switch (type) {
                                case "list", "array" -> {
                                    if (!(evaluated instanceof List<?>)) {
                                        throw error("Expected a list for " + name, variable);
                                    }

                                    value = evaluated;
                                }

                                case "hashmap", "hashpool" -> {
                                    if (!(evaluated instanceof Map<?, ?>)) {
                                        throw error("Expected a map for " + name, variable);
                                    }

                                    value = evaluated;
                                }

                                case "threadpool" -> {
                                    //TODO - a threadpool should be defined with a list of thread variables.
                                    if (!(evaluated instanceof List<?>)) {
                                        throw error("Expected a list of thread variables for " + name, variable);
                                    }

                                    value = evaluated;
                                }
                                default -> value = convertToType(type, evaluated);
                            }
                        }
                    }

                    arguments.create(name, type, value);
                }
            }

            case IF -> {
                VariableCollection ifVariables = arguments.childScope();
                // There's no way it matters if I clone the scope for the inner blocks, right?
                if (truthy(evaluate(node.children().get(0), ifVariables))) {
                    return execute(node.children().get(1), ifVariables);
                } else if (node.children().size() > 2) {
                    return execute(node.children().get(2), ifVariables);
                }
            }

            case LOOP -> {
                BlueScriptParser.Node countNode = node.children().get(0);
                BlueScriptParser.Node body = node.children().get(1);

                Object value = evaluate(countNode, arguments);

                if (!(value instanceof Number number)) {
                    throw error("Expected a number for loop count", node);
                }

                long count;

                try {
                    count = new BigDecimal(number.toString()).longValueExact();
                } catch (ArithmeticException | NumberFormatException e) {
                    throw error("Loop count must be a whole number within the long range", node);
                }

                if (count < 0) {
                    throw error("Loop count cannot be negative", node);
                }

                for (long i = 0; i < count; i++) {
                    Flow flow = execute(body, arguments.childScope());

                    if (flow == Flow.BREAK) {
                        break;
                    }

                    // CONTINUE proceeds to the next iteration.
                }
            }

            case WHILE -> {
                BlueScriptParser.Node condition = node.children().get(0);
                BlueScriptParser.Node body = node.children().get(1);

                VariableCollection whileVariables = arguments.childScope();

                while (truthy(evaluate(condition, whileVariables))) {
                    Flow flow = execute(body, whileVariables.childScope());

                    if (flow == Flow.BREAK) {
                        break;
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

                while (truthy(evaluate(condition, forVariables))) {
                    Flow flow = execute(body, forVariables.childScope());

                    if (flow == Flow.BREAK) {
                        break;
                    }

                    // Both NORMAL and CONTINUE execute the update.
                    if (!update.type().equals(BytescriptTypes.EMPTY)) {
                        evaluate(update, forVariables);
                    }
                }
            }

            case SORT -> {
                Object value = evaluate(node.children().getFirst(), arguments);

                if (!(value instanceof List<?> list)) {
                    throw error("sort() requires a list", node);
                }

                BlueScriptUtils.sortList(list, node.line());
            }

            case SLEEP -> {
                try {
                    long value = Long.parseLong(node.value());
                    try {
                        Thread.sleep(value);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } catch (Exception e){
                    throw error("sleep() milliseconds requires a numeric time", node);
                }
            }

            case LAGTEST -> {
                String variableName = node.value();

                arguments.create(node, "lagtest", lagTester);

                lagTester.start(variableName);
            }

            case SPAWN -> {
                programInterpreter.getInterpreter(node.value()).run();
            }

            case RUN -> {
                BlueScriptParser.Node variable = node.children().get(0);
                BlueScriptParser.Node body = node.children().get(1);

                String variableType = arguments.getVariableType(variable);

                if (variableType.equals("thread")){
                    //TODO - add the body node task to the thread with name variableName. If the thread is not running anything,
                    // start running this task. Otherwise, put it in the thread's queue.

                } else if (variableType.equals("threadpool")){
                    //TODO - add the body node task to the threadpool's list of tasks. When one of the threads in the threadpool
                    // is ready for it, it will take that task from the threadpool.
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

            case STOP -> {
                //TODO - instead of this, it should stop the thread it is on. IE if its in the main thread, it acts as if
                // it is doing System.exit, if it is on a different thread it just stops that thread's task
                if (node.children().isEmpty()) {
                    System.exit(0);
                }

                Object target = evaluate(node.children().getFirst(), arguments);

                if (target instanceof LagTester) {
                    lagTester.stop();
                } else if (target instanceof Thread thread){
                    //TODO - stop that thread task

                } else {
                    throw error("Cannot stop " + target, node);
                }
            }

            default -> throw error("Unsupported statement: " + node.type(), node);
        }

        return Flow.NORMAL;
    }

    //Because yes, everything here is in COBOL-CASE (DASH-CASE), because screw readability for low level languages hehe
    private Object evaluate(BlueScriptParser.Node node, VariableCollection arguments) {
        return switch (node.type()) {
            case NUMBER -> {
                String text = node.value();

                if (text.contains(".") || text.contains("e") || text.contains("E")) {
                    if (text.endsWith("F")){
                        yield Float.parseFloat(text);
                    } else {
                        yield Double.parseDouble(text);
                    }
                }

                yield Integer.parseInt(text);
            }

            case STRING -> node.value();

            case LITERAL -> BluescriptKeywords.literals.get(node).supplier.get();

            case RANDOM -> BluescriptKeywords.randoms.get(node).supplier.get();

            case NAME -> arguments.getVariableValue(node);

            case BINARY -> {
                String operator = node.value();

                if (BluescriptKeywords.assignmentMathOperators.contains(operator)) {
                    BlueScriptParser.Node target = getAssignmentTarget(node, arguments);

                    Object oldValue = arguments.getVariableValue(target);
                    Object value = evaluate(node.children().get(1), arguments);

                    // TODO: why can we not just call with a direct operator instead of having to reconstruct the string
                    // Please refactor so that can happen :)
                    String mathOperator = BluescriptKeywords.assignmentMathOperators.get(operator).operator.symbol;
                    value = BlueScriptMathEvaluator.evaluateBinary(oldValue, value, mathOperator);

                    value = arguments.update(target, value);
                    yield value;
                }
                if (operator.equals("=")) {
                    BlueScriptParser.Node target = getAssignmentTarget(node, arguments);

                    Object value = evaluate(node.children().get(1), arguments);

                    value = arguments.assign(target, "var", value);
                    yield value;
                }

                Object left = evaluate(node.children().get(0), arguments);

                //Simple optimization for AND and OR operations, same way java does it to reduce redundant checks
                if (operator.equals("AND") || operator.equals("OR")) {
                    if (!(left instanceof Boolean value)) {
                        throw error("Expected boolean for " + operator, node);
                    }

                    if (operator.equals("AND") && !value) {
                        yield false;
                    }

                    if (operator.equals("OR") && value) {
                        yield true;
                    }
                }

                Object right = evaluate(node.children().get(1), arguments);

                //TODO: support user-defined operator overloading
                if (left instanceof String leftString && right instanceof String rightString) {
                    yield leftString + rightString;
                }

                yield BlueScriptMathEvaluator.evaluateBinary(left, right, operator);
            }

            case LIST -> {
                List<Object> values = new ArrayList<>();

                for (BlueScriptParser.Node child : node.children()) {
                    values.add(evaluate(child, arguments));
                }

                yield values;
            }

            case MAP -> {
                Map<Object, Object> values = new LinkedHashMap<>();

                for (BlueScriptParser.Node entry : node.children()) {
                    Object key = evaluate(entry.children().get(0), arguments);
                    Object value = evaluate(entry.children().get(1), arguments);

                    values.put(key, value);
                }

                yield values;
            }

            case INDEX -> {
                Object target = evaluate(node.children().get(0), arguments);
                Object index = evaluate(node.children().get(1), arguments);

                if (target instanceof List<?> list) {
                    if (!(index instanceof Number number)) {
                        throw error("List index must be a number", node);
                    }

                    int i = number.intValue();

                    if (i < 0 || i >= list.size()) {
                        throw error("List index out of bounds: " + i, node);
                    }

                    yield list.get(i);
                }

                if (target instanceof Map<?, ?> map) {
                    yield map.get(index);
                }

                throw error("Cannot index " + target, node);
            }

            case POSTFIX -> {
                String operator = node.value();
                BlueScriptParser.Node target = node.children().getFirst();

                if (!target.type().equals(BytescriptTypes.NAME)) {
                    throw error("Postfix " + operator + " requires a variable", node);
                }

                Object oldValue = arguments.getVariableValue(target);

                if (!(oldValue instanceof Number number)) {
                    throw error("Postfix " + operator + " requires a number", node);
                }

                if (operator.length() < 2 || (!operator.matches("\\++") && !operator.matches("-+"))) {
                    throw error("Unsupported postfix operator: " + operator, node);
                }

                int offset = operator.length() - 1;

                if (operator.charAt(0) == '-') {
                    offset = -offset;
                }

                Object newValue = switch (number) {
                    case Signal _ -> Signal.valueOf(number.intValue() + offset);
                    case BigDecimal decimal -> decimal.add(BigDecimal.valueOf(offset));
                    case BigInteger integer -> integer.add(BigInteger.valueOf(offset));
                    case Double _ -> number.doubleValue() + offset;
                    case Float _ -> number.floatValue() + offset;
                    case Long _ -> number.longValue() + offset;
                    case Short _ -> (short) (number.shortValue() + offset);
                    case Byte _ -> (byte) (number.byteValue() + offset);
                    case Integer _ -> number.intValue() + offset;
                    default -> throw error("Unsupported numeric type: " + number.getClass().getSimpleName(), node);
                };

                arguments.update(target, newValue);
                yield oldValue;
            }

            case CALL -> {
                List<BlueScriptParser.Node> children = node.children();
                BlueScriptParser.Node function = children.getFirst();

                if (!function.type().equals(BytescriptTypes.NAME)) {
                    throw error("Unknown function", node);
                }

                String funValue = function.value();

                //TODO: have some sort of method lookup table we can insert these into
                yield switch (funValue) {
                    case "print" -> {
                        for (int i = 1; i < children.size(); i++) {
                            System.out.println(evaluate(children.get(i), arguments));
                        }
                        yield null;
                    }

                    case "input" -> {
                        for (int i = 1; i < children.size(); i++) {
                            System.out.println(evaluate(children.get(i), arguments));
                        }

                        String input = scanner.nextLine();
                        try {
                            yield new BigDecimal(input);
                        } catch (NumberFormatException e) {
                            yield input;
                        }
                    }

                    case "abs" -> {
                        if (children.size() != 2) {
                            throw error(funValue + " requires one argument", node);
                        }

                        Object argument = evaluate(children.get(1), arguments);

                        yield BlueScriptMathEvaluator.evaluateAbs(argument, node.line());
                    }

                    case "sin", "cos", "tan", "asin", "acos", "atan", "sqrt", "log" -> {
                        if (children.size() != 2) {
                            throw error(funValue + " requires one argument", node);
                        }

                        Object argument = evaluate(children.get(1), arguments);

                        yield BlueScriptMathEvaluator.evaluateMath(BluescriptKeywords.builtinTrigLikeFunctions.get(funValue), argument, node.line());
                    }

                    case "lowercase", "uppercase" -> {
                        if (children.size() != 2) {
                            throw error(funValue + " requires one argument", node);
                        }

                        String value = String.valueOf(evaluate(children.get(1), arguments));

                        yield switch (funValue) {
                            case "lowercase" -> value.toLowerCase(Locale.ROOT);
                            case "uppercase" -> value.toUpperCase(Locale.ROOT);
                            default -> throw new IllegalStateException("Unexpected function: " + funValue);
                        };
                    }

                    default -> {
                        List<Object> functionArguments = children.stream().skip(1).map(arg -> evaluate(arg, arguments)).toList();
                        FunctionDefinition definition = getFunctionDefinition(functionArguments, funValue, functions);
                        Map<String, Object> resolvedFunctionParameters = createResolvedFunctionParameters(functionArguments, definition);
                        //Specifically not _arguments_ because we don't want to pass our arguments and local variables into the next function
                        yield execute(definition.body, globals.childScope(resolvedFunctionParameters));
                    }
                };
            }

            case NEW -> {
                String className = node.value();

                List<Object> args = node.children().stream().map(arg -> evaluate(arg, arguments)).toList();

                yield programInterpreter.createObject(className, args);
            }

            default -> throw error("Unsupported expression: " + node.type(), node);
        };
    }

    @NotNull
    public static FunctionDefinition getFunctionDefinition(List<Object> functionArguments, String funValue, Map<FunctionKey, FunctionDefinition> potentialFunctions) {
        List<String> argumentTypes = functionArguments.stream().map(BluescriptClass::typeName).toList();
        FunctionDefinition definition = potentialFunctions.get(new FunctionKey(funValue, argumentTypes));
        if (definition == null) {
            throw error("Unable to find function " + funValue + " for arguments " + functionArguments + " (types=" + argumentTypes + ")");
        }
        return definition;
    }

    @NotNull
    public static Map<String, Object> createResolvedFunctionParameters(List<Object> functionArguments, FunctionDefinition definition) {
        Map<String, Object> resolvedFunctionParameters = new HashMap<>(functionArguments.size());
        for (int i = 0; i < functionArguments.size(); i++) {
            resolvedFunctionParameters.put(definition.parameterNames.get(i), functionArguments.get(i));
        }
        return resolvedFunctionParameters;
    }

    private BlueScriptParser.Node getAssignmentTarget(BlueScriptParser.Node node, VariableCollection arguments) {
        BlueScriptParser.Node target = node.children().getFirst();

        if (!target.type().equals(BytescriptTypes.NAME)) {
            throw error("Invalid assignment target", node);
        }

        String name = target.value();

        if (!arguments.variableExists(name)) {
            throw error("Unknown variable: " + name, node);
        }

        return target;
    }

    private Object convertToType(String type, Object value) {
        if (value == null) {
            return null;
        }

        if (type.equals("var")) {
            return value;
        }

        if (type.equals("string")){
            return value;
        }

        if (!(value instanceof Number number)) {
            throw error("Expected a number for " + type + ", found: " + value);
        }

        return switch (type) {
            case "byte" -> number.byteValue();
            case "short" -> number.shortValue();
            case "int" -> number.intValue();
            case "long" -> number.longValue();
            case "float" -> number.floatValue();
            case "double" -> number.doubleValue();
            case "signal" -> Signal.valueOf(number);

            case "bigint" -> {
                if (number instanceof BigInteger bigInteger) {
                    yield bigInteger;
                }

                if (number instanceof BigDecimal bigDecimal) {
                    yield bigDecimal.toBigInteger();
                }

                yield new BigDecimal(number.toString()).toBigInteger();
            }

            case "bigdub" -> {
                if (number instanceof BigDecimal bigDecimal) {
                    yield bigDecimal;
                }

                yield new BigDecimal(number.toString());
            }

            default -> value;
        };
    }

    private boolean truthy(Object value) {
        if (value instanceof Boolean b) {
            return b;
        }
        throw error("Expected a boolean, found: " + value);
    }

    //TODO - maybe I need a bluescript error class or something
    private static RuntimeException error(String message) {
        return new RuntimeException(message);
    }

    private static RuntimeException error(String message, BlueScriptParser.Node node) {
        return new RuntimeException(message + " at line " + node.line());
    }
}