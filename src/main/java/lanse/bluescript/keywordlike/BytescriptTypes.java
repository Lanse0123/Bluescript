package lanse.bluescript.keywordlike;

public enum BytescriptTypes {
    PROGRAM,
    BLOCK,
    CLASS,
    DECLARE,
    NUMBER,
    IF,
    LOOP,
    WHILE,
    FOR,
    UNTIL,
    SORT,
    LAGTEST,
    SLEEP,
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
    IMPORT, //TODO - the only thing IMPORT does is make a class use it's simple name from the last part of a package.
            // In JVM Bytecode, all classes use their full package name, like lanse.bonkuniverse.share.core.celestial.Celestial,
            // And so when Java becomes bytecode, the imports are removed, and it searches through the file to replace the simple
            // names and convert them back into full names. This just makes it easier for java to deal with it.
    PACKAGE, SPAWN; //TODO - should be auto generated to match the folder path starting at the root of the project.

    //TODO - all bytescript things like the capitalized ones should be centralized here
    // They dont need colors bc they never render (for now)
}
