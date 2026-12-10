package lanse.bluescript;

import lanse.bluescript.types.primitives.lagtester.LagTester;

public class JavaSpeedTestComparison {

    /** Roughly 0.00594s to run **/
    public static void main(String[] args) {

        int count = 0;

//        LagTester lagTester = new LagTester();
//        lagTester.start("lag");

        for(int i = 0; i < 10_000_000; i++) {
            count++;
        }

        System.out.println(count);
//        lagTester.stop();
    }
}
