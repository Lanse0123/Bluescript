package lanse.bluescript.types.builtin.brainfart;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BuiltinClassManager;
import lanse.bluescript.types.builtin.BlueString;
import lanse.bluescript.types.builtin.numeric.BlueUnsignedByte;

import java.util.ArrayDeque;
import java.util.Arrays;

public class BlueBrainFuck extends BlueObject {

    //As god intended it (jk idk I saw this in a fireship video)
    private static final int MEMORY_SIZE = 30000;

    public BlueBrainFuck() {
        super(BuiltinClassManager.brainFartClass);
    }

    @BluescriptMethod
    public static BlueString parse(BlueString input) {
        BlueUnsignedByte[] list = new BlueUnsignedByte[MEMORY_SIZE];
        Arrays.setAll(list, _ -> new BlueUnsignedByte((byte) 0));
        String code = input.toString();
        StringBuilder output = new StringBuilder();
        int[] jumps = new int[code.length()];
        Arrays.fill(jumps, -1);
        ArrayDeque<Integer> stack = new ArrayDeque<>();
        for (int i = 0; i < code.length(); i++) {
            if (code.charAt(i) == '[') {
                stack.push(i);
            } else if (code.charAt(i) == ']') {
                if (stack.isEmpty()) throw new IllegalArgumentException("Unexpected ']' at " + i);
                int start = stack.pop();
                jumps[start] = i;
                jumps[i] = start;
            }
        }

        if (!stack.isEmpty()) throw new IllegalArgumentException("Unclosed '[' at " + stack.peek());


        int pointer = 0;
        for (int i = 0; i < code.length(); i++) {
            switch (code.charAt(i)) {
                case '>' -> {
                    if (++pointer >= MEMORY_SIZE) throw new IndexOutOfBoundsException("Brainfuck memory overflow");
                }

                case '<' -> {
                    if (--pointer < 0) throw new IndexOutOfBoundsException("Brainfuck memory underflow");
                }

                case '+' -> list[pointer] = new BlueUnsignedByte((byte) ((list[pointer].javaValue().intValue() + 1) & 255));

                case '-' -> list[pointer] = new BlueUnsignedByte((byte) ((list[pointer].javaValue().intValue() - 1) & 255));

                case '.' -> output.append((char) list[pointer].javaValue().intValue());

                case '[' -> {
                    if (list[pointer].javaValue().intValue() == 0) {
                        if (jumps[i] < 0) throw new IllegalStateException("Invalid '[' jump at " + i);
                        i = jumps[i];
                    }
                }

                case ']' -> {
                    if (list[pointer].javaValue().intValue() != 0) {
                        if (jumps[i] < 0) throw new IllegalStateException("Invalid ']' jump at " + i);
                        i = jumps[i];
                    }
                }

                default -> {
                    // Everything else is a comment.
                }
            }
        }

        return new BlueString(output.toString());
    }

    @BluescriptMethod
    public static BlueString convertToBrainFuck(BlueString input) {
        StringBuilder code = new StringBuilder();
        String[] resetCandidates = buildResetCandidates();
        int previous = 0;

        for (char c : input.toString().toCharArray()) {
            if ((int) c > 255) {
                throw new IllegalArgumentException("Character exceeds byte range: " + c);
            }

            int difference = ((int) c - previous + 256) & 255;
            String direct;

            if (difference <= 128) {
                direct = "+".repeat(difference);
            } else {
                direct = "-".repeat(256 - difference);
            }

            String reset = resetCandidates[c];
            if (reset.length() < direct.length()) {
                code.append(reset);
            } else {
                code.append(direct);
            }

            code.append('.');
            previous = c;
        }

        return new BlueString(code.toString());
    }

    private static String[] buildResetCandidates() {
        String[] candidates = new String[256];
        int[] costs = new int[256];
        Arrays.fill(costs, Integer.MAX_VALUE);

        for (int target = 0; target < 256; target++) {
            for (int factor = 2; factor <= 255; factor++) {
                for (int base = 1; base <= 255; base++) {
                    int product = (factor * base) & 255;
                    int difference = (target - product + 256) & 255;
                    int deltaLength = Math.min(difference, 256 - difference);
                    int cost = 9 + factor + base + deltaLength;
                    if (cost >= costs[target]) continue;
                    String candidate = "[-]" + "+".repeat(factor) + "[>" + "+".repeat(base) + "<-]>";
                    if (difference <= 128) {
                        candidate += "+".repeat(difference);
                    } else {
                        candidate += "-".repeat(256 - difference);
                    }

                    candidates[target] = candidate;
                    costs[target] = cost;
                }
            }
        }

        return candidates;
    }

    @Override
    public String toString() {
        return "BrainFart";
    }
}
