package lanse.bluescript.keywordlike;

import java.util.Set;

public class UnsortedKeywords {

    public static boolean contains(String keyword){
        return UNSORTED.contains(keyword) || LOOPS.contains(keyword) || SCOPE.contains(keyword) || CONDITIONS.contains(keyword);
    }

    public static final Set<String> UNSORTED = Set.of(
            "return", "break", "continue", "reverse", "class", "abstract", "hypothetical", "extends", "isa",
            "run", "switch", "case", "default", "stop", "new", "const", "final", "function", "try", "attempt",
            "catch", "capture"
    );

    public static final Set<String> LOOPS = Set.of(
            "loop", "until", "while", "for", "times", "infinite"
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
}
