package lanse.bluescript.types.primitives.list;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import java.util.List;

public class BlueListClass extends BlueClass {
    public BlueListClass() {
        super("list", BlueList.class);
    }

    @Override
    public BlueList newInstance(List<BlueObject> arguments, BlueClass subclass) {
        return new BlueList(this, arguments);
    }
}
