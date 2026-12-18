package lanse.bluestone_os.components.views;

import lanse.bluescript.BlueProgramInterpreter;
import lanse.bluescript.Main;
import lanse.bluestone_os.BluestoneOS;
import lanse.bluestone_os.DesktopPanel;
import lanse.bluestone_os.components.WindowComponent;
import lanse.bluestone_os.utils.ObjectSize;
import lanse.bluestone_os.utils.TextureKey;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class TaskOverseerView extends AbstractView {

    private static final int ICON_SIZE = 34;
    private static final BufferedImage BLUESCRIPT_ICON = TextureKey.getTexture("Bluescript Icon 3.png");

    private record TaskEntry(BlueProgramInterpreter interpreter, String name, String size) {}

    private static final int HEADER_HEIGHT = 42;
    private static final int ROW_HEIGHT = 58;
    private static final int PADDING = 12;

    private static final Color BACKGROUND = new Color(30, 32, 36);
    private static final Color HEADER = new Color(43, 46, 52);
    private static final Color ROW = new Color(38, 41, 46);
    private static final Color ROW_HOVER = new Color(55, 60, 68);
    private static final Color TEXT = new Color(225, 225, 225);
    private static final Color MUTED = new Color(145, 150, 160);
    private static final Color DEATH = new Color(55, 93, 190);
    private static final Color DEATH_HOVER = new Color(65, 73, 225);

    private int mouseX = -1;
    private int mouseY = -1;

    private final List<TaskEntry> displayedTasks = new ArrayList<>();

    public TaskOverseerView(WindowComponent window) {
        super(window);
    }

    public static void openNewWindowFromBluestoneOS() {
        DesktopPanel parent = BluestoneOS.getDesktopPanel();
        WindowComponent window = new WindowComponent(parent.getWidth() / 2, parent.getHeight() / 2, 0, 0, "Task Overseer", parent);
        BluestoneOS.getDesktopPanel().addComponent(window);
        window.setView(new TaskOverseerView(window));
    }

    @Override
    public void draw(Graphics2D g2d, int x, int y, int width, int height) {
        Graphics2D g = (Graphics2D) g2d.create();

        try {
            g.translate(x, y);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g.setColor(BACKGROUND);
            g.fillRect(0, 0, width, height);

            g.setColor(HEADER);
            g.fillRect(0, 0, width, HEADER_HEIGHT);

            g.setColor(TEXT);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
            g.drawString("Task Overseer", PADDING, 27);

            List<BlueProgramInterpreter> interpreters = Main.bexInterpreters;

            // Snapshot the currently running interpreters to avoid annoying CONCURRENTMODIFICATIONEXCEPTION
            List<TaskEntry> tasks = new ArrayList<>();
            synchronized (interpreters) {
                for (BlueProgramInterpreter interpreter : interpreters) {
                    tasks.add(new TaskEntry(interpreter, interpreter.programName, ObjectSize.of(interpreter)));
                }
            }

            displayedTasks.clear();
            displayedTasks.addAll(tasks);

            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            g.setColor(MUTED);
            g.drawString(tasks.size() + " running task(s)", width - 120, 26);

            // Task list
            int availableHeight = height - HEADER_HEIGHT;
            int maxVisible = Math.max(0, availableHeight / ROW_HEIGHT);

            for (int i = 0; i < Math.min(tasks.size(), maxVisible); i++) {
                TaskEntry task = tasks.get(i);

                int rowY = HEADER_HEIGHT + i * ROW_HEIGHT;

                boolean hovered = mouseY >= rowY && mouseY < rowY + ROW_HEIGHT && mouseX >= 0 && mouseX < width;

                g.setColor(hovered ? ROW_HOVER : ROW);
                g.fillRect(0, rowY, width, ROW_HEIGHT - 2);

                g.drawImage(BLUESCRIPT_ICON, PADDING, rowY + (ROW_HEIGHT - ICON_SIZE) / 2, ICON_SIZE, ICON_SIZE, null);

                g.setColor(TEXT);
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
                g.drawString(task.name(), PADDING + 42, rowY + 25);

                g.setColor(MUTED);
                g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
                g.drawString("BlueScript Interpreter - " + task.size(), PADDING + 42, rowY + 41);

                int buttonWidth = 85;
                int buttonHeight = 28;
                int buttonX = width - buttonWidth - PADDING;
                int buttonY = rowY + 14;

                boolean buttonHovered = hovered && mouseX >= buttonX && mouseX < buttonX + buttonWidth && mouseY >= buttonY && mouseY < buttonY + buttonHeight;

                g.setColor(buttonHovered ? DEATH_HOVER : DEATH);

                g.fillRoundRect(buttonX, buttonY, buttonWidth, buttonHeight, 6, 6);

                g.setColor(Color.WHITE);
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));

                FontMetrics fm = g.getFontMetrics();

                g.drawString("Kill Task", buttonX + (buttonWidth - fm.stringWidth("Kill Task")) / 2, buttonY + 18);
            }

            if (tasks.isEmpty()) {
                g.setColor(MUTED);
                g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));

                String message = "No running tasks.";

                g.drawString(message, (width - g.getFontMetrics().stringWidth(message)) / 2, HEADER_HEIGHT + 40);
            }

        } finally {
            g.dispose();
        }
    }

    @Override
    public void onClick(boolean leftOrRightClick, int count, int x, int y) {

        if (!leftOrRightClick) {
            return;
        }

        if (y < HEADER_HEIGHT) {
            return;
        }

        int index = (y - HEADER_HEIGHT) / ROW_HEIGHT;

        if (index >= displayedTasks.size()) {
            return;
        }

        TaskEntry task = displayedTasks.get(index);

        int buttonWidth = 85;
        int buttonX = parent.width - buttonWidth - PADDING;

        if (x >= buttonX && x < buttonX + buttonWidth) {
            killTask(task.interpreter());
        }
    }

    @Override
    public void onKeyTyped(KeyEvent e) {

    }

    @Override
    public void onKeyPressed(KeyEvent e) {

    }

    @Override
    public void onKeyReleased(KeyEvent e) {

    }

    @Override
    public void onMousePressed(boolean leftOrRightClick, int x, int y) {

    }

    @Override
    public void onMouseReleased(boolean leftOrRightClick, int x, int y) {

    }

    private void killTask(BlueProgramInterpreter interpreter) {
        // TODO: Connect this to your interpreter's termination mechanism.
    }

    @Override
    public void onMouseMoved(int x, int y) {
        mouseX = x;
        mouseY = y;
    }

    @Override
    public void onMouseDragged(int x, int y) {

    }

    @Override
    public void onMouseWheel(int rotation, int x, int y) {

    }
}
