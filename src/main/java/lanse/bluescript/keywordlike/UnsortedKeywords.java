package lanse.bluescript.keywordlike;

import java.util.Set;

public class UnsortedKeywords {

    public static boolean contains(String keyword){
        return UNSORTED.contains(keyword) || LOOPS.contains(keyword) || SCOPE.contains(keyword) || CONDITIONS.contains(keyword)
                || CONST_KEYWORDS.contains(keyword) || STATIC_KEYWORDS.contains(keyword) || LETHAL.contains(keyword);
    }

    public static final Set<String> UNSORTED = Set.of(
            "return", "break", "continue", "reverse", "class", "abstract", "hypothetical", "extends", "isa",
            "run", "switch", "case", "default", "stop", "new", "function", "try", "attempt", "catch", "capture",
            "returns", "enum", "variant"
    );

    public static final Set<String> CONST_KEYWORDS = Set.of("const", "final");

    public static final Set<String> STATIC_KEYWORDS = Set.of("solitary", "unchaperoned");

    public static final Set<String> LOOPS = Set.of(
            "loop", "until", "while", "for", "times", "infinite", "∞", "in"
    );

    public static final Set<String> SCOPE = Set.of(
            "public", "protected", "private", "activator"
    );

    public static final Set<String> CONDITIONS = Set.of(
            "if", "else", "perchance", "otherwise"
    );

    public static final Set<String> PRIVILEGED = Set.of(
            "privileged"
    );

    public static final Set<String> LETHAL = Set.of(
            "kill", "murder"
    );
}
