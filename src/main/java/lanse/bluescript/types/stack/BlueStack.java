package lanse.bluescript.types.stack;

import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.numbers.BlueUnsignedInt;

import java.util.Stack;

public class BlueStack extends BlueObject {

    private Stack<?> stack;

    public BlueStack() {
        super(BuiltinClassManager.getBlueStackClass());
        this.stack = new Stack<>();
    }

    public BlueUnsignedInt size() {
        return new BlueUnsignedInt(stack.size());
    }

    public void clear(){
        stack.clear();
    }

    @Override
    public String toString() {
        return "Stack[]";
    }
}
