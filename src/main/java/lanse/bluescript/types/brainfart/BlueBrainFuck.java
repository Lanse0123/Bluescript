package lanse.bluescript.types.brainfart;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.numbers.BlueUnsignedByte;
import lanse.bluescript.types.primitives.string.BlueString;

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
        int previous = 0;

        for (char c : input.toString().toCharArray()) {
            if ((int) c > 255) throw new IllegalArgumentException("Character exceeds byte range: " + c);

            String best = null;
            int bestCost = Integer.MAX_VALUE;

            for (int i = 2; i <= 16; i++) {
                int remainder = (int) c - i * ((int) c / i);
                int base = (int) c / i;
                String candidate = "[-]" + "+".repeat(i) + "[>" + "+".repeat(base) + "<-]>";
                candidate += "+".repeat(remainder);
                int cost = candidate.length() + Math.abs(previous - i);
                if (cost < bestCost) {
                    bestCost = cost;
                    best = candidate;
                }
            }

            int difference = ((int) c - previous + 256) % 256;
            String direct = difference <= 128 ? "+".repeat(difference) : "-".repeat(256 - difference);

            if (direct.length() < bestCost) {
                code.append(direct);
            } else {
                code.append(best);
            }

            code.append('.');
            previous = c;
        }

        return new BlueString(code.toString());
    }


    @Override
    public String toString() {
        return "BrainFart";
    }
}
