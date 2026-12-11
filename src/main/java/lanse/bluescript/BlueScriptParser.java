package lanse.bluescript;

import lanse.bluescript.editor.BlueScriptException;
import lanse.bluescript.keywordlike.BluescriptKeywords;
import lanse.bluescript.keywordlike.BytescriptTypes;
import lanse.bluescript.keywordlike.UnsortedKeywords;

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.stream.Collectors;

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

    private final List<Token> tokens;
    private Map<String, String> simpleNameResolution;

    private int pos = 0;

    //TODO - this should not be a variable out here
    private boolean shouldPrintNodes = false;

    //TODO: make an enum
    private static final Set<String> TYPES = Set.of(
            "byte", "short", "int", "long", "signal", "bigint", "bigdub", "float", "double", "var", "array",
            "list", "hashmap", "hashpool", "thread", "threadpool", "char", "string", "random", "boolean"
    );

    //TODO - this shouldnt even exist, it should be auto generated from the standard library
    private static final Set<String> CLASSES = Set.of(
            "TextureKey"
    );

    //TODO - some of these are wrong, mainly the bitwise stuff
    private static final String[] OPERATORS = {
            "xor", ">>>", "<<", ">>", "->", "==", "!=", "<=", ">=",
            "+=", "-=", "*=", "/=", "%=", "++", "--", "and", "or"
    };

    private BlueScriptParser(String thisPackage, String source) {
        BlockingQueue<Token> tokenQueue = new LinkedBlockingQueue<>();
        AtomicReference<Throwable> error = new AtomicReference<>();
        AtomicReference<List<Token>> result = new AtomicReference<>();

        Thread tokenizer = new Thread(() -> {
            try {
                tokenizeInto(source, tokenQueue::add);
            } catch (Throwable e) {
                error.compareAndSet(null, e);
            } finally {
                tokenQueue.add(new Token("<END_TOKENS>", 0, 0, TokenType.STOP));
            }
        }, "tokenizer");

        Thread tokenFilter = new Thread(() -> {
            try {
                result.set(filterTokens(thisPackage, new TokenReader(tokenQueue)));
            } catch (Throwable e) {
                error.compareAndSet(null, e);
            }
        }, "filterer");

        tokenizer.start();
        tokenFilter.start();

        try {
            tokenizer.join();
            tokenFilter.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Parser interrupted", e);
        }

        if (error.get() != null) {
            throw new RuntimeException("Failed to compile BlueScript", error.get());
        }

        tokens = result.get();
    }

    public static Node compile(String thisPackage, String source) {
        BlueScriptParser parser = new BlueScriptParser(thisPackage, source);
        List<Node> statements = new ArrayList<>();

        while (!parser.atEnd()) {
            statements.add(parser.statement());
        }

        printNodes(statements, parser.shouldPrintNodes, 0);

        return new Node(PROGRAM, "", 1, statements);
    }

    public static Node compileFile(String thisPackage, Path path) {
        String source;
        try {
            source = BlueScriptFile.read(path);
        } catch (Exception e){
            e.printStackTrace();
            source = "";
        }

        return compile(thisPackage, source);
    }

    public static List<Token> tokenize(String source) {
        List<Token> out = new ArrayList<>();

        tokenizeInto(source, out::add);

        return out;
    }

    private static void tokenizeInto(String source, Consumer<Token> emit) {
        int i = 0, line = 1, col = 1;

        while (i < source.length()) {
            char c = source.charAt(i);

            if (Character.isWhitespace(c)) {
                if (c == '\n') {
                    line++;
                    col = 1;
                } else {
                    col++;
                }
                i++;
                continue;
            }

            int start = i, startCol = col;

            if (source.startsWith("//", i)) {
                while (i < source.length() && source.charAt(i) != '\n') {
                    i++;
                    col++;
                }
                continue;
            }

            if (source.startsWith("/*", i)) {
                i += 2;
                col += 2;
                while (i < source.length() && !source.startsWith("*/", i)) {
                    if (source.charAt(i++) == '\n') {
                        line++;
                        col = 1;
                    } else {
                        col++;
                    }
                }
                if (i >= source.length()) {
                    throw new RuntimeException("Unterminated comment at line " + line);
                }
                i += 2;
                col += 2;
                continue;
            }

            // Identifiers and keywords
            if (Character.isJavaIdentifierStart(c)) {
                do {
                    i++;
                    col++;
                } while (i < source.length() && Character.isJavaIdentifierPart(source.charAt(i)));
                String text = source.substring(start, i);
                emit.accept(new Token(text, line, startCol, tokenTypeForIdentifier(text)));
                continue;
            }

            // Numbers, including decimals and scientific notation and underscores
            if (Character.isDigit(c)) {
                do {
                    i++;
                    col++;
                } while (i < source.length() && (Character.isDigit(source.charAt(i)) || source.charAt(i) == '_'));

                if (i < source.length() && source.charAt(i) == '.') {
                    do {
                        i++;
                        col++;
                    } while (i < source.length() && (Character.isDigit(source.charAt(i)) || source.charAt(i) == '_'));
                }
                if (i < source.length() && (source.charAt(i) == 'e' || source.charAt(i) == 'E')) {
                    i++;
                    col++;
                    if (i < source.length() && (source.charAt(i) == '+' || source.charAt(i) == '-')) {
                        i++;
                        col++;
                    }
                    int digits = i;
                    while (i < source.length() && (Character.isDigit(source.charAt(i)) || source.charAt(i) == '_')) {
                        i++;
                        col++;
                    }
                    if (digits == i || source.substring(digits, i).replace("_", "").isEmpty()) {
                        throw new RuntimeException("Invalid exponent at line " + line);
                    }
                }
//                String number = source.substring(start, i).replace("_", "");
                emit.accept(new Token(source.substring(start, i), line, startCol, TokenType.NUMERIC));
                continue;
            }

            // Strings: 'text', "text", ''text", ""text'''', """"""text""""", etc as long as both sides match
            if (c == '\'' || c == '"') {
                int startString = i;
                int startLine = line;
                int startColumn = col;

                int openingWeight = 0;

                // Count the weight of the opening quotes.
                while (i < source.length()) {
                    char quote = source.charAt(i);

                    if (quote == '\'') {
                        openingWeight++;
                    } else if (quote == '"') {
                        openingWeight += 2;
                    } else {
                        break;
                    }
                    i++;
                    col++;
                }

                int valueStart = i;
                int end = -1;

                // Search for a closing delimiter with equal weight.
                while (i < source.length()) {
                    char ch = source.charAt(i);

                    if (ch == '\'' || ch == '"') {
                        int closingStart = i;
                        int closingWeight = 0;

                        while (i < source.length()) {
                            char quote = source.charAt(i);
                            if (quote == '\'') {
                                closingWeight++;
                            } else if (quote == '"') {
                                closingWeight += 2;
                            } else {
                                break;
                            }
                            i++;
                            col++;
                        }

                        if (closingWeight == openingWeight) {
                            end = closingStart;
                            break;
                        }

                        throw new RuntimeException("Mismatched string delimiters at line " + startLine);
                    }

                    if (ch == '\n') {
                        line++;
                        col = 1;
                    } else {
                        col++;
                    }
                    i++;
                }

                if (end < 0) {
                    // The only valid empty strings are '' and "".
                    String quotes = source.substring(startString, i);

                    if (quotes.equals("''") || quotes.equals("\"\"")) {
                        emit.accept(new Token("", startLine, startColumn, TokenType.STRING));
                        continue;
                    }

                    throw new RuntimeException("Unterminated string at line " + startLine);
                }

                String value = source.substring(valueStart, end);
                emit.accept(new Token(value, startLine, startColumn, TokenType.STRING));
                continue;
            }

            String op = null;
            for (String candidate : OPERATORS){
                if (source.startsWith(candidate, i)) {
                    op = candidate;
                    break;
                }
            }

            if (op != null) {
                emit.accept(new Token(op, line, col, TokenType.OPERATOR));
                i += op.length();
                col += op.length();
                continue;
            }

            if ("(){}[];,.<>:+-*/%^=!&|".indexOf(c) >= 0) {
                emit.accept(new Token(String.valueOf(c), line, col, TokenType.OPERATOR));
                i++;
                col++;
                continue;
            }

            throw new RuntimeException("Unexpected character '" + c + "' at " + line + ":" + col);
        }

        emit.accept(new Token("<STOP>", line, col, TokenType.STOP));
    }

    private static TokenType tokenTypeForIdentifier(String identifier) {
        if (BluescriptKeywords.compilerDirectives.contains(identifier)) {
            return TokenType.COMPILER_FLAG;
        }
        else if (UnsortedKeywords.contains(identifier)) {
            return TokenType.KEYWORD;
        }
        else {
            return TokenType.IDENTIFIER;
        }
    };

    private List<Token> filterTokens(String thisPackage, TokenReader rawTokens) {
        List<String> pathsToFullFill = new ArrayList<>();
        pathsToFullFill.add(thisPackage);

        List<Token> filteredTokens = new ArrayList<>();
        boolean printTokens = false;

        while (!rawTokens.atEnd()) {
            Token token = rawTokens.take();

            if (token.type() == TokenType.COMPILER_FLAG) {
                String text = token.text();

                switch (BluescriptKeywords.compilerDirectives.get(text)) {
                    case PRINT_TOKENS -> printTokens = true;
                    case PRINT_NODES -> shouldPrintNodes = true;
                    case PACKAGE, IMPORT -> {
                        Token next = rawTokens.take();

                        if (next.type() != TokenType.IDENTIFIER) {
                            throw new RuntimeException("Expected identifier after " + text + " at line " + token.line());
                        }

                        StringBuilder fullImport = new StringBuilder(next.text());

                        while (rawTokens.peek().text().equals(".")) {
                            rawTokens.take();

                            Token part = rawTokens.take();

                            if (part.type() != TokenType.IDENTIFIER) {
                                throw new RuntimeException("Expected identifier after '.' at line " + part.line());
                            }

                            fullImport.append('.').append(part.text());
                        }

                        pathsToFullFill.add(fullImport.toString());
                    }
                }

                Token semicolon = rawTokens.take();

                if (!semicolon.text().equals(";")) {
                    throw new RuntimeException("Expected ';' after compiler directive, got '" + semicolon.text() + "'");
                }

                continue;
            }

            filteredTokens.add(token);
        }

        // Preserve the STOP token for the parser.
        filteredTokens.add(rawTokens.take());
        simpleNameResolution = pathsToFullFill.stream().collect(Collectors.toUnmodifiableMap(path -> path.substring(path.lastIndexOf('.') + 1), path -> path));

        if (printTokens) {
            for (Token token : filteredTokens) {
                System.out.println("[" + token.line() + ":" + token.column() + "] " + token.text());
            }
        }

        return resolveFullClasses(filteredTokens);
    }

    private static class TokenReader {
        private final BlockingQueue<Token> queue;
        private final List<Token> buffer = new ArrayList<>();

        private boolean ended;

        public TokenReader(BlockingQueue<Token> queue) {
            this.queue = queue;
        }

        public Token peek() {
            return peek(0);
        }

        public Token peek(int offset) {
            while (buffer.size() <= offset && !ended) {
                try {
                    Token token = queue.take();

                    if (token.text().equals("<END_TOKENS>")) {
                        ended = true;
                    } else {
                        buffer.add(token);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Token reader interrupted", e);
                }
            }

            if (offset >= buffer.size()) {
                return new Token("<END_TOKENS>", 0, 0, TokenType.STOP);
            }

            return buffer.get(offset);
        }

        public Token take() {
            Token token = peek();
            if (!token.text().equals("<END_TOKENS>")) {
                buffer.removeFirst();
            }
            return token;
        }

        public boolean atEnd() {
            return peek().text().equals("<STOP>") || peek().text().equals("<END_TOKENS>");
        }
    }

    private List<Token> resolveFullClasses(List<Token> tokens) {
        List<Token> resolvedTokens = new ArrayList<>(tokens.size());
        for (Token token : tokens) {
            if (token.type() == TokenType.IDENTIFIER && simpleNameResolution.containsKey(token.text())) {
                resolvedTokens.add(new Token(simpleNameResolution.get(token.text()), token));
            }
            else {
                resolvedTokens.add(token);
            }
        }
        return resolvedTokens;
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
        StringBuilder s = new StringBuilder(simpleNameResolution.getOrDefault(name, name));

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
                    expect("{");
                    return node(CLASS, "abstract " + className, line, block(line));
                }

                case "class" -> {
                    take();
                    String className = name();
                    expect("{");
                    return node(CLASS, className, line, block(line));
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

                    if (count.type() == NAME && count.value().equals("infinite")) {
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
                    Node body = block(line);
                    return node(TRY, "", line, body);
                }

                case "catch", "capture" -> {
                    String errorName;
                    Node body;
                    try {
                        errorName = name();
                        body = block(line);
                        return node(CATCH, errorName, line, body);
                    } catch (Exception ignored){
                        body = block(line);
                    }
                    return node(CATCH, "", line, body);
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

                        //TODO - or expect a code block because enhanced switches?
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
        if (simpleNameResolution.containsKey(next)){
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
            String className = name();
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
            } else if (tokenText.matches("[0-9][0-9_]*(\\.[0-9][0-9_]*)?([eE][+-]?[0-9][0-9_]*)?")) {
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

        // Variable declaration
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

        expect(";");

        return node(DECLARE, constant + " " + access + " " + solitary, line, declarations);
    }
}
