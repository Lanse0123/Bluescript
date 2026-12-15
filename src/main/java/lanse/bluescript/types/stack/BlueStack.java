package lanse.bluescript.types.stack;

import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.numbers.U32;

import java.util.Stack;

public class BlueStack extends BlueObject {

    private Stack<?> stack;

    public BlueStack(Stack<?> stack) {
        super(BuiltinClassManager.getBlueStackClass());
        this.stack = stack;
    }

    public U32 size() {
        return new U32(stack.size());
    }

    public void clear(){
        stack.clear();
    }

    @Override
    public String toString() {
        return "Stack[]";
    }
}
