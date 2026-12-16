package lanse.bluescript.types.primitives.lagtester;

import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.string.BlueString;

public class LagTester extends BlueObject {
    private final BlueString label;
    private long startTime;
    private boolean running;

    public LagTester(BlueString label) {
        super(BuiltinClassManager.getLagTesterClass());
        this.label = label;
        begin();
    }

    private void begin() {
        this.startTime = System.nanoTime();
        this.running = true;
    }

    public void finish() {
        if (!running) {
            System.out.println(label + " is not running.");
            return;
        }
        long endTime = System.nanoTime();
        long durationNs = endTime - startTime;

        double ms = durationNs / 1000000.0;
        double seconds = ms / 1000.0;

        System.out.println("[" + label + "] Elapsed: " + ms + "ms (" + seconds + "s)");
        running = false;
    }

    @Override
    public String toString() {
        return label.toString();
    }
}
