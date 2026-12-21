package lanse.bluescript;

import lanse.bluescript.editor.BlueScriptException;
import lanse.bluescript.keywordlike.BluescriptKeywords;
import lanse.bluescript.keywordlike.BytescriptTypes;
import lanse.bluescript.keywordlike.UnsortedKeywords;

import java.nio.file.Path;
import java.util.*;

import static lanse.bluescript.keywordlike.BytescriptTypes.*;

/** Written by Lanse
 * <br><br>
 * Design document: <a href="https://docs.google.com/document/d/1B5_3rjbn0x2iqrukxPX_w6F2f6mxjuYiTA-BDHS_Odo/edit?tab=t.0">...</a> **/
public class BlueScriptParser {

    public record Node(BytescriptTypes type, String value, int line, List<Node> children) {
        public record DFS(Stack<DfsEntry> stack) implements Iterator<Node> {
            private static class DfsEntry {
                Node node;
                int childIndex;
                private DfsEntry(Node node, int childIndex) {
                    this.node = node;
                    this.childIndex = childIndex;
                }
            }

            private DFS(Node node) {
                this(createStack(node));
            }

            private static Stack<DfsEntry> createStack(Node node) {
                Stack<DfsEntry> stack = new Stack<>();
                stack.push(new DfsEntry(node, -1));
                return stack;
            }

            @Override
            public boolean hasNext() {
                return !stack.isEmpty();
            }

            @Override
            public Node next() {
                DfsEntry bottom = stack.peek();
                Node value;
                if (bottom.childIndex == -1) {
                    value = bottom.node;
                }
                else {
                    value = bottom.node.children().get(bottom.childIndex);
                }
                advance();
                return value;
            }

            private void advance() {
                DfsEntry bottom = stack.peek();
                bottom.childIndex++;
                while (bottom.childIndex >= bottom.node.children().size()) {
                    stack.pop();
                    if (stack.empty()) {
                        return;
                    }
                    bottom = stack.peek();
                    bottom.childIndex++;
                }
                Node child = bottom.node.children().get(bottom.childIndex);
                stack.push(new DfsEntry(child, -1));
            }
        }

        public Iterable<Node> dfs() {
            return () -> new DFS(this);
        }
    }

    public enum TokenType {
        STRING,
        NUMERIC,
        KEYWORD,
        IDENTIFIER,
        OPERATOR,
        STOP,
        COMPILER_FLAG
    }

    public record Token(String text, int line, int column, TokenType type) {
        public Token(String text, Token token) {
            this(text, token.line, token.column, token.type);
        }
    }

    private final String thisPackage;
    private final List<Token> tokens;
    public Map<String, String> simpleNameResolution;
    public Set<String> resolvedNames;
    private final Set<String> localNameResolution = new HashSet<>();

    private int pos = 0;

    //TODO - this should not be a variable out here
    public boolean shouldPrintNodes = false;

    //TODO: make an enum
    private static final Set<String> TYPES = Set.of(
            "byte", "short", "int", "long", "ubyte", "ushort", "uint", "ulong", "signal", "bigint", "bigdub", "float", "double", "var", "array",
            "list", "hashmap", "hashpool", "thread", "threadpool", "char", "string", "random", "boolean"
    );

    //TODO - this shouldnt even exist, it should be auto generated from the standard library
    private static final Set<String> CLASSES = Set.of(
            "TextureKey", "Stack", "Window", "Panel", "Graphics", "Date"
    );

    protected BlueScriptParser(String thisPackage, String source) {
        tokens = BlueScriptTokenizer.tokenize(this, thisPackage, source);
        this.thisPackage = thisPackage;
    }

    public static Node compile(String thisPackage, String source, BlueProgramInterpreter programInterpreter) {
        BlueScriptParser parser = new BlueScriptParser(thisPackage, source);

        List<Node> statements = new ArrayList<>();

        while (!parser.atEnd()) {
            statements.add(parser.statement());
        }

        printNodes(statements, parser.shouldPrintNodes, 0);

        return new Node(PROGRAM, "", 1, statements);
    }

    public static Node compileFile(String thisPackage, Path path, BlueProgramInterpreter programInterpreter) {
        String source;
        try {
            source = BlueScriptFile.read(path);
        } catch (Exception e){
            e.printStackTrace();
            source = "";
        }

        return compile(thisPackage, source, programInterpreter);
    }

