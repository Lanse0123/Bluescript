package lanse.bluescript.types.builtin;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BuiltinClassManager;
import lanse.bluescript.types.builtin.numeric.BlueUnsignedInt;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

public class BlueStack extends BlueObject {

    //As weird as it might be, we are using a Deque instead of a stack because it does the same thing but better
    private final Deque<BlueObject> stack;

    public BlueStack() {
        super(BuiltinClassManager.stackClass);
        this.stack = new ArrayDeque<>();
    }

    @BluescriptMethod
    public void add(BlueObject value) {
        stack.push(Objects.requireNonNull(value, "Cannot push null onto a stack. (MIGHT CHANGE IN FUTURE BUT IDK)"));
    }

    @BluescriptMethod
    public BlueObject pop() {
        return stack.pop();
    }

    @BluescriptMethod
    public void remove() {
        stack.pop();
    }

    @BluescriptMethod
    public BlueObject peek() {
        return stack.peek();
    }

    @BluescriptMethod
    public BlueUnsignedInt size() {
        return new BlueUnsignedInt(stack.size());
    }

    @BluescriptMethod
    public Bool isEmpty() {
        return new Bool(stack.isEmpty());
    }

    @BluescriptMethod
    public Bool contains(BlueObject value) {
        return new Bool(stack.contains(value));
    }

    @BluescriptMethod
    public void clear() {
        stack.clear();
    }

    @Override
    public String toString() {
        if (stack.isEmpty()) {
            return "Stack[]";
        }

        StringBuilder result = new StringBuilder("Stack[top -> ");

        for (BlueObject object : stack) {
            result.append(object).append(", ");
        }

        result.setLength(result.length() - 2);
        result.append(" -> bottom]");

        return result.toString();
    }
}
