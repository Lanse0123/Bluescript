package lanse.bluescript.keywordlike;

public enum BooleanLogicOperator {
    AND("and", (l, r) -> l && r),
    OR("or", (l, r) -> l || r),
    XOR("xor", (l, r) -> l ^ r);

    BooleanLogicOperator(String symbol, Operation operation) {
        this.symbol = symbol;
        this.operation = operation;
    }

    public interface Operation {
        boolean apply(boolean l, boolean r);
    }

    public final String symbol;
    public final Operation operation;
}
