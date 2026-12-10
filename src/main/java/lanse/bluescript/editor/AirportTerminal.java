package lanse.bluescript.editor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static lanse.bluescript.editor.EditorUtils.*;

public class AirportTerminal {

    protected JTextArea terminalOutput;
    protected JPanel terminalPanel;
    protected JSplitPane editorTerminalSplit;

    protected PrintStream originalOut;
    protected PrintStream originalErr;

    protected boolean terminalVisible;
    protected boolean programRunning;

    public AirportTerminal() {
        createTerminalPanel();
    }

    private JPanel createTerminalPanel() {
        terminalOutput = new JTextArea();
        terminalOutput.setEditable(false);
        terminalOutput.setBackground(new Color(30, 30, 30));
        terminalOutput.setForeground(new Color(210, 210, 210));
        terminalOutput.setCaretColor(Color.WHITE);
        terminalOutput.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        terminalOutput.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane scroll = new JScrollPane(terminalOutput);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(terminalOutput.getBackground());

        terminalPanel = new JPanel(new BorderLayout());
        terminalPanel.setBackground(PANEL);
        terminalPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));

        JLabel title = new JLabel("  RUN");
        title.setForeground(MUTED);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        title.setBorder(new EmptyBorder(7, 0, 7, 0));

        JButton clear = EditorUtils.createButton("Clear");
        clear.addActionListener(_ -> terminalOutput.setText(""));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PANEL);
        header.add(title, BorderLayout.WEST);
        header.add(clear, BorderLayout.EAST);

        terminalPanel.add(header, BorderLayout.NORTH);
        terminalPanel.add(scroll, BorderLayout.CENTER);

        return terminalPanel;
    }

    protected void printToTerminal(String text) {
        SwingUtilities.invokeLater(() -> {
            terminalOutput.append(text);
            terminalOutput.setCaretPosition(terminalOutput.getDocument().getLength());
        });
    }

    protected void toggleTerminal() {
        terminalVisible = !terminalVisible;

        if (terminalVisible) {
            if (terminalPanel == null) {
                createTerminalPanel();
            }

            editorTerminalSplit.setBottomComponent(terminalPanel);

            SwingUtilities.invokeLater(() -> {
                int height = editorTerminalSplit.getHeight();
                editorTerminalSplit.setDividerLocation(height - 200);
            });

        } else {
            editorTerminalSplit.setBottomComponent(null);
        }

        editorTerminalSplit.revalidate();
        editorTerminalSplit.repaint();
    }

    // Protected class = upper class
    protected static class TerminalOutputStream extends OutputStream {

        private final AirportTerminal terminal;

        public TerminalOutputStream(AirportTerminal terminal){
            this.terminal = terminal;
        }

        private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        @Override
        public synchronized void write(int b) {
            if (b == '\n') {
                flushBuffer();
            } else {
                buffer.write(b);
            }
        }

        @Override
        public synchronized void write(byte[] bytes, int offset, int length) {
            for (int i = offset; i < offset + length; i++) {
                write(bytes[i]);
            }
        }

        @Override
        public synchronized void flush() {
            flushBuffer();
        }

        private void flushBuffer() {
            if (buffer.size() == 0) {
                return;
            }

            String text = buffer.toString(StandardCharsets.UTF_8);
            buffer.reset();

            terminal.printToTerminal(text + (text.endsWith("\n") ? "" : "\n"));
        }
    }
}
