package lanse.bluescript.editor;

import lanse.Settings;
import lanse.bex.BexTheBuilder;
import lanse.bex.BexTheRunner;
import lanse.bluescript.BlueProgramInterpreter;
import lanse.bluescript.Main;
import lanse.bluestone_os.BluestoneOS;
import lanse.bluestone_os.DesktopPanel;
import lanse.bluestone_os.components.WindowComponent;
import lanse.bluestone_os.components.views.EditorView;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.Highlighter;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.TreePath;
import javax.swing.undo.UndoManager;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static lanse.bluescript.editor.EditorUtils.*;

public class BlueScriptEditor {

    private JPanel editorPanel;
    private boolean embedded;

    private JFrame frame;
    private JFrame parent;

    private AirportTerminal terminal;

    private Container previousContent;
    private String previousTitle;

    private Path projectPath;
    private Path currentFile;

    private JTree projectTree;
    private JTextPane editor;

    private JLabel fileLabel;
    private JLabel statusLabel;

    private boolean fileHasUnsavedChanges;
    private boolean loadingFile;

    public record FileNode(Path path) {}


    public static void openNewEditorFromBluestoneOS() {
//        DesktopPanel parent = BluestoneOS.getDesktopPanel();
//        WindowComponent window = new WindowComponent(parent.getWidth(), parent.getHeight(), 0, 0, "BlueScript IDE", parent);
//        BluestoneOS.getDesktopPanel().addComponent(window);
//        window.setView(new EditorView());

        Main.blueScriptEditor.openEditor(BluestoneOS.getFrame(), Optional.of(Main.interpreter.getProgramPath(Main.scriptID)), false);
    }

    public void openEditor(Object parent, Optional<Path> scriptPath, boolean shouldCreateNewForBonk) {
        Settings.loadSettings();

        SwingUtilities.invokeLater(() -> {
            switch (parent) {
                case null -> {
                    this.parent = null;
                    this.embedded = false;
                }
                case JFrame jframe -> {
                    this.parent = jframe;
                    this.embedded = false;
                }
                case DesktopPanel _ -> {
                    this.parent = null;
                    this.embedded = true;
                }
                default -> throw new RuntimeException("Parent must be a JFrame or DesktopPanel.");
            }

            Path selectedPath;

            if (scriptPath.isPresent()) {
                selectedPath = scriptPath.get().toAbsolutePath().normalize();

                if (!Files.exists(selectedPath)) {
                    JOptionPane.showMessageDialog(this.parent, "The specified path does not exist:\n" + selectedPath, "Project Not Found", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle("Open BlueScript Project");
                chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

                if (chooser.showOpenDialog(this.parent) != JFileChooser.APPROVE_OPTION) {
                    return;
                }

                selectedPath = chooser.getSelectedFile().toPath();
            }

            if (Files.isDirectory(selectedPath)) {
                this.projectPath = selectedPath;
            } else {
                this.projectPath = selectedPath.getParent();
                this.currentFile = selectedPath;
            }

            if (this.projectPath == null || !Files.isDirectory(this.projectPath)) {
                JOptionPane.showMessageDialog(this.parent, "Could not determine the project directory.", "Invalid Project", JOptionPane.ERROR_MESSAGE);
                return;
            }

            this.createWindow();

            if (this.currentFile != null) {
                this.selectFile(this.currentFile);
            }

            if (shouldCreateNewForBonk) {
                //TODO - add "activator signal onPowered(signal input){}" and maybe other useful activator functions
                // (DO THIS LAST / LATER ONCE PROJECT STRUCTURE IS DEFINED)
            }
        });
    }

    private void createWindow() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        root.add(createTopBar(), BorderLayout.NORTH);
        root.add(createMainPanel(), BorderLayout.CENTER);
        root.add(createStatusBar(), BorderLayout.SOUTH);

        editorPanel = root;

        EditorUtils.refreshProjectTree(projectTree, projectPath);

        if (embedded) {
            // BluestoneOS will handle displaying this panel.
            return;
        }

        if (parent != null) {
            previousContent = parent.getContentPane();
            previousTitle = parent.getTitle();

            parent.setContentPane(root);
            parent.setTitle("BlueScript - " + projectPath.getFileName());
            parent.revalidate();
            parent.repaint();

        } else {
            frame = new JFrame("BlueScript - " + projectPath.getFileName());
            frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            frame.setContentPane(root);
            frame.setSize(1200, 800);
            frame.setMinimumSize(new Dimension(800, 500));
            frame.setLocationRelativeTo(null);

            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    if (confirmSaveChanges()) {
                        frame.dispose();
                        //TODO - it shouldn't do System.exit if it's parent is a DesktopPanel
                        System.exit(0);
                    }
                }
            });

