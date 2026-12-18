package lanse.bluescript.keywordlike;

public enum BytescriptTypes {
    PROGRAM,
    BLOCK,
    CLASS,
    ENUM,
    DECLARE,
    NUMBER,
    IF,
    LOOP,
    WHILE,
    FOR,
    FOREACH,
    UNTIL,
    RUN,
    BREAK,
    CONTINUE,
    RETURN, //TODO: handle in evaluate()
    FUNCTION,
    LIFETIME,
    VARIABLE,
    ENTRY,
    MEMBER,
    NEW,
    EXPRESSION,
    EMPTY,
    STOP,
    KILL,
    STRING,
    LITERAL,
    RANDOM,
    NAME,
    BINARY,
    UNARY, //TODO: handle in evaluate()
    LIST,
    MAP,
    INDEX,
    POSTFIX,
    CALL,
    PARAM, //TODO: handle in evaluate()
    SWITCH, //TODO: handle in evaluate()
    CASE,
    DEFAULT,
    IMPORT,
    PACKAGE,
    SPAWN,
    TRY,
    CATCH,
    VARIANT;

    //TODO - all bytescript things like the capitalized ones should be centralized here
    // They dont need colors bc they never render (for now)
}
