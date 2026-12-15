package lanse.bluescript.keywordlike;

public enum AssignmentMathOperator {
    ADD("+=", BinaryMathOperator.ADD),
    SUB("-=", BinaryMathOperator.SUB),
    MUL("*=", BinaryMathOperator.MUL),
    DIV("/=", BinaryMathOperator.DIV),
    MOD("%=", BinaryMathOperator.MOD);

    AssignmentMathOperator(String symbol, BinaryMathOperator operator) {
        this.symbol = symbol;
        this.operator = operator;
    }

    public final String symbol;
    public final BinaryMathOperator operator;
}