    private Node statement() {
        int line = peek().line();

        // Don't treat string literals as statement keywords.
        // Also means we will not support raw identifiers (https://doc.rust-lang.org/rust-by-example/compatibility/raw_identifiers.html)
        if (peek().type() != TokenType.STRING) {
            switch (peek().text()) {
                case "{" -> {
                    take();
                    return block(line);
                }

                case "abstract", "hypothetical" -> {
                    take();
                    expect("class");
                    String className = name();
                    localNameResolution.add(className);
                    expect("{");
                    return node(CLASS, "abstract " + className, line, block(line));
                }

                case "class" -> {
                    take();
                    String className = name();
                    localNameResolution.add(className);
                    expect("{");
                    return node(CLASS, className, line, block(line));
                }

                case "enum" -> {
                    take();
                    String enumName = name();
                    localNameResolution.add(enumName);
                    expect("{");
                    return node(ENUM, enumName, line, block(line));
                }

                case "if", "perchance" -> {
                    take();
                    expect("(");
                    Node condition = expression();
                    //TODO - this doesnt work with something like if (true and false) because it expects ) before "and"
                    expect(")");

                    Node yes = statement();

                    if (match("else", "otherwise")) {
                        Node no = statement();
                        return node(IF, "", line, condition, yes, no);
                    }

                    return node(IF, "", line, condition, yes);
                }

                case "loop" -> {
                    take();
                    expect("(");
                    Node count = expression();
                    expect("times");
                    expect(")");
                    Node body = statement();

                    if (count.type() == NAME && (count.value().equals("infinite") || count.value.equals("∞"))) {
                        return node(WHILE, "", line, node(LITERAL, "true", line), body);
                    }

                    return node(LOOP, "", line, count, body);
                }

                case "while", "until" -> {
                    take();
                    expect("(");
                    Node condition = expression();
                    expect(")");
                    Node body = statement();
                    return node(WHILE, "", line, condition, body);
                }

                case "for" -> {
                    take();
                    expect("(");

                    int offset = 0;
                    boolean isEnhanced = false;

                    while (!peek(offset).text.equals(")") && !peek(offset).text.equals(";")) {
                        if (peek(offset).type != TokenType.STRING && peek(offset).text.equals("in")) {
                            isEnhanced = true;
                        }

                        offset++;
                    }

                    if (isEnhanced) {
                        String declaredType = type();
                        String declaredName = name();

                        Node variable = parseVariableDeclaration(declaredType, declaredName, line, false, false, "", false);

                        expect("in");

                        Node iterable = expression();

                        expect(")");

                        Node body = statement();

                        return node(FOREACH, "", line, variable, iterable, body);
                    }

                    Node initializer;
                    //For now I am being compatible, but empty in front of first ; should not be allowed
                    if (match(";")) {
                        initializer = node(EMPTY, "", line);
                    } else {
                        // Handles declarations and expressions bc statement() consumes the first semicolon.
                        initializer = statement();
                    }

                    Node condition;
                    //For now I am being compatible, but empty in front of first ; should not be allowed
                    if (match(";")) {
                        condition = node(LITERAL, "true", line);
                    } else {
                        condition = expression();
                        expect(";");
                    }

                    Node update;
                    if (match(")")) {
                        update = node(EMPTY, "", line);
                    } else {
                        update = expression();
                        expect(")");
                    }

                    Node body = statement();

                    return node(FOR, "", line, initializer, condition, update, body);
                }

                case "run" -> {
                    take();
                    expect("(");
                    String threadName = name();
                    expect(")");

                    if (match(";")) {
                        return node(SPAWN, threadName, line);
                    }

                    if (check("{")) {
                        take();
                        Node body = block(line);
                        Node thread = node(VARIABLE, threadName, line);
                        return node(RUN, "", line, thread, body);
                    }

                    throw error("Expected ';' or '{' after run(" + threadName + ")");
                }

                //TODO - fix how this needs an extra }
                case "try", "attempt" -> {
                    take();
                    expect("{");
                    Node body = block(line);
                    return node(TRY, "", line, body);
                }

                case "catch", "capture" -> {
                    take();
                    String errorName = "";
                    Node body;
                    if (identifier(peek())) {
                        errorName = name();
                    }
                    expect("{");
                    body = block(line);
                    return node(CATCH, errorName, line, body);
                }

                case "function" -> {
                    take();
                    String name = name();
                    expect("(");
                    List<Node> parameters = parameters(line);
                    expect("{");
                    Node body = block(line);
                    parameters.addLast(body);
                    return node(FUNCTION, name, line, parameters);
                }

                case "switch" -> {
                    take();
                    expect("(");
                    Node value = expression();
                    expect(")");
                    expect("{");

                    List<Node> parts = new ArrayList<>();
                    parts.add(value);

                    while (!match("}")) {
                        int caseLine = peek().line();
                        Node label;

                        if (match("case")) {
                            label = expression();
                        } else if (match("default")) {
                            label = node(DEFAULT, "", caseLine);
                        } else {
                            throw error("Expected case or default");
                        }

                        if (!match("->")) {
                            expect(":");
                        }

                        List<Node> body = new ArrayList<>();
                        body.add(label);

                        while (!check("case") && !check("default") && !check("}") && !atEnd()) {
                            body.add(statement());
                        }

                        parts.add(node(CASE, "", caseLine, body));
                    }

                    return node(SWITCH, "", line, parts);
                }

                case "break", "continue", "reverse" -> {
                    String keyword = take().text();
                    expect(";");
                    return node(BytescriptTypes.valueOf(keyword.toUpperCase(Locale.ROOT)), "", line);
                }

                case "kill", "murder" -> {
                    take();
                    String value = name();
                    expect(";");
                    return node(KILL, value, line);
                }

                case "stop" -> {
                    take();

                    if (match(";")) {
                        return node(STOP, "", line);
                    }

                    Node target = expression();
                    expect(";");

                    return node(STOP, "", line, target);
                }

                case "return" -> {
                    take();

                    if (match(";")) {
                        return node(RETURN, "", line);
                    }

                    Node value = expression();
                    expect(";");
                    return node(RETURN, "", line, value);
                }

                case "variant" -> {
                    take();

                    String variantName = name();

                    List<Node> containedClasses = new ArrayList<>();
                    if (match("(")) {
                        containedClasses = parameters(line);
                    }

                    expect(";");
                    return node(VARIANT, variantName, line, containedClasses);
                }

                case "import" -> {
                    take();
                    String importPath = name();
                    expect(";");
                    return node(IMPORT, importPath, line);
                }

                case "package" -> {
                    take();
                    String folderPath = name();
                    expect(";");
                    return node(PACKAGE, folderPath, line);
                }
            }
        }

        ///////////////////////////////////////////////////////////////////////////////////////////////////////////////

        // Declarations and functions and stuff
        boolean constant = match(UnsortedKeywords.CONST_KEYWORDS);
        String access = "";

        if (match(UnsortedKeywords.SCOPE)) {
            access = tokens.get(pos - 1).text();
        }

        boolean solitary = match(UnsortedKeywords.STATIC_KEYWORDS);

        if (match("function")) {
            String declaredName = name();
            return parseTypedDeclaration("void", declaredName, line, constant, solitary, access);
        }

        String next = peek().text();
        if (resolvedNames.contains(next) || localNameResolution.contains(next)){
            Node classNode = doAmbiguousMagicClazzHellOfDoom(next, line, constant, solitary, access);
            if (classNode != null){
                return classNode;
            }
        }

        if (isType(next)) {
            String declaredType = type();
            String declaredName = name();
            return parseTypedDeclaration(declaredType, declaredName, line, constant, solitary, access);
        }

        if (isClass(next)) {
            int start = pos;

            String declaredType = type();

            if (identifier(peek())) {
                String declaredName = name();
                return parseTypedDeclaration(declaredType, declaredName, line, constant, solitary, access);
            }

            pos = start;
        }

        Node expr = expression();
        expect(";");
        return node(EXPRESSION, "", line, expr);
    }

