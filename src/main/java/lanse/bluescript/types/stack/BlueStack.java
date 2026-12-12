package lanse.bluescript.types.stack;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.numbers.U32;

import java.util.Stack;

public class BlueStack extends BlueObject {

    private Stack<?> stack;

    public BlueStack(BlueClass clazz, Stack<?> stack) {
        super(clazz);
        this.stack = stack;
    }

    public U32 size() {
        return new U32(getClazz(), stack.size());
    }

    public void clear(){
        stack.clear();
    }

    @Override
    public String toString() {
        return "Stack[]";
    }
}
