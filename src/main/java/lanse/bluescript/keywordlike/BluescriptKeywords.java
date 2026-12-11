package lanse.bluescript.keywordlike;

import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.builtinmacros.BuiltinMacro;
import org.intellij.lang.annotations.Flow;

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

    public static Color keywordColor(BlueScriptParser.Token token) {
        String keyword = token.text();
        if (booleanLogicOperators.contains(keyword) || assignmentMathOperators.contains(keyword) /* || isByteLogicOperator(keyword) */ || binaryMathOperators.contains(keyword) || numericComparisonOperators.contains(keyword) /* || isGenericComparisonOperator(keyword) */) {
            return Color.WHITE;

        } else if (literals.contains(keyword)) {
            return new Color(169, 129, 235);

        } else if (token.type() == BlueScriptParser.TokenType.STRING){
            return new Color(82, 209, 198);

        } else if (token.type() == BlueScriptParser.TokenType.NUMERIC) {
            return new Color(0, 222, 255);

        } else if (compilerDirectives.contains(keyword)) {
            return new Color(110, 230, 137);

        } else if (UnsortedKeywords.CONDITIONS.contains(keyword)) {
            return new Color(134, 140, 243);

        } else if (UnsortedKeywords.LOOPS.contains(keyword)) {
            return new Color(106, 154, 243);

        } else if (BuiltinMacro.isBuiltinMacro(keyword)){
            return new Color(33, 135, 216);

        } else if (UnsortedKeywords.SCOPE.contains(keyword)){
            return new Color(89, 90, 198);

        } else if (BlueScriptParser.isType(keyword) || UnsortedKeywords.contains(keyword)) {
            return new Color(113, 119, 247);

        } else if (BlueScriptParser.isClass(keyword)){
            return new Color(96, 185, 248);

        } else if (randoms.contains(keyword)) {
            return new Color(133, 80, 241);

        } else if (builtinTrigLikeFunctions.contains(keyword) /* || isOtherFunctionType(keyword) */) {
            return new Color(81, 145, 245);

        } else if (keyword.equals(";")) {
            return new Color(111, 162, 241);

        } else if (UnsortedKeywords.PRIVILEGED.contains(keyword)){
            return new Color(255, 133, 240);

        } else {
            return Color.WHITE;
        }
    }
}