    private Node doAmbiguousMagicClazzHellOfDoom(String className, int line, boolean constant, boolean solitary, String access) {
        int start = pos;

        String declaredType = type();

        if (!identifier(peek())) {
            pos = start;
            return null;
        }

        String declaredName = name();

        return parseTypedDeclaration(declaredType, declaredName, line, constant, solitary, access);
    }

    private Node block(int line) {
        List<Node> body = new ArrayList<>();
        while (!check("}") && !atEnd()) {
            body.add(statement());
        }
        expect("}");
        return node(BLOCK, "", line, body);
    }


    private int precedence(String op) {
        return switch (op) {
            case "=", "+=", "-=", "*=", "/=", "%=" -> 1;
            case "or" -> 2;
            case "xor" -> 3;
            case "and" -> 4;
            case "bor" -> 5;
            case "bxor" -> 6;
            case "band" -> 7;
            case "==", "!=" -> 8;
            case "<", "<=", ">", ">=" -> 9;
            case "blshift", "brshift", "burshift" -> 10;
            case "+", "-" -> 11;
            case "*", "/", "%" -> 12;
            case "^" -> 13;
            default -> -1;
        };
    }

    private Node expression() {
        return binary(1);
    }

    @SuppressWarnings("all")
    private Node binary(int minimum) {
        Node left = unary();

        while (true) {
            String op = peek().text();
            int priority = precedence(op);
            if (priority < minimum) {
                break;
            }

            Token operator = take();
            boolean rightAssociative = priority == 1 || op.equals("^");
            Node right = binary(rightAssociative ? priority : priority + 1);
            left = node(BINARY, op, operator.line(), left, right);
        }

        return left;
    }

