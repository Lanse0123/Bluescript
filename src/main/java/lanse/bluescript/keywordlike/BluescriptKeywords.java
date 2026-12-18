package lanse.bluescript.keywordlike;

import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.builtinmacros.BuiltinMacro;

import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.*;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.stream.Collectors;

public class BluescriptKeywords<T extends Enum<T>> {
    private final Map<String, T> keywords;
    private final String keywordType;

    private BluescriptKeywords(Class<T> enumType, Function<T, String> keyExtractor, String keywordType) {
        this.keywords = EnumSet.allOf(enumType).stream().collect(Collectors.toUnmodifiableMap(keyExtractor, e -> e));
        this.keywordType = keywordType;
    }

    public T get(String keyword) {
        if (keywords.containsKey(keyword)) {
            return keywords.get(keyword);
        }
        throw new NoSuchElementException("Unsupported " + keywordType + ": " + keyword);
    }

    public T get(BlueScriptParser.Node node) {
        if (keywords.containsKey(node.value())) {
            return keywords.get(node.value());
        }
        throw new NoSuchElementException("Unsupported " + keywordType + ": " + node.value() + " at line " + node.line());
    }

    public boolean contains(String keyword) {
        return keywords.containsKey(keyword);
    }

    public static BluescriptKeywords<Literals> literals = new BluescriptKeywords<>(Literals.class, literal -> literal.name, "literal");
    public static BluescriptKeywords<Randoms> randoms = new BluescriptKeywords<>(Randoms.class, random -> random.name, "random");
    public static BluescriptKeywords<CompilerDirectives> compilerDirectives = new BluescriptKeywords<>(CompilerDirectives.class, directive -> directive.name().toLowerCase(Locale.ROOT), "compiler directive");
    public static BluescriptKeywords<BinaryMathOperator> binaryMathOperators = new BluescriptKeywords<>(BinaryMathOperator.class, op -> op.symbol, "operator");
    public static BluescriptKeywords<NumericComparisonOperator> numericComparisonOperators = new BluescriptKeywords<>(NumericComparisonOperator.class, op -> op.symbol, "operator");
    public static BluescriptKeywords<BooleanLogicOperator> booleanLogicOperators = new BluescriptKeywords<>(BooleanLogicOperator.class, op -> op.symbol, "operator");
    public static BluescriptKeywords<BuiltinTrigLikeFunctions> builtinTrigLikeFunctions = new BluescriptKeywords<>(BuiltinTrigLikeFunctions.class, func -> func.name, "function");
    public static BluescriptKeywords<AssignmentMathOperator> assignmentMathOperators = new BluescriptKeywords<>(AssignmentMathOperator.class, op -> op.symbol, "operator");

    public enum TokenType {
        STRING(new Color(82, 209, 198)),
        NUMERIC(new Color(0, 222, 255)),
        OPERATOR(Color.WHITE),
        LITERAL(new Color(169, 129, 235)),
        COMPILER_DIRECTIVE(new Color(110, 230, 137)),
        CONDITION(new Color(134, 140, 243)),
        LOOP(new Color(106, 154, 243)),
        MACRO(new Color(33, 135, 216)),
        SCOPE(new Color(89, 198, 193)),
        TYPE_OR_KEYWORD(new Color(116, 163, 255)),
        CLASS(new Color(148, 212, 255)),
        RANDOM(new Color(133, 80, 241)),
        FUNCTION(new Color(81, 145, 245)),
        SEMICOLON(new Color(111, 162, 241)),
        PRIVILEGED(new Color(255, 133, 240)),
        LETHAL(new Color(239, 9, 9, 223)),
        OTHER(Color.WHITE);
        public final SimpleAttributeSet style;
        TokenType(Color color) {
            SimpleAttributeSet style = new SimpleAttributeSet();
            StyleConstants.setForeground(style, color);
            this.style = style;
        }
    }
    public static TokenType tokenStyle(BlueScriptParser.Token token) {
        String keyword = token.text();
        if (token.type() == BlueScriptParser.TokenType.STRING){
            return TokenType.STRING;

        } else if (token.type() == BlueScriptParser.TokenType.NUMERIC) {
            return TokenType.NUMERIC;

        } else if (booleanLogicOperators.contains(keyword) || assignmentMathOperators.contains(keyword) /* || isByteLogicOperator(keyword) */ || binaryMathOperators.contains(keyword) || numericComparisonOperators.contains(keyword) /* || isGenericComparisonOperator(keyword) */) {
            return TokenType.OPERATOR;

        } else if (literals.contains(keyword)) {
            return TokenType.LITERAL;

        } else if (compilerDirectives.contains(keyword)) {
            return TokenType.COMPILER_DIRECTIVE;

        } else if (UnsortedKeywords.LETHAL.contains(keyword)){
            return TokenType.LETHAL;

        } else if (UnsortedKeywords.CONDITIONS.contains(keyword)) {
            return TokenType.CONDITION;

        } else if (UnsortedKeywords.LOOPS.contains(keyword)) {
            return TokenType.LOOP;

        } else if (BuiltinMacro.isBuiltinMacro(keyword)){
            return TokenType.MACRO;

        } else if (UnsortedKeywords.SCOPE.contains(keyword)){
            return TokenType.SCOPE;

        } else if (BlueScriptParser.isType(keyword) || UnsortedKeywords.contains(keyword)) {
            return TokenType.TYPE_OR_KEYWORD;

        } else if (BlueScriptParser.isClass(keyword)){
            return TokenType.CLASS;

        } else if (randoms.contains(keyword)) {
            return TokenType.RANDOM;

        } else if (builtinTrigLikeFunctions.contains(keyword) /* || isOtherFunctionType(keyword) */) {
            return TokenType.FUNCTION;

        } else if (keyword.equals(";")) {
            return TokenType.SEMICOLON;

        } else if (UnsortedKeywords.PRIVILEGED.contains(keyword)) {
            return TokenType.PRIVILEGED;

        } else {
            return TokenType.OTHER;
        }
    }
}
