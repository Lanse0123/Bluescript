package lanse.bluescript.types.primitives.lagtester;

public class JavaLagTester {

    private String label;
    private long startTime;
    private boolean running;

    public void start(String label) {
        this.startTime = System.nanoTime();
        this.running = true;
        this.label = label;
    }

    public void stop() {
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
}
