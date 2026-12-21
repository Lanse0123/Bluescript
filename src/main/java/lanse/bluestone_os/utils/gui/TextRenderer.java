package lanse.bluestone_os.utils.gui;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Territory of James
 * <br><br>
 * Allows laying out, drawing and putting backgrounds and borders around multiline text.
 * Basic usage has three phases:
 * <ol>
 *     <li>Creation: <ul>
 *         <li>Call {@link TextRenderer#TextRenderer(String text, int padding)} with a string potentially containing newlines and the padding</li>
 *         <li>(or you can call {@link TextRenderer#TextRenderer(Stream<FormattedLine> lines, int padding)} if you want to apply custom formatting (font style, color) to each line)</li>
 *         <li>Call {@link setCenter(boolean true)} if you want the text to be centered within its bounding box (you are responsible for centering the bounding box itself however)</li>
 *         <li>Call {@link setTextColor}, {@link setBackgroundColor} and/or {@link setBorderColor} as needed</li>
 *     </ul></li>
 *     <li>Sizing: <ul>
 *         <li>Call {@link size(Graphics)} or {@link size(Graphics, int maxWidth)} to trigger the internal layout, and get the resulting bounding box</li>
 *         <li>Use the returned size to calculate the starting position (eg. {@code int startX = (width - bounds.width) / 2;})</li>
 *         <li>Note: if your text isn't changing, this is a good step to cache this object, since calling {@link size(Graphics)} is somewhat expensive.</li>
 *     </ul></li>
 *     <li>Drawing: {@link drawBackground}, {@link drawBorder} and then {@link draw(Graphics g2d, int startX, int startY)} to draw the text on top of both.</li>
 * </ol>
 */
public class TextRenderer {
    private FormattedLine[] lines;
    private Rectangle bounds;
    private final int padding;
    private Color textColor = Color.BLACK;
    private Color backgroundColor = Color.WHITE;
    private Color borderColor = Color.BLUE;
    private boolean center = false;

    public TextRenderer(String text, int padding) {
        updateText(text);
        this.padding = padding;
    }

    public TextRenderer(Stream<FormattedLine> formattedLines, int padding) {
        lines = addExtraLineBreaks(formattedLines);
        this.padding = padding;
    }

    public void setCenter(boolean value) {
        center = value;
    }

    public void setMinWidth(int width) {
        bounds.width = Math.max(bounds.width, width);
    }

    /**
     * Sets the default text color. Note that the color set by {@link FormattedLine} may override this,
     * and potentially override subsequent lines, so either only use this color or override every line with
     * a specific color.
     */
    public void setTextColor(Color newColor) {
        this.textColor = newColor;
    }

    public void setBackgroundColor(Color newColor) {
        this.backgroundColor = newColor;
    }

    public void setBorderColor(Color newColor) {
        this.borderColor = newColor;
    }

    public Rectangle size(Graphics g, int maxWidth) {
        int trueWidth = maxWidth - 2 * padding;
        int foundWidth = 0;
        int height = 0;
        List<FormattedLine> newLines = new ArrayList<>();
        for (FormattedLine formattedLine : Arrays.stream(lines).collect(new SoftLineBreakRemover())) {
            FontMetrics metrics = formattedLine.getMetrics(g);
            String line = formattedLine.line();
            int start = 0;
            for (int last = 1; last < line.length(); last++) {
                if (metrics.stringWidth(line.substring(start, last)) > trueWidth) {
                    last -= 1;
                    newLines.add(new FormattedLine(line.substring(start, last), formattedLine.formatting(), false));
                    start = last;
                    foundWidth = Math.max(foundWidth, metrics.stringWidth(newLines.getLast().line()));
                    height += metrics.getHeight();
                }
            }
            newLines.add(new FormattedLine(line.substring(start), formattedLine.formatting(), true));
            foundWidth = Math.max(foundWidth, metrics.stringWidth(newLines.getLast().line()));
            height += metrics.getHeight();
        }
        lines = newLines.toArray(FormattedLine[]::new);

        bounds = new Rectangle(0, 0, foundWidth + 2 * padding, height + 2 * padding);
        return bounds;
    }

    public Rectangle size(Graphics g) {
        int height = 0;
        int maxWidth = 0;
        for (FormattedLine line : lines) {
            FontMetrics metrics = line.getMetrics(g);
            height += metrics.getHeight();
            maxWidth = Math.max(maxWidth, metrics.stringWidth(line.line()));
        }

        // no lines: 0 height
        bounds = new Rectangle(0, 0, maxWidth + 2 * padding, height + 2 * padding);
        return bounds;
    }

    public void drawBackground(Graphics g, int startX, int startY) {
        if (bounds == null) size(g);
        g.setColor(backgroundColor);
        g.fillRoundRect(startX, startY, bounds.width, bounds.height, padding, padding);
    }

    public void drawBorder(Graphics g, int startX, int startY) {
        if (bounds == null) size(g);
        g.setColor(borderColor);
        g.drawRoundRect(startX, startY, bounds.width, bounds.height, padding, padding);
    }

    public void draw(Graphics g, int startX, int startY, int maxWidth, int maxHeight) {
        if (bounds == null) size(g, maxWidth);
        draw(g, startX, startY, maxHeight);
    }
    public void draw(Graphics g, int startX, int startY, int maxHeight) {
        if (bounds == null) size(g);
        g.setColor(textColor);
        int curHeight = startY + padding;
        for (FormattedLine line : lines) {
            FontMetrics metrics;
            line.applyFormatting(g);
            metrics = g.getFontMetrics();
            if (center) {
                int lineWidth = metrics.stringWidth(line.line());
                int lineX = startX + (bounds.width - lineWidth) / 2;
                g.drawString(line.line(), lineX, curHeight + metrics.getAscent());
            } else {
                g.drawString(line.line(), startX + padding, curHeight + metrics.getAscent());
            }
            curHeight += metrics.getHeight();
            if (curHeight >= maxHeight) {
                break;
            }
        }
    }

    public String getText() {
        return Arrays.stream(lines).map(FormattedLine::line).collect(Collectors.joining("\n"));
    }

    public void updateText(String text) {
        lines = text.lines().map(FormattedLine::new).toArray(FormattedLine[]::new);
        bounds = null;
    }

    private FormattedLine[] addExtraLineBreaks(Stream<FormattedLine> inputs) {
        return inputs.flatMap(FormattedLine::breakOnNewline).toArray(FormattedLine[]::new);
    }
}
