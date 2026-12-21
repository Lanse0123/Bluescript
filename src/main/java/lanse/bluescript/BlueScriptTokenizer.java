package lanse.bluescript;

import lanse.bluescript.keywordlike.BluescriptKeywords;
import lanse.bluescript.keywordlike.UnsortedKeywords;

import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

public class BlueScriptTokenizer {

    //TODO - some of these are wrong, mainly the bitwise stuff
    public static final String[] OPERATORS = {
            "xor", ">>>", "<<", ">>", "->", "==", "!=", "<=", ">=",
            "+=", "-=", "*=", "/=", "%=", "++", "--", "and", "or"
    };

    public static List<BlueScriptParser.Token> tokenize(BlueScriptParser parser, String thisPackage, String source){
        BlockingQueue<BlueScriptParser.Token> tokenQueue = new LinkedBlockingQueue<>();
        AtomicReference<Throwable> error = new AtomicReference<>();
        AtomicReference<List<BlueScriptParser.Token>> result = new AtomicReference<>();

        Thread tokenizer = new Thread(() -> {
            try {
                tokenizeInto(source, tokenQueue::add);
            } catch (Throwable e) {
                error.compareAndSet(null, e);
            } finally {
                tokenQueue.add(new BlueScriptParser.Token("<END_TOKENS>", 0, 0, BlueScriptParser.TokenType.STOP));
            }
        }, "tokenizer");

        Thread tokenFilter = new Thread(() -> {
            try {
                result.set(filterTokens(thisPackage, new TokenReader(tokenQueue), parser));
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

        return result.get();
    }

    public static List<BlueScriptParser.Token> tokenize(String source) {
        List<BlueScriptParser.Token> out = new ArrayList<>(source.length() / 4);

        tokenizeInto(source, out::add);

        return out;
    }

    private static void tokenizeInto(String source, Consumer<BlueScriptParser.Token> emit) {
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
            if (Character.isJavaIdentifierStart(c) || c == '∞') {
                do {
                    i++;
                    col++;
                } while (i < source.length() && Character.isJavaIdentifierPart(source.charAt(i)));
                String text = source.substring(start, i);
                emit.accept(new BlueScriptParser.Token(text, line, startCol, tokenTypeForIdentifier(text)));
                continue;
            }

            // Numbers, including decimals and scientific notation and underscores
            if (Character.isDigit(c) || (i + 1 < source.length() && Character.isDigit(source.charAt(i + 1)) && (c == '-' || c == '+'))) {
                if (c == '-' || c == '+') {
                    i++;
                    col++;
                }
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
                    if (digits == i || source.charAt(i - 1) == '_') {
                        throw new RuntimeException("Invalid exponent at line " + line);
                    }
                }
                if (i < source.length() && source.charAt(i) == 'U') {
                    i++;
                    col++;
                }
                //TODO: make a constant somewhere
                if (i < source.length() && Set.of('B', 'S', 'I', 'L').contains(source.charAt(i))) {
                    i++;
                    col++;
                }
//                String number = source.substring(start, i).replace("_", "");
                emit.accept(new BlueScriptParser.Token(source.substring(start, i), line, startCol, BlueScriptParser.TokenType.NUMERIC));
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
                        emit.accept(new BlueScriptParser.Token("", startLine, startColumn, BlueScriptParser.TokenType.STRING));
                        continue;
                    }

                    throw new RuntimeException("Unterminated string at line " + startLine);
                }

                String value = source.substring(valueStart, end);
                emit.accept(new BlueScriptParser.Token(value, startLine, startColumn, BlueScriptParser.TokenType.STRING));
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
                emit.accept(new BlueScriptParser.Token(op, line, col, BlueScriptParser.TokenType.OPERATOR));
                i += op.length();
                col += op.length();
                continue;
            }

            if ("(){}[];,.<>:+-*/%^=!&|".indexOf(c) >= 0) {
                emit.accept(new BlueScriptParser.Token(String.valueOf(c), line, col, BlueScriptParser.TokenType.OPERATOR));
                i++;
                col++;
                continue;
            }

            throw new RuntimeException("Unexpected character '" + c + "' at " + line + ":" + col);
        }