    private Node unary() {
        int line = peek().line();

        if (match("-", "+", "NOT", "BNOT", "!")) {
            String op = tokens.get(pos - 1).text();
            return node(UNARY, op, line, unary());
        }

        if (match("new")) {
            String className = type();
            if (match(".")) {
                String enumVariant = name();
                expect("(");
                List<Node> args = arguments();
                Node enumVariantNode = node(MEMBER, enumVariant, line, args);
                return postfix(node(NEW, className, line, enumVariantNode));
            }
            expect("(");
            List<Node> args = arguments();
            return postfix(node(NEW, className, line, args));
        }

        if (match("[")) {
            return postfix(collectionLiteral(line));
        }

        Node value;

        if (match("(")) {
            value = expression();
            expect(")");
        } else {
            Token token = take();
            String tokenText = token.text();
            int tokenLine = token.line();

            if (token.type() == TokenType.STRING) {
                value = node(STRING, tokenText, tokenLine);
            } else if (tokenText.matches("[+-]?([0-9][0-9_]*(U?[BSIL]?|(\\.[0-9][0-9_]*)?([eE][+-]?[0-9][0-9_]*)?)|([Ii]nf(inity)?|∞))")) {
                value = node(NUMBER, tokenText.replace("_", ""), tokenLine);
            } else if (BluescriptKeywords.literals.contains(tokenText)) {
                value = node(LITERAL, tokenText, tokenLine);
            } else if (BluescriptKeywords.randoms.contains(tokenText)) {
                value = node(RANDOM, tokenText, tokenLine);
            } else if (identifier(token) || token.type() == TokenType.KEYWORD) {
                value = node(NAME, tokenText, tokenLine);
            } else {
                throw error("Expected expression");
            }
        }

        return postfix(value);
    }

    private List<Node> parameters(int line) {
        List<Node> args = new ArrayList<>();
        if (!check(")")) {
            do {
                Node type = node(NAME, type(), line);
                Node param = node(NAME, name(), line, type);
                args.add(param);
            } while (match(","));
        }
        expect(")");
        return args;
    }

    private List<Node> arguments() {
        List<Node> args = new ArrayList<>();
        if (!check(")")) {
            do {
                args.add(expression());
            } while (match(","));
        }
        expect(")");
        return args;
    }

    private Node postfix(Node value) {
        while (true) {
            if (match(".")) {
                value = node(MEMBER, name(), value.line(), value);

            } else if (match("(")) {
                List<Node> args = new ArrayList<>();
                args.add(value);
                args.addAll(arguments());
                value = node(CALL, "", value.line(), args);

            } else if (match("[")) {
                Node index = expression();
                expect("]");
                value = node(INDEX, "", value.line(), value, index);

            } else if (match("++", "--")) {
                Token operator = tokens.get(pos - 1);

                if (!value.type().equals(NAME) && !value.type().equals(MEMBER) && !value.type().equals(INDEX)) {
                    throw error("Invalid operand for " + operator.text());
                }

                //++++++++++++++++++ ------------------------ +++++++++ -- ++ ----------- +++++++++++++++++++++++
                StringBuilder operators = new StringBuilder(operator.text());
                String single = operator.text().equals("++") ? "+" : "-";
                String doubleOp = single + single;

                while (match(single, doubleOp)) {
                    operators.append(tokens.get(pos - 1).text());
                }

                value = node(POSTFIX, operators.toString(), operator.line(), value);

            } else {
                return value;
            }
        }
    }

    //TODO - this might've benefitted from having the previous context tokens
    private Node collectionLiteral(int line) {
        //Empty collection is currently an empty list, but it might need previous context
        if (match("]")) {
            return node(LIST, "", line, List.of());
        }

        Node first = expression();

        // A colon after the first expression means this is a map
        if (match(":")) {
            List<Node> entries = new ArrayList<>();

            Node value = expression();
            entries.add(node(ENTRY, "", first.line(), first, value));

            while (match(",")) {
                if (check("]")) {
                    break;
                }

                Node key = expression();
                expect(":");

                Node entryValue = expression();
                entries.add(node(ENTRY, "", key.line(), key, entryValue));
            }

            expect("]");
            return node(MAP, "", line, entries);
        }

        // If not a map, then its a list
        List<Node> values = new ArrayList<>();
        values.add(first);

        while (match(",")) {
            if (check("]")) {
                break;
            }

            values.add(expression());
        }

        expect("]");
        return node(LIST, "", line, values);
    }

