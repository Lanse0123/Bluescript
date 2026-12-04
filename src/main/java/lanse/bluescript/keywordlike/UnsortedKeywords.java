package lanse.bluescript.keywordlike;

import java.util.Set;

public class UnsortedKeywords {

    public static boolean contains(String keyword){
        return UNSORTED.contains(keyword) || FUNCTIONS.contains(keyword) || LOOPS.contains(keyword) || SCOPE.contains(keyword) || CONDITIONS.contains(keyword);
    }

    public static final Set<String> UNSORTED = Set.of(
            "return", "break", "continue", "reverse", "class", "lagtest", "abstract", "extends", "isa",
            "run", "switch", "case", "default", "stop", "new", "const", "final", "function"
    );

    public static final Set<String> FUNCTIONS = Set.of(
        "print", "sort", "lowercase", "uppercase", "sleep"
    );

    public static final Set<String> LOOPS = Set.of(
        "loop", "until", "while", "for", "times"
    );

    public static final Set<String> SCOPE = Set.of(
            "public", "protected", "private", "activator"
    );

    public static final Set<String> CONDITIONS = Set.of(
            "if", "else", "perchance", "otherwise"
    );
}