            frame.setVisible(true);
        }
    }

    private JPanel createTopBar() {
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(TOOLBAR);
        toolbar.setBorder(new EmptyBorder(6, 8, 6, 8));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        left.setOpaque(false);

        if (parent != null) {
            JButton back = createButton("< Back");
            back.addActionListener(_ -> returnToParent());
            left.add(back);
        }

        JButton open = createButton("Open");
        open.addActionListener(_ -> chooseProject());
        left.add(open);

        JButton recent = createButton("Recent");
        recent.addActionListener(_ -> openRecentProject(frame));
        left.add(recent);

        JButton save = createButton("Save");
        save.addActionListener(_ -> saveFile());
        left.add(save);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        center.setOpaque(false);

        JButton run = createButton("▶Run");
        JButton debug = createButton("🦋Debug");
        JButton build = createButton("🔨Build");
        JButton stop = createButton("■Stop");

        run.setBackground(new Color(45, 125, 65));
        debug.setBackground(new Color(93, 125, 45));
        build.setBackground(new Color(189, 169, 42));
        stop.setBackground(new Color(189, 42, 42));

        run.setForeground(Color.WHITE);
        debug.setForeground(Color.WHITE);
        build.setForeground(Color.WHITE);
        stop.setForeground(Color.WHITE);

        run.setFont(run.getFont().deriveFont(Font.BOLD));
        debug.setFont(debug.getFont().deriveFont(Font.BOLD));
        build.setFont(build.getFont().deriveFont(Font.BOLD));
        stop.setFont(stop.getFont().deriveFont(Font.BOLD));

        run.addActionListener(_ -> runCurrentFile(false));
        debug.addActionListener(_ -> runCurrentFile(true));
        build.addActionListener(_ -> buildProject());
        stop.addActionListener(_ -> stopCurrentFile());

        center.add(run);
        center.add(debug);
        center.add(build);
        center.add(stop);

        fileLabel = new JLabel("No file open");
        fileLabel.setForeground(TEXT);

        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(center, BorderLayout.CENTER);
        toolbar.add(fileLabel, BorderLayout.EAST);

        return toolbar;
    }

    private JPanel createMainPanel() {
        terminal = new AirportTerminal();

        editor = new JTextPane();
        editor.setBackground(BACKGROUND);
        editor.setForeground(TEXT);
        editor.setCaretColor(Color.WHITE);
        editor.setSelectionColor(new Color(65, 90, 120));
        editor.setSelectedTextColor(Color.WHITE);
        editor.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        editor.setBorder(new EmptyBorder(10, 10, 10, 10));

        SyntaxHighlightedDocument document = new SyntaxHighlightedDocument();
        editor.setDocument(document);

        UndoManager undoManager = new UndoManager();
        new BlueScriptEditorActions(editor, document);
        editor.getDocument().addUndoableEditListener(undoManager);

        editor.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "save");
        editor.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "undo");
        editor.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK), "redo");

        editor.getActionMap().put("save", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { saveFile(); }
        });
        editor.getActionMap().put("undo", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { if (undoManager.canUndo()) undoManager.undo(); }
        });
        editor.getActionMap().put("redo", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { if (undoManager.canRedo()) undoManager.redo(); }
        });
        editor.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                //viewToModel2D is nice because it takes a position of the mouse and converts it to a text character offset
                int offset = editor.viewToModel2D(e.getPoint());
                String token = getTokenAt(offset);
                if (token != null) {
                    onTokenHovered(token);
                }
            }
        });
        editor.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (!e.isControlDown() || !SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }
                int offset = editor.viewToModel2D(e.getPoint());
                String token = getTokenAt(offset);
                if (token != null) {
                    onTokenCtrlClicked(token);
                }
            }
        });

        JScrollPane editorScroll = new JScrollPane(editor);
        editorScroll.setBorder(null);
        editorScroll.getViewport().setBackground(BACKGROUND);

        projectTree = new JTree();
        projectTree.setBackground(PANEL);
        projectTree.setForeground(TEXT);
        projectTree.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        projectTree.setRootVisible(true);
        projectTree.setShowsRootHandles(true);
        projectTree.setRowHeight(24);
        projectTree.setBorder(new EmptyBorder(5, 5, 5, 5));

        projectTree.setCellRenderer(new DefaultTreeCellRenderer() {
            @Override
            public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
                super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus);

                if (value instanceof DefaultMutableTreeNode treeNode && treeNode.getUserObject() instanceof FileNode(Path path)) {
                    setText(path.getFileName() == null ? path.toString() : path.getFileName().toString());

                    //TODO - uncomment this once I can find where to remove that annoying white highlighter
//                    if (Files.isDirectory(path)) {
//                        setForeground(selected ? Color.WHITE : new Color(220, 190, 115));
//                    } else {
//                        setForeground(selected ? Color.WHITE : TEXT);
//                    }
                }

                return this;
            }
        });

        projectTree.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleProjectTreeClick(e);
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                // Some platforms trigger popup menus on mouse release instead.
                if (e.isPopupTrigger()) {
                    handleProjectTreeClick(e);
                }
            }
        });

        JPanel projectPanel = new JPanel(new BorderLayout());
        projectPanel.setBackground(PANEL);
        projectPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));

        JLabel projectTitle = new JLabel("  PROJECT");
        projectTitle.setForeground(MUTED);
        projectTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        projectTitle.setBorder(new EmptyBorder(10, 0, 10, 0));

        projectPanel.add(projectTitle, BorderLayout.NORTH);
        projectPanel.add(new JScrollPane(projectTree), BorderLayout.CENTER);

        // Editor + terminal
        terminal.editorTerminalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, editorScroll, null);
        terminal.editorTerminalSplit.setResizeWeight(1.0);
        terminal.editorTerminalSplit.setDividerSize(5);
        terminal.editorTerminalSplit.setBorder(null);
        terminal.editorTerminalSplit.setBackground(BACKGROUND);

        // Left tool bar
        JPanel toolStripe = new JPanel();
        toolStripe.setLayout(new BoxLayout(toolStripe, BoxLayout.Y_AXIS));
        toolStripe.setBackground(TOOLBAR);
        toolStripe.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));

        //TODO - this shouldn't be text
        JButton terminalButton = createButton(">_");
        terminalButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        terminalButton.addActionListener(_ -> terminal.toggleTerminal());

        toolStripe.add(Box.createVerticalStrut(8));
        toolStripe.add(terminalButton);

        // Project explorer + editor
        JSplitPane projectEditorSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, projectPanel, terminal.editorTerminalSplit);

        projectEditorSplit.setDividerLocation(260);
        projectEditorSplit.setDividerSize(5);
        projectEditorSplit.setBorder(null);
        projectEditorSplit.setBackground(BACKGROUND);

        JPanel main = new JPanel(new BorderLayout());
        main.add(toolStripe, BorderLayout.WEST);
        main.add(projectEditorSplit, BorderLayout.CENTER);

        return main;
    }

    private JPanel createStatusBar() {
        JPanel status = new JPanel(new BorderLayout());
        status.setBackground(TOOLBAR);
        status.setBorder(new EmptyBorder(5, 10, 5, 10));

        statusLabel = new JLabel("Ready");
        statusLabel.setForeground(MUTED);
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));

        status.add(statusLabel, BorderLayout.WEST);

        editor.addCaretListener(e -> {
            int caret = e.getDot();

            Element root = editor.getDocument().getDefaultRootElement();
            int line = root.getElementIndex(caret);

            int column = caret - root.getElement(line).getStartOffset();

            statusLabel.setText("BlueScript     |     Line " + (line + 1) + ", Column " + (column + 1));
        });

        return status;
    }

    private void selectFile(Path file) {
        TreePath treePath = findTreePath((DefaultMutableTreeNode) projectTree.getModel().getRoot(), file.toAbsolutePath().normalize());

        if (treePath != null) {
            projectTree.setSelectionPath(treePath);
            projectTree.scrollPathToVisible(treePath);
            //TODO: the file is the selected file, so it won't be opened: call an internal helper method instead
            openFile(file);
        }
    }

    private TreePath findTreePath(DefaultMutableTreeNode node, Path target) {
        Object object = node.getUserObject();

        if (object instanceof FileNode(Path path) && path.toAbsolutePath().normalize().equals(target)) {
            return new TreePath(node.getPath());
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            TreePath result = findTreePath((DefaultMutableTreeNode) node.getChildAt(i), target);

            if (result != null) {
                return result;
            }
        }

        return null;
    }

    private void openFile(Path path) {
        if (path.equals(currentFile)) {
            return;
        }

        if (!confirmSaveChanges()) {
            return;
        }

        if (path.toString().endsWith(".bex")){
            BexTheRunner.run(path, true);
            return;
        }

        try {
            loadingFile = true;

            String source = Files.readString(path, StandardCharsets.UTF_8);

            editor.setText(source);
            editor.setCaretPosition(0);

            currentFile = path;
            fileHasUnsavedChanges = false;

            updateFileLabel();

            statusLabel.setText("Opened " + path.getFileName());

        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent != null ? parent : frame, "Could not open file:\n" + path + "\n\n" + e.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            loadingFile = false;
        }
    }

    private void saveFile() {
        if (currentFile == null) {
            return;
        }

        try {
            Files.writeString(currentFile, editor.getText(), StandardCharsets.UTF_8);
            fileHasUnsavedChanges = false;
            updateFileLabel();

            statusLabel.setText("Saved " + currentFile.getFileName());

        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent != null ? parent : frame, "Could not save file:\n" + e.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void markDirty() {
        if (loadingFile || currentFile == null) {
            return;
        }

        fileHasUnsavedChanges = true;
        updateFileLabel();
    }

    private void updateFileLabel() {
        if (currentFile == null) {
            fileLabel.setText("No file open");
            return;
        }

        String name = currentFile.getFileName().toString();
        fileLabel.setText(name + (fileHasUnsavedChanges ? " *" : ""));
    }

    protected boolean confirmSaveChanges() {
        if (!fileHasUnsavedChanges) {
            return true;
        }

        int result = JOptionPane.showConfirmDialog(parent != null ? parent : frame, "Save changes to " + currentFile.getFileName() + "?",
                "Unsaved Changes", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.CANCEL_OPTION || result == JOptionPane.CLOSED_OPTION) {
            return false;
        }

        if (result == JOptionPane.YES_OPTION) {
            saveFile();
            return !fileHasUnsavedChanges;
        }

        return true;
    }

    public JPanel getEditorPanel() {
        return editorPanel;
    }

    private void chooseProject() {
        if (!confirmSaveChanges()) {
            return;
        }

        JFileChooser chooser = new JFileChooser(projectPath.toFile());
        chooser.setDialogTitle("Open BlueScript Project");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        if (chooser.showOpenDialog(parent != null ? parent : frame) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        projectPath = chooser.getSelectedFile().toPath().toAbsolutePath().normalize();
        Settings.addRecentProject(String.valueOf(projectPath));
        currentFile = null;
        fileHasUnsavedChanges = false;

        editor.setText("");
        updateFileLabel();
        refreshProjectTree(projectTree, projectPath);

        if (parent != null) {
            parent.setTitle("BlueScript - " + projectPath.getFileName());
        } else {
            frame.setTitle("BlueScript - " + projectPath.getFileName());
        }

        statusLabel.setText("Opened project " + projectPath.getFileName());
    }

    //Copied from Abstract IDE
    private void openRecentProject(JFrame frame) {
        List<String> recent = Settings.getRecentProjects();
        if (recent.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No recent projects found.");
            return;
        }

        String selected = (String) JOptionPane.showInputDialog(
                frame, "Select a recent project:",
                "Open Recent Project", JOptionPane.PLAIN_MESSAGE,
                null, recent.toArray(), recent.getFirst()
        );

        if (selected != null) {
            File selectedFolder = new File(selected);
            projectPath = selectedFolder.toPath().toAbsolutePath().normalize();
            currentFile = null;
            fileHasUnsavedChanges = false;

            editor.setText("");
            updateFileLabel();
            refreshProjectTree(projectTree, projectPath);

            if (parent != null) {
                parent.setTitle("BlueScript - " + projectPath.getFileName());
            } else {
                frame.setTitle("BlueScript - " + projectPath.getFileName());
            }

            statusLabel.setText("Opened project " + projectPath.getFileName());
        }
    }

    private void returnToParent() {
        if (!confirmSaveChanges()) {
            return;
        }

        parent.setContentPane(previousContent);
        parent.setTitle(previousTitle);
        parent.revalidate();
        parent.repaint();
    }

    private final Highlighter.HighlightPainter errorPainter = new SquigglyUnderlinePainter(new Color(255, 75, 75));
    private final List<Object> errorHighlights = new ArrayList<>();

    public void highlightErrorLine(int line) {
        SwingUtilities.invokeLater(() -> {
            try {
                Highlighter highlighter = editor.getHighlighter();

                for (Object tag : errorHighlights) {
                    highlighter.removeHighlight(tag);
                }

                errorHighlights.clear();

                Element root = editor.getDocument().getDefaultRootElement();

                if (line < 1 || line > root.getElementCount()) {
                    return;
                }

                Element element = root.getElement(line - 1);

                int start = element.getStartOffset();
                int end = Math.min(element.getEndOffset(), editor.getDocument().getLength());

                if (start < end) {
                    Object tag = highlighter.addHighlight(start, end, errorPainter);
                    errorHighlights.add(tag);
                }

                editor.setCaretPosition(start);
                editor.requestFocusInWindow();

            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }

    public void clearErrorHighlights() {
        SwingUtilities.invokeLater(() -> {
            Highlighter highlighter = editor.getHighlighter();

            for (Object tag : errorHighlights) {
                highlighter.removeHighlight(tag);
            }

            errorHighlights.clear();
        });
    }

    private void onTokenHovered(String token) {
        //TODO - Display documentation / information about this token.
    }

    private void onTokenCtrlClicked(String token) {
        //TODO - Find the declaration of this token and navigate to it.
    }

    private String getTokenAt(int offset) {
        try {
            String source = editor.getDocument().getText(0, editor.getDocument().getLength());

            if (offset < 0 || offset >= source.length()) {
                return null;
            }

            int start = offset;
            while (start > 0 && isTokenCharacter(source.charAt(start - 1))) {
                start--;
            }

            int end = offset;
            while (end < source.length() && isTokenCharacter(source.charAt(end))) {
                end++;
            }

            if (start == end) {
                return null;
            }

            return source.substring(start, end);

        } catch (BadLocationException e) {
            return null;
        }
    }

    private boolean isTokenCharacter(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    private void buildProject() {
        try {
            BexTheBuilder.build();
        } catch (Exception e){
            System.err.println("Failed to build project: " + e);
            e.printStackTrace();
        }
    }

    //TODO - below code is wrong ai slop probably

    private void runCurrentFile(boolean shouldDebug) {
        if (terminal.programRunning) {
            return;
        }

        if (currentFile == null) {
            JOptionPane.showMessageDialog(parent != null ? parent : frame, "No script is currently open.", "Cannot Run", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!confirmSaveChanges()) {
            return;
        }

        if (!currentFile.toString().endsWith(".bs")) {
            JOptionPane.showMessageDialog(parent != null ? parent : frame, "The selected file is not a BlueScript file.", "Cannot Run", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Path packageRoot = EditorUtils.findPackageRoot(currentFile);

        if (packageRoot == null) {
            JOptionPane.showMessageDialog(parent != null ? parent : frame, "Could not find the package root (src/main/java).", "Cannot Run", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String programID = packageRoot.relativize(currentFile).toString().replace('\\', '.').replace('/', '.').replaceFirst("\\.bs$", "");

        // Open the terminal automatically.
        if (!terminal.terminalVisible) {
            terminal.toggleTerminal();
        }

        terminal.terminalOutput.setText("");
        terminal.terminalOutput.append("> Running " + programID + "\n\n");

        statusLabel.setText("Running " + programID + "...");
        terminal.programRunning = true;

        // Preserve the application's original output streams.
        terminal.originalOut = System.out;
        terminal.originalErr = System.err;
        terminal.originalIn = System.in;

        PrintStream terminalStream = new PrintStream(new AirportTerminal.TerminalOutputStream(terminal), true, StandardCharsets.UTF_8);
        if (AirportTerminal.shouldReplaceTerminalOrUseJavaTerminal) {
            System.setOut(terminalStream);
            System.setErr(terminalStream);
            System.setIn(terminal.inputStream);
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                BlueProgramInterpreter interpreter = new BlueProgramInterpreter("Main_? TODO - find name");
                interpreter.addPackageRoots(List.of(packageRoot));
                interpreter.run(programID, false);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    statusLabel.setText("Finished running " + programID);
                    terminal.printToTerminal("\n> Process finished successfully.\n");
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    cause.printStackTrace();

                    if (cause instanceof BlueScriptException error) {
                        highlightErrorLine(error.getLine());
                    }

                    statusLabel.setText("Execution failed");
                    terminal.printToTerminal("\n> Process finished with an error.\n");
                } finally {
                    terminalStream.flush();
                    System.setOut(terminal.originalOut);
                    System.setErr(terminal.originalErr);
                    terminalStream.close();
                    terminal.programRunning = false;
                }
            }
        }.execute();
    }

    public void stopCurrentFile(){
        //TODO - stop current file
        terminal.programRunning = false;
    }

    public Path getCodeDirectoryPath() {
        try (Stream<Path> paths = Files.walk(projectPath)) {
            Path result = paths.filter(Files::isDirectory).filter(path -> path.getFileName() != null && path.getFileName().toString().startsWith("src")).findFirst().orElse(null);
            if (result != null) {
                return result;
            }
        } catch (IOException ignored) {}

        // Walk DIRECTLY upward through parent directories looking for src
        Path current = projectPath;

        while (current != null) {
            Path src = current.resolve("src");

            if (Files.isDirectory(src)) {
                return src;
            }

            current = current.getParent();
        }

        throw new RuntimeException("It appears that I have FAILED to locate the code directory!");
    }

    public Path getBongFilePath() {
        try (Stream<Path> paths = Files.walk(projectPath)) {
            return paths.filter(Files::isRegularFile).filter(path -> path.getFileName().toString().endsWith(".bong")).findFirst().orElse(null);
        } catch (IOException e) {
            throw new RuntimeException("The looks at which this apparent situation has thrown us into conclusively demonstrates" +
                    "that I have FAILED to locate one of the bong files within the bounds of this project!", e);
        }
    }

    private void handleProjectTreeClick(MouseEvent e) {
        TreePath treePath = projectTree.getPathForLocation(e.getX(), e.getY());

        if (treePath == null) {
            return;
        }

        projectTree.setSelectionPath(treePath);

        Object selected = treePath.getLastPathComponent();

        if (!(selected instanceof DefaultMutableTreeNode treeNode) || !(treeNode.getUserObject() instanceof FileNode(Path path))) {
            return;
        }

        if (SwingUtilities.isRightMouseButton(e) || e.isPopupTrigger()) {
            EditorUtils.openRightClickMenu(path, e.getX(), e.getY(), projectTree);
            return;
        }

        if (SwingUtilities.isLeftMouseButton(e) && Files.isRegularFile(path)) {
            openFile(path);
        }
    }
}
