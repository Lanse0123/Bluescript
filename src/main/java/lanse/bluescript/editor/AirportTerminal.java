package lanse.bluescript.editor;

import lanse.bluestone_os.BluestoneOS;
import lanse.bluestone_os.components.WindowComponent;
import lanse.bluestone_os.components.views.AirportTerminalView;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.*;
import java.nio.charset.StandardCharsets;

import static lanse.bluescript.editor.EditorUtils.*;

public class AirportTerminal {

    //TODO - it isnt perfect, if you enter extra stuff into the terminal, it will use that in future runs. This can be fixed...

    //TODO - this should be capable of being a popup from BluestoneOS.

    public static boolean shouldReplaceTerminalOrUseJavaTerminal = true;

    protected JTextArea terminalOutput;
    protected JPanel terminalPanel;
    protected JSplitPane editorTerminalSplit;

    protected PrintStream originalOut;
    protected PrintStream originalErr;
    protected InputStream originalIn;

    protected boolean terminalVisible;
    protected boolean programRunning;

    protected final PipedInputStream inputStream;
    private final PipedOutputStream inputWriter;

    public static void openNewAirportTerminalFromBluestoneOS(){
        WindowComponent window = new WindowComponent(300, 300, 300, 300, "Airport Terminal", BluestoneOS.getDesktopPanel());
        BluestoneOS.getDesktopPanel().addComponent(window);
        window.setView(new AirportTerminalView(window));
    }

    public AirportTerminal() {
        terminalOutput = new JTextArea();
        terminalOutput.setEditable(true);
        terminalOutput.setBackground(new Color(30, 30, 30));
        terminalOutput.setForeground(new Color(210, 210, 210));
        terminalOutput.setCaretColor(Color.WHITE);
        terminalOutput.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        terminalOutput.setBorder(new EmptyBorder(8, 10, 8, 10));

        terminalOutput.setDocument(new TerminalDocument());
        terminalOutput.setCaretPosition(0);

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

        try {
            inputStream = new PipedInputStream(65536);
            inputWriter = new PipedOutputStream(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize terminal input.", e);
        }

        terminalOutput.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "submit");
        terminalOutput.getActionMap().put("submit", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    ((TerminalDocument) terminalOutput.getDocument()).commitInput();
                } catch (BadLocationException ex) {
                    ex.printStackTrace();
                }
            }
        });
    }

    protected void printToTerminal(String text) {
        SwingUtilities.invokeLater(() -> {
            try {
                ((TerminalDocument) terminalOutput.getDocument()).appendOutput(text);
                terminalOutput.setCaretPosition(terminalOutput.getDocument().getLength());
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }

    protected void toggleTerminal() {
        terminalVisible = !terminalVisible;

        if (terminalVisible) {
            if (terminalPanel == null) {
                new AirportTerminal();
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

    public JPanel getTerminalPanel() {
        return terminalPanel;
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

    private class TerminalDocument extends PlainDocument {
        private int inputStart;

        @Override
        public void insertString(int offset, String text, AttributeSet attrs) throws BadLocationException {
            if (offset < inputStart) {
                offset = getLength();
            }

            super.insertString(offset, text, attrs);
        }

        @Override
        public void remove(int offset, int length) throws BadLocationException {
            if (offset < inputStart) {
                return;
            }

            if (offset + length > getLength()) {
                length = getLength() - offset;
            }

            super.remove(offset, length);
        }

        public void commitInput() throws BadLocationException {
            String input = getText(inputStart, getLength() - inputStart);

            super.insertString(getLength(), "\n", null);

            inputStart = getLength();

            try {
                byte[] bytes = (input + "\n").getBytes(StandardCharsets.UTF_8);
                inputWriter.write(bytes);
                inputWriter.flush();
            } catch (IOException e) {
                printToTerminal("Could not send input: " + e.getMessage() + "\n");
            }
        }

        public void appendOutput(String text) throws BadLocationException {
            super.insertString(getLength(), text, null);
            inputStart = getLength();
        }
    }
}
