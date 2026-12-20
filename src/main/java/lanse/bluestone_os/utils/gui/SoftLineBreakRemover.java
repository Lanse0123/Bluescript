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
