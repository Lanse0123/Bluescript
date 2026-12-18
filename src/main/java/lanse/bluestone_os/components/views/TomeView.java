
package lanse.bluestone_os.components.views;

import lanse.bluestone_os.BluestoneOS;
import lanse.bluestone_os.DesktopPanel;
import lanse.bluestone_os.TomeStorage;
import lanse.bluestone_os.components.WindowComponent;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class TomeView extends AbstractView {

    private static final Color LEATHER = new Color(29, 45, 76);
    private static final Color LEATHER_LIGHT = new Color(43, 65, 112);
    private static final Color PAPER = new Color(177, 188, 232);
    private static final Color PAPER_DARK = new Color(145, 171, 211);
    private static final Color INK = new Color(35, 48, 65);
    private static final Color MUTED_INK = new Color(79, 105, 135);
    private static final Color THERES_SO_MANY_COLORS = new Color(85, 118, 190);

    private static final int OUTER_MARGIN = 12;
    private static final int PAGE_GAP = 8;
    private static final int PAGE_PADDING = 22;

    private int currentSpread = 0;
    private int activePage = 0;
    private int cursorPosition = 0;

    private int mouseX = -1;
    private int mouseY = -1;

    private int viewWidth;
    private int viewHeight;

    private static final long FLIP_DURATION_NANOS = 420_000_000L;

    private final Deque<Integer> flipQueue = new ArrayDeque<>();

    // 0 = idle, 1 = forward, -1 = backward
    //TODO - make enum
    private int animDirection = 0;
    private int animFlipCount = 1;

    private long animationStartNanos;

    private record VisualLine(String text, int start, int end) {}

    public static void openNewWindowFromBluestoneOS() {
        DesktopPanel parent = BluestoneOS.getDesktopPanel();
        WindowComponent window = new WindowComponent(parent.getWidth() / 2, parent.getHeight() / 2, 0, 0, "Tome", parent);
        BluestoneOS.getDesktopPanel().addComponent(window);
        window.setView(new TomeView(window));
    }

    public TomeView(WindowComponent window) {
        super(window);
        TomeStorage.makeSurePageCountIsSizeOf(2);
    }

    @Override
    public void draw(Graphics2D g2d, int x, int y, int width, int height) {
        viewWidth = width;
        viewHeight = height;

        Graphics2D g = (Graphics2D) g2d.create();

        try {
            g.translate(x, y);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int bookX = OUTER_MARGIN;
            int bookY = OUTER_MARGIN;
            int bookWidth = width - OUTER_MARGIN * 2;
            int bookHeight = height - OUTER_MARGIN * 2;

            if (bookWidth <= 0 || bookHeight <= 0) return;

            g.setColor(new Color(25, 17, 13, 100));
            g.fillRoundRect(bookX + 5, bookY + 6, bookWidth, bookHeight, 18, 18);

            g.setPaint(new GradientPaint(bookX, bookY, LEATHER_LIGHT, bookX + bookWidth, bookY + bookHeight, LEATHER));
            g.fillRoundRect(bookX, bookY, bookWidth, bookHeight, 18, 18);

            g.setColor(THERES_SO_MANY_COLORS);
            g.setStroke(new BasicStroke(1.5f));
            g.drawRoundRect(bookX + 6, bookY + 6, bookWidth - 12, bookHeight - 12, 12, 12);

            int pageWidth = (bookWidth - PAGE_GAP - 24) / 2;
            int pageHeight = bookHeight - 30;
            int pageY = bookY + 12;
            int leftPageX = bookX + 8;
            int rightPageX = leftPageX + pageWidth + PAGE_GAP + 8;

            g.setColor(new Color(30, 19, 13, 100));
            g.fillRoundRect(leftPageX + pageWidth - 2, pageY, PAGE_GAP + 8, pageHeight, 5, 5);

            updateFlipAnimation(System.nanoTime());
            drawPages(g, leftPageX, rightPageX, pageY, pageWidth, pageHeight);

            g.setColor(LEATHER);
            g.fillRect(leftPageX + pageWidth, pageY, PAGE_GAP + 8, pageHeight);

            g.setColor(THERES_SO_MANY_COLORS);
            g.drawLine(leftPageX + pageWidth + 3, pageY + 8, leftPageX + pageWidth + 3, pageY + pageHeight - 8);
            g.drawLine(leftPageX + pageWidth + PAGE_GAP + 5, pageY + 8, leftPageX + pageWidth + PAGE_GAP + 5, pageY + pageHeight - 8);

            drawNavigationButton(g, bookX + 16, bookY + bookHeight - 34, "‹", mouseX >= bookX + 16 && mouseX < bookX + 48 && mouseY >= bookY + bookHeight - 34 && mouseY < bookY + bookHeight - 8);
            drawNavigationButton(g, bookX + bookWidth - 48, bookY + bookHeight - 34, "›", mouseX >= bookX + bookWidth - 48 && mouseX < bookX + bookWidth - 16 && mouseY >= bookY + bookHeight - 34 && mouseY < bookY + bookHeight - 8);

        } finally {
            g.dispose();
        }
    }

    private void drawPages(Graphics2D g, int leftX, int rightX, int y, int pageWidth, int pageHeight) {
        if (animDirection == 0) {
            drawPage(g, currentSpread, leftX, y, pageWidth, pageHeight);
            drawPage(g, currentSpread + 1, rightX, y, pageWidth, pageHeight);
            return;
        }

        float progress = getFlipProgress();
        double angle = progress * Math.PI;
        float scale = (float) Math.abs(Math.cos(angle));
        int pagesFlipped = animFlipCount * 2;

        if (animDirection > 0) {
            drawPage(g, currentSpread + pagesFlipped, leftX, y, pageWidth, pageHeight);
            drawPage(g, currentSpread + pagesFlipped + 1, rightX, y, pageWidth, pageHeight);
            drawPage(g, currentSpread, leftX, y, pageWidth, pageHeight);

            boolean showingFront = progress < 0.5f;
            int pageIndex = showingFront ? currentSpread + 1 : currentSpread + pagesFlipped;

            int pageX = showingFront ? rightX : rightX - pageWidth;
            int hingeX = rightX;

            drawTurningPage(g, pageIndex, pageX, hingeX, y, pageWidth, pageHeight, scale);
            drawPageStackEdges(g, rightX, y, pageWidth, pageHeight, animFlipCount, true);

            int edgeX = showingFront ? hingeX + Math.round(pageWidth * scale) : hingeX - Math.round(pageWidth * scale);

            drawPageEdgeShadow(g, edgeX, y, pageHeight, scale);

        } else {
            drawPage(g, currentSpread - pagesFlipped, leftX, y, pageWidth, pageHeight);
            drawPage(g, currentSpread - pagesFlipped + 1, rightX, y, pageWidth, pageHeight);
            drawPage(g, currentSpread + 1, rightX, y, pageWidth, pageHeight);

            boolean showingFront = progress < 0.5f;
            int pageIndex = showingFront ? currentSpread : currentSpread - pagesFlipped + 1;

            int pageX = showingFront ? leftX : leftX + pageWidth;
            int hingeX = leftX + pageWidth;

            drawTurningPage(g, pageIndex, pageX, hingeX, y, pageWidth, pageHeight, scale);
            drawPageStackEdges(g, leftX, y, pageWidth, pageHeight, animFlipCount, false);

            int edgeX = showingFront ? hingeX - Math.round(pageWidth * scale) : hingeX + Math.round(pageWidth * scale);

            drawPageEdgeShadow(g, edgeX, y, pageHeight, scale);
        }
    }

    private void drawTurningPage(Graphics2D g, int pageIndex, int pageX, int hingeX, int y, int width, int height, float scale) {
        if (scale < 0.01f) return;

        Graphics2D pageGraphics = (Graphics2D) g.create();

        try {
            pageGraphics.translate(hingeX, 0);
            pageGraphics.scale(scale, 1);
            pageGraphics.translate(-hingeX, 0);

            drawPage(pageGraphics, pageIndex, pageX, y, width, height);
        } finally {
            pageGraphics.dispose();
        }
    }

    private void drawPageEdgeShadow(Graphics2D g, int edgeX, int y, int height, float scale) {
        int alpha = (int) (100 * scale);

        g.setColor(new Color(20, 15, 10, alpha));
        g.setStroke(new BasicStroke(3f));
        g.drawLine(edgeX, y + 4, edgeX, y + height - 4);

        g.setColor(new Color(255, 255, 255, (int) (35 * scale)));
        g.setStroke(new BasicStroke(1f));
        g.drawLine(edgeX - 1, y + 5, edgeX - 1, y + height - 5);
    }

    private void drawPageStackEdges(Graphics2D g, int x, int y, int width, int height, int count, boolean forward) {
        int visibleEdges = Math.min(count, 12);

        g.setStroke(new BasicStroke(1f));

        for (int i = 0; i < visibleEdges; i++) {
            int offset = i * 2;

            g.setColor(new Color(105, 126, 166, 100));
            int edgeX = forward ? x + width - 3 - offset : x + 3 + offset;
            g.drawLine(edgeX, y + 5, edgeX, y + height - 5);
        }
    }

    private float getFlipProgress() {
        long elapsed = System.nanoTime() - animationStartNanos;
        return Math.min(1f, (float) elapsed / FLIP_DURATION_NANOS);
    }

    private void updateFlipAnimation(long now) {
        if (animDirection != 0) {
            long elapsed = now - animationStartNanos;

            if (elapsed >= FLIP_DURATION_NANOS) {
                currentSpread += animDirection * animFlipCount * 2;

                activePage = animDirection > 0 ? currentSpread : currentSpread + 1;
                cursorPosition = TomeStorage.getPage(activePage).length();

                animDirection = 0;
                animFlipCount = 1;
            }
        }

        if (animDirection == 0 && !flipQueue.isEmpty()) {
            animDirection = flipQueue.removeFirst();
            animFlipCount = 1;
            animationStartNanos = now;
        }
    }

    private void drawPage(Graphics2D g, int pageIndex, int x, int y, int width, int height) {
        String contents = TomeStorage.getPage(pageIndex);
        boolean active = activePage == pageIndex;

        g.setColor(new Color(25, 18, 12, 70));
        g.fillRoundRect(x + 2, y + 3, width, height, 4, 4);

        g.setPaint(new GradientPaint(x, y, PAPER, x + width, y + height, PAPER_DARK));
        g.fillRoundRect(x, y, width, height, 4, 4);

        g.setColor(new Color(78, 102, 155, 130));
        g.drawRoundRect(x, y, width, height, 4, 4);

        g.setColor(new Color(91, 116, 171, 100));
        g.drawRect(x + 9, y + 9, width - 18, height - 18);

        //TODO - it would be cool if I could change the page name to be something instead of only just THE TOME
        g.setColor(MUTED_INK);
        g.setFont(new Font(Font.SERIF, Font.ITALIC, 12));
        g.drawString("The Tome", x + PAGE_PADDING, y + 27);

        g.setColor(new Color(91, 119, 171, 120));
        g.drawLine(x + PAGE_PADDING, y + 36, x + width - PAGE_PADDING, y + 36);

        Font font = new Font(Font.SERIF, Font.PLAIN, 14);
        g.setFont(font);
        g.setColor(INK);

        FontMetrics fm = g.getFontMetrics();
        int textX = x + PAGE_PADDING;
        int textY = y + 58;
        int textWidth = width - PAGE_PADDING * 2;
        int lineHeight = 19;
        int maxLines = Math.max(0, (height - 105) / lineHeight);

        List<VisualLine> lines = wrapText(contents, fm, textWidth);

        Shape oldClip = g.getClip();
        g.clipRect(textX, textY - fm.getAscent(), textWidth, maxLines * lineHeight + fm.getHeight());

        for (int i = 0; i < Math.min(lines.size(), maxLines); i++) {
            VisualLine line = lines.get(i);
            int lineY = textY + i * lineHeight;

            g.drawString(line.text(), textX, lineY);

            if (active && cursorPosition >= line.start() && cursorPosition <= line.end()) {
                String beforeCursor = contents.substring(line.start(), cursorPosition);
                int caretX = textX + fm.stringWidth(beforeCursor);
                g.setColor(INK);
                g.setStroke(new BasicStroke(1.2f));
                g.drawLine(caretX, lineY - fm.getAscent(), caretX, lineY + 3);
                g.setColor(INK);
            }
        }

        g.setClip(oldClip);

        g.setColor(MUTED_INK);
        g.setFont(new Font(Font.SERIF, Font.ITALIC, 11));
        String pageNumber = String.valueOf(pageIndex + 1);
        g.drawString(pageNumber, x + (width - fm.stringWidth(pageNumber)) / 2, y + height - 16);

        if (active) {
            g.setColor(new Color(45, 78, 140, 120));
            g.setStroke(new BasicStroke(1.5f));
            g.drawRoundRect(x + 2, y + 2, width - 4, height - 4, 4, 4);
        }
    }

    private List<VisualLine> wrapText(String text, FontMetrics fm, int maxWidth) {
        List<VisualLine> lines = new ArrayList<>();

        int lineStart = 0;

        while (lineStart <= text.length()) {
            int newline = text.indexOf('\n', lineStart);
            int logicalEnd = newline == -1 ? text.length() : newline;

            if (lineStart == logicalEnd) {
                lines.add(new VisualLine("", lineStart, lineStart));
            } else {
                int start = lineStart;

                while (start < logicalEnd) {
                    int end = start;

                    while (end < logicalEnd &&
                            fm.stringWidth(text.substring(start, end + 1)) <= maxWidth) {
                        end++;
                    }

                    if (end == start) end++;

                    lines.add(new VisualLine(text.substring(start, end), start, end));
                    start = end;
                }
            }

            if (newline == -1) break;
            lineStart = newline + 1;
        }

        return lines;
    }

    private void drawNavigationButton(Graphics2D g, int x, int y, String symbol, boolean hovered) {
        g.setColor(hovered ? new Color(85, 134, 190) : LEATHER_LIGHT);
        g.fillRoundRect(x, y, 32, 26, 7, 7);

        g.setColor(THERES_SO_MANY_COLORS);
        g.drawRoundRect(x, y, 32, 26, 7, 7);

        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SERIF, Font.BOLD, 21));

        FontMetrics fm = g.getFontMetrics();
        g.drawString(symbol, x + (32 - fm.stringWidth(symbol)) / 2, y + 20);
    }

    private void flipForward() {
        requestFlip(1);
    }

    private void flipBackward() {
        requestFlip(-1);
    }

    private void requestFlip(int direction) {
        int projectedSpread = currentSpread;

        if (animDirection != 0) {
            projectedSpread += animDirection * animFlipCount * 2;
        }

        for (int queuedDirection : flipQueue) {
            projectedSpread += queuedDirection * 2;
        }

        if (direction < 0 && projectedSpread < 2) {
            return;
        }

        if (direction > 0) {
            TomeStorage.makeSurePageCountIsSizeOf(projectedSpread + 4);
        }

        if (animDirection == direction && flipQueue.isEmpty()) {
            animFlipCount++;
            return;
        }

        flipQueue.addLast(direction);

        if (animDirection == 0) {
            updateFlipAnimation(System.nanoTime());
        }
    }

    private void insertText(String text) {
        String contents = TomeStorage.getPage(activePage);
        contents = contents.substring(0, cursorPosition) + text + contents.substring(cursorPosition);

        cursorPosition += text.length();
        TomeStorage.setPage(activePage, contents);
    }

    private void backspace() {
        if (cursorPosition <= 0) return;

        String contents = TomeStorage.getPage(activePage);
        contents = contents.substring(0, cursorPosition - 1) + contents.substring(cursorPosition);

        cursorPosition--;
        TomeStorage.setPage(activePage, contents);
    }

    private void delete() {
        String contents = TomeStorage.getPage(activePage);
        if (cursorPosition >= contents.length()) return;

        contents = contents.substring(0, cursorPosition) + contents.substring(cursorPosition + 1);

        TomeStorage.setPage(activePage, contents);
    }

    @Override
    public void onClick(boolean leftOrRightClick, int count, int x, int y) {
        if (!leftOrRightClick) return;

        int bookX = OUTER_MARGIN;
        int bookWidth = viewWidth - OUTER_MARGIN * 2;
        int bookY = OUTER_MARGIN;
        int bookHeight = viewHeight - OUTER_MARGIN * 2;

        if (y >= bookY + bookHeight - 34 && y < bookY + bookHeight - 8) {
            if (x >= bookX + 16 && x < bookX + 48) {
                flipBackward();
                return;
            }

            if (x >= bookX + bookWidth - 48 && x < bookX + bookWidth - 16) {
                flipForward();
                return;
            }
        }

        int pageWidth = (bookWidth - PAGE_GAP - 24) / 2;
        int pageY = bookY + 12;
        int pageHeight = bookHeight - 30;

        if (y < pageY || y >= pageY + pageHeight) return;

        int leftPageX = bookX + 8;
        int rightPageX = leftPageX + pageWidth + PAGE_GAP + 8;

        if (x >= leftPageX && x < leftPageX + pageWidth) {
            activePage = currentSpread;
        } else if (x >= rightPageX && x < rightPageX + pageWidth) {
            activePage = currentSpread + 1;
        } else {
            return;
        }

        cursorPosition = TomeStorage.getPage(activePage).length();
    }

    @Override
    public void onKeyTyped(KeyEvent e) {
        if (e.isControlDown() || e.isAltDown() || e.isMetaDown()) return;

        char c = e.getKeyChar();

        if (c >= 32 || c == '\t') {
            insertText(String.valueOf(c));
        }
    }

    @Override
    public void onKeyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_BACK_SPACE -> backspace();
            case KeyEvent.VK_DELETE -> delete();
            case KeyEvent.VK_ENTER -> insertText("\n");

            case KeyEvent.VK_LEFT -> cursorPosition = Math.max(0, cursorPosition - 1);

            case KeyEvent.VK_RIGHT -> cursorPosition = Math.min(TomeStorage.getPage(activePage).length(), cursorPosition + 1);

            case KeyEvent.VK_HOME -> {
                String contents = TomeStorage.getPage(activePage);
                int previousNewline = contents.lastIndexOf('\n', Math.max(0, cursorPosition - 1));
                cursorPosition = previousNewline + 1;
            }

            case KeyEvent.VK_END -> {
                String contents = TomeStorage.getPage(activePage);
                int nextNewline = contents.indexOf('\n', cursorPosition);
                cursorPosition = nextNewline == -1 ? contents.length() : nextNewline;
            }

            case KeyEvent.VK_PAGE_DOWN -> flipForward();
            case KeyEvent.VK_PAGE_UP -> flipBackward();

            case KeyEvent.VK_S -> {
                if (e.isControlDown()) TomeStorage.save();
            }
        }
    }

    @Override
    public void onKeyReleased(KeyEvent e) {}

    @Override
    public void onMousePressed(boolean leftOrRightClick, int x, int y) {}

    @Override
    public void onMouseReleased(boolean leftOrRightClick, int x, int y) {}

    @Override
    public void onMouseMoved(int x, int y) {
        mouseX = x;
        mouseY = y;
    }

    @Override
    public void onMouseDragged(int x, int y) {
        mouseX = x;
        mouseY = y;
    }

    @Override
    public void onMouseWheel(int rotation, int x, int y) {
        if (rotation > 0) {
            flipForward();
        } else if (rotation < 0) {
            flipBackward();
        }
    }
}