        emit.accept(new BlueScriptParser.Token("<STOP>", line, col, BlueScriptParser.TokenType.STOP));
    }

    private static List<BlueScriptParser.Token> filterTokens(String thisPackage, TokenReader rawTokens, BlueScriptParser parser) {
        List<String> pathsToFullFill = new ArrayList<>();
        pathsToFullFill.add(thisPackage);

        List<BlueScriptParser.Token> filteredTokens = new ArrayList<>();
        boolean printTokens = false;

        while (!rawTokens.atEnd()) {
            BlueScriptParser.Token token = rawTokens.take();

            if (token.type() == BlueScriptParser.TokenType.COMPILER_FLAG) {
                String text = token.text();

                switch (BluescriptKeywords.compilerDirectives.get(text)) {
                    case PRINT_TOKENS -> printTokens = true;
                    case PRINT_NODES -> parser.shouldPrintNodes = true;
                    case PACKAGE, IMPORT -> {
                        BlueScriptParser.Token next = rawTokens.take();

                        if (next.type() != BlueScriptParser.TokenType.IDENTIFIER) {
                            throw new RuntimeException("Expected identifier after " + text + " at line " + token.line());
                        }

                        StringBuilder fullImport = new StringBuilder(next.text());

                        while (rawTokens.peek().text().equals(".")) {
                            rawTokens.take();

                            BlueScriptParser.Token part = rawTokens.take();

                            if (part.type() != BlueScriptParser.TokenType.IDENTIFIER) {
                                throw new RuntimeException("Expected identifier after '.' at line " + part.line());
                            }

                            fullImport.append('.').append(part.text());
                        }

                        pathsToFullFill.add(fullImport.toString());
                    }
                }

                BlueScriptParser.Token semicolon = rawTokens.take();

                if (!semicolon.text().equals(";")) {
                    throw new RuntimeException("Expected ';' after compiler directive, got '" + semicolon.text() + "'");
                }

                continue;
            }

            filteredTokens.add(token);
        }

        // Preserve the STOP token for the parser.
        filteredTokens.add(rawTokens.take());

        Map<String, String> resolutions = new HashMap<>();
        for (String path : pathsToFullFill) {
            resolutions.put(path.substring(path.lastIndexOf('.') + 1), path);
        }
        parser.simpleNameResolution = Map.copyOf(resolutions);
        parser.resolvedNames = new HashSet<>(resolutions.values());

        if (printTokens) {
            for (BlueScriptParser.Token token : filteredTokens) {
                System.out.println("[" + token.line() + ":" + token.column() + "] " + token.text());
            }
        }

        return resolveFullClasses(filteredTokens, parser);
    }

    private static BlueScriptParser.TokenType tokenTypeForIdentifier(String identifier) {
        if (BluescriptKeywords.compilerDirectives.contains(identifier)) {
            return BlueScriptParser.TokenType.COMPILER_FLAG;
        }
        else if (UnsortedKeywords.contains(identifier)) {
            return BlueScriptParser.TokenType.KEYWORD;
        }
        else {
            return BlueScriptParser.TokenType.IDENTIFIER;
        }
    }

    private static List<BlueScriptParser.Token> resolveFullClasses(List<BlueScriptParser.Token> tokens, BlueScriptParser parser) {
        List<BlueScriptParser.Token> resolvedTokens = new ArrayList<>(tokens.size());
        for (BlueScriptParser.Token token : tokens) {
            if (token.type() == BlueScriptParser.TokenType.IDENTIFIER && parser.simpleNameResolution.containsKey(token.text())) {
                resolvedTokens.add(new BlueScriptParser.Token(parser.simpleNameResolution.get(token.text()), token));
            }
            else {
                resolvedTokens.add(token);
            }
        }
        return resolvedTokens;
    }

    private static class TokenReader {
        private final BlockingQueue<BlueScriptParser.Token> queue;
        private final List<BlueScriptParser.Token> buffer = new ArrayList<>();

        private boolean ended;

        public TokenReader(BlockingQueue<BlueScriptParser.Token> queue) {
            this.queue = queue;
        }

        public BlueScriptParser.Token peek() {
            return peek(0);
        }

        public BlueScriptParser.Token peek(int offset) {
            while (buffer.size() <= offset && !ended) {
                try {
                    BlueScriptParser.Token token = queue.take();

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
                return new BlueScriptParser.Token("<END_TOKENS>", 0, 0, BlueScriptParser.TokenType.STOP);
            }

            return buffer.get(offset);
        }

        public BlueScriptParser.Token take() {
            BlueScriptParser.Token token = peek();
            if (!token.text().equals("<END_TOKENS>")) {
                buffer.removeFirst();
            }
            return token;
        }

        public boolean atEnd() {
            return peek().text().equals("<STOP>") || peek().text().equals("<END_TOKENS>");
        }
    }
}