    private Node parseVariableDeclaration(String declaredType, String declaredName, int line, boolean constant, boolean solitary, String access, boolean expectSemicolon) {
        List<Node> declarations = new ArrayList<>();

        do {
            List<Node> parts = new ArrayList<>();

            if (match("<")) {
                Token lifetime = take();
                String duration = lifetime.text();

                if (check("s")) {
                    duration += take().text();
                }

                expect(">");
                parts.add(node(LIFETIME, duration, lifetime.line()));
            }

            if (match("=")) {
                parts.add(expression());
            }

            declarations.add(node(VARIABLE, declaredType + " " + declaredName, line, parts));

            if (!match(",")) {
                break;
            }

            declaredName = name();
        } while (true);

        if (expectSemicolon) {
            expect(";");
        }

        Node node = node(DECLARE, constant + " " + access + " " + solitary, line, declarations);

        return node;
    }

    private Node parseTypedDeclaration(String declaredType, String declaredName, int line, boolean constant, boolean solitary, String access) {
        // Function declaration
        if (match("(")) {
            List<Node> parts = parameters(line);

            if (match("returns")) {
                declaredType = type();
            }

            expect("{");
            parts.add(block(line));

            return node(FUNCTION, solitary + " " + access + " " + declaredType + " " + declaredName, line, parts);
        }

        return parseVariableDeclaration(declaredType, declaredName, line, constant, solitary, access, true);
    }

    //Recursion fun
    private static void printNodes(List<Node> statements, boolean shouldPrintStatements, int indent) {
        if (!shouldPrintStatements) return;
        for (Node node : statements){
            System.out.println(" ".repeat(indent) + "[" + node.line + ":" + node.value + ":" + node.type + "]");
            printNodes(node.children, true, indent + 2);
        }
    }

    private Token peek() {
        return tokens.get(pos);
    }

    private Token peek(int offset) {
        return tokens.get(Math.min(pos + offset, tokens.size() - 1));
    }

    private boolean check(String text) {
        return peek().type() != TokenType.STRING && peek().text().equals(text);
    }

    private boolean match(String... values) {
        for (String value : values) {
            if (check(value)) {
                pos++;
                return true;
            }
        }
        return false;
    }

    private boolean match(Collection<String> values) {
        for (String value : values) {
            if (check(value)) {
                pos++;
                return true;
            }
        }
        return false;
    }

    private Token take() {
        return tokens.get(pos++);
    }

    private void expect(String text) {
        if (!check(text)) {
            throw error("Expected '" + text + "', found '" + peek().text() + "'");
        }

        take();
    }

    private boolean atEnd() {
        return check("<STOP>");
    }

    private BlueScriptException error(String message) {
        return new BlueScriptException(message, peek().line(), peek().column());
    }

    private boolean identifier(Token token) {
        return token.type() == TokenType.IDENTIFIER && !token.text().isEmpty() && Character.isJavaIdentifierStart(token.text().charAt(0));
    }

    private String name() {
        if (!identifier(peek())) {
            throw error("Expected identifier");
        }
        return take().text();
    }

    private Node node(BytescriptTypes type, String value, int line, Node... children) {
        return new Node(type, value, line, List.of(children));
    }

    private Node node(BytescriptTypes type, String value, int line, List<Node> children) {
        return new Node(type, value, line, List.copyOf(children));
    }

    public static boolean isType(String s) {
        return TYPES.contains(s);
    }

    public static boolean isClass(String s) {
        return CLASSES.contains(s);
    }

    private String type() {
        String name = name();
        StringBuilder s = new StringBuilder();
        if (localNameResolution.contains(name)) {
            s.append(thisPackage);
            s.append('.');
            s.append(name);
        }
        else {
            s.append(simpleNameResolution.getOrDefault(name, name));
        }

        if (match("<")) {
            s.append("<").append(type());
            while (match(",")) {
                s.append(",").append(type());
            }
            expect(">");
            s.append(">");
        }

        while (match("[")) {
            expect("]");
            s.append("[]");
        }

        return s.toString();
    }
}
