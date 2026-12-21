package lanse.bluestone_os.utils.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

/**
 * Territory of James
 * <br><br>
 * Hi, nice to see you here. I assume that means the line-joining is broken: sorry about that.
 * This goal of this class is to support rewrapping text without having to store the original, so it tries to re-merge
 * everything that was originally one line so it can be split again afterward without dangling characters.
 * I know you didn't want to learn about the Collector interface, so here is a brief rundown of where the code actually is:
 * <ol>
 *     <li>
 *         {@link InternalLine#canAppend(InternalLine)} and {@link InternalLine#canAppend(FormattedLine)}
 *         determine whether two lines can be merged:
 *         <ul>
 *             <li>
 *                 This is what is wrong if lines are incorrectly joining (and losing formatting)
 *                 or if characters are hanging alone when growing the window.
 *             </li>
 *             <li>
 *                 Also check {@link lanse.bluestone_os.utils.gui.FormattedLine.FormatSetting#equals(Object)}
 *                 (some new property might not be checked there if it is no-longer a record).
 *             </li>
 *         </ul>
 *     </li>
 *     <li>
 *         {@link InternalLine#addLine(InternalLine)} and {@link InternalLine#addLine(FormattedLine)}
 *         actually merge the two lines into one:
 *         <ul>
 *             <li>
 *                 They do not check that the lines are safe to merge: {@code canAppend(other)} must be called first to check this.
 *             </li>
 *             <li>
 *                 Other than this, I don't expect them to be problems so I would focus your debugging efforts elsewhere.
 *             </li>
 *         </ul>
 *     </li>
 *     <li>
 *         {@link InternalLine#combiner(List, List)} merges two lists of formatted lines.
 *         In most cases it is pretty simple, but it does have some wonky logic for if the first line of the second list
 *         should be appended to the last line of the first list. This should be fine but could very well be a source of
 *         problems down the line.
 *     </li>
 *     <li>
 *         The rest is fairly simple {@link Collector} stuff, so hopefully it doesn't cause too many problems.
 *     </li>
 * </ol>
 */
class SoftLineBreakRemover implements Collector<FormattedLine, List<SoftLineBreakRemover.InternalLine>, List<FormattedLine>> {
    public static class InternalLine {
        FormattedLine.FormatSetting format;
        StringBuilder text;
        boolean hardBreak;

        private InternalLine(FormattedLine line) {
            format = line.formatting();
            text = new StringBuilder(line.line());
            hardBreak = line.hardLineBreak();
        }

        private boolean canAppend(FormattedLine line) {
            return !hardBreak && format.equals(line.formatting());
        }

        private boolean canAppend(InternalLine line) {
            return !hardBreak && format.equals(line.format);
        }

        private void addLine(FormattedLine additional) {
            text.append(additional.line());
            hardBreak = additional.hardLineBreak();
        }

        private void addLine(InternalLine additional) {
            text.append(additional.text);
            hardBreak = additional.hardBreak;
        }

        private FormattedLine toFormattedLine() {
            return new FormattedLine(text.toString(), format, true);
        }

        private static List<InternalLine> combiner(List<InternalLine> a, List<InternalLine> b) {
            if (a.isEmpty()) {
                return b;
            }
            else if (b.isEmpty()) {
                return a;
            }
            else if (!a.getLast().canAppend(b.getFirst())) {
                a.addAll(b);
                return a;
            }
            else {
                List<InternalLine> result = new ArrayList<>(a.size() + b.size() - 1);
                result.addAll(a.subList(0, a.size() - 1));
                InternalLine merged = a.getLast();
                merged.addLine(b.getFirst());
                result.add(merged);
                result.addAll(b.subList(1, a.size()));
                return result;
            }
        }
    }

    @Override
    public Supplier<List<InternalLine>> supplier() {
        return ArrayList::new;
    }

    @Override
    public BiConsumer<List<InternalLine>, FormattedLine> accumulator() {
        return (result, additional) -> {
            if (!result.isEmpty() && result.getLast().canAppend(additional)) {
                result.getLast().addLine(additional);
            }
            else {
                result.add(new InternalLine(additional));
            }
        };
    }

    @Override
    public BinaryOperator<List<InternalLine>> combiner() {
        return InternalLine::combiner;
    }

    @Override
    public Function<List<InternalLine>, List<FormattedLine>> finisher() {
        return (lines) -> lines.stream().map(InternalLine::toFormattedLine).toList();
    }

    @Override
    public Set<Characteristics> characteristics() {
        return Set.of();
    }
}
