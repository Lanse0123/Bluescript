package lanse.bluescript;

import lanse.bluescript.keywordlike.BluescriptKeywords;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Element;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

public class BlueScriptEditor {

    //TODO - add area for printing to show up

    private static final Color BACKGROUND = new Color(43, 43, 43);
    private static final Color PANEL = new Color(49, 51, 53);
    private static final Color TOOLBAR = new Color(60, 63, 65);
    private static final Color BORDER = new Color(70, 73, 75);
    private static final Color TEXT = new Color(220, 220, 220);
    private static final Color MUTED = new Color(150, 150, 150);

    private JFrame frame;
    private JFrame parent;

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

    private record FileNode(Path path) {}

    private BlueScriptEditor() {}

    public static void openEditor(Optional<JFrame> parent, Optional<Path> scriptPath, boolean shouldCreateNewForBonk) {
        SwingUtilities.invokeLater(() -> {
            BlueScriptEditor instance = new BlueScriptEditor();
            instance.parent = parent.orElse(null);

            Path selectedPath;

            if (scriptPath.isPresent()) {
                selectedPath = scriptPath.get().toAbsolutePath().normalize();

                if (!Files.exists(selectedPath)) {
                    JOptionPane.showMessageDialog(instance.parent, "The specified path does not exist:\n" + selectedPath, "Project Not Found", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle("Open BlueScript Project");
                chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

                if (chooser.showOpenDialog(instance.parent) != JFileChooser.APPROVE_OPTION) {
                    return;
                }

                selectedPath = chooser.getSelectedFile().toPath();
            }

            if (Files.isDirectory(selectedPath)) {
                instance.projectPath = selectedPath;
            } else {
                instance.projectPath = selectedPath.getParent();
                instance.currentFile = selectedPath;
            }

            if (instance.projectPath == null || !Files.isDirectory(instance.projectPath)) {
                JOptionPane.showMessageDialog(instance.parent, "Could not determine the project directory.", "Invalid Project", JOptionPane.ERROR_MESSAGE);
                return;
            }

            instance.createWindow();

            if (instance.currentFile != null) {
                instance.selectFile(instance.currentFile);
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
                        System.exit(0);
                    }
                }
            });

            frame.setVisible(true);
        }

        refreshProjectTree();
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

        JButton open = createButton("Open Project");
        open.addActionListener(_ -> chooseProject());
        left.add(open);

        JButton save = createButton("Save");
        save.addActionListener(_ -> saveFile());
        left.add(save);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        center.setOpaque(false);

        //TODO - shouldnt be text
        JButton run = createButton("▶ Run");
        run.setBackground(new Color(45, 125, 65));
        run.setForeground(Color.WHITE);
        run.setFont(run.getFont().deriveFont(Font.BOLD));

        run.addActionListener(_ -> runCurrentFile());

        center.add(run);

        fileLabel = new JLabel("No file open");
        fileLabel.setForeground(TEXT);

        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(center, BorderLayout.CENTER);
        toolbar.add(fileLabel, BorderLayout.EAST);

        return toolbar;
    }

    private JPanel createMainPanel() {
        editor = new JTextPane();
        editor.setBackground(BACKGROUND);
        editor.setForeground(TEXT);
        editor.setCaretColor(Color.WHITE);
        editor.setSelectionColor(new Color(65, 90, 120));
        editor.setSelectedTextColor(Color.WHITE);
        editor.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        editor.setBorder(new EmptyBorder(10, 10, 10, 10));
        editor.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                markDirty();
                SwingUtilities.invokeLater(BlueScriptEditor.this::updateColors);
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                markDirty();
                SwingUtilities.invokeLater(BlueScriptEditor.this::updateColors);
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                // Attribute changes from syntax highlighting aren't edits.
            }
        });

        editor.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "save");

        editor.getActionMap().put("save", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { saveFile(); }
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

        projectTree.addTreeSelectionListener(_ -> {
            Object selected = projectTree.getLastSelectedPathComponent();

            if (selected instanceof DefaultMutableTreeNode treeNode && treeNode.getUserObject() instanceof FileNode(Path path) && Files.isRegularFile(path)) {
                openFile(path);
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

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, projectPanel, editorScroll);

        split.setDividerLocation(260);
        split.setDividerSize(5);
        split.setBorder(null);
        split.setBackground(BACKGROUND);

        JPanel main = new JPanel(new BorderLayout());
        main.add(split, BorderLayout.CENTER);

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

    private void updateColors() {
        try {
            String source = editor.getText();
            StyledDocument document = editor.getStyledDocument();

            // Reset everything to the default text color. (MUTED BECAUSE DEFAULT IS COMMENTED OUT. IF IT'S NOT A
            // bs FILE, USE TEXT INSTEAD OF MUTED.)
            SimpleAttributeSet defaultStyle = new SimpleAttributeSet();
            StyleConstants.setForeground(defaultStyle, MUTED);

            document.setCharacterAttributes(0, document.getLength(), defaultStyle, true);

            List<BlueScriptParser.Token> tokenList = BlueScriptParser.tokenize(source);

            Element root = document.getDefaultRootElement();

            for (BlueScriptParser.Token token : tokenList) {
                Color color = BluescriptKeywords.keywordColor(token);

                if (color == null) {
                    continue;
                }

                int line = token.line() - 1;
                int column = token.column() - 1;

                if (line < 0 || line >= root.getElementCount()) {
                    continue;
                }

                int offset = root.getElement(line).getStartOffset() + column;
                int length = token.text().length();

                if (offset < 0 || offset >= document.getLength()) {
                    continue;
                }

                length = Math.min(length, document.getLength() - offset);

                SimpleAttributeSet style = new SimpleAttributeSet();
                StyleConstants.setForeground(style, color);

                document.setCharacterAttributes(offset, length, style, true);
            }
            //TODO - Colors complain a lot in other file types
        } catch (Exception ignored){}
    }

    private void refreshProjectTree() {
        DefaultMutableTreeNode root = buildDirectoryTree(projectPath);
        projectTree.setModel(new DefaultTreeModel(root));
        projectTree.expandPath(new TreePath(root.getPath()));
    }

    private DefaultMutableTreeNode buildDirectoryTree(Path path) {
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(new FileNode(path));

        if (!Files.isDirectory(path)) {
            return node;
        }

        try (Stream<Path> stream = Files.list(path)) {
            //Water
            List<Path> children = stream.sorted(Comparator.comparing((Path p) -> !Files.isDirectory(p)).thenComparing(p -> p.getFileName().toString().toLowerCase(Locale.ROOT))).toList();

            for (Path child : children) {
                node.add(buildDirectoryTree(child));
            }

        } catch (IOException e) {
            System.err.println("Could not read directory: " + path);
            e.printStackTrace();
        }

        return node;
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

        try {
            loadingFile = true;

            String source = Files.readString(path, StandardCharsets.UTF_8);

            editor.setText(source);
            editor.setCaretPosition(0);
            updateColors();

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

    private boolean confirmSaveChanges() {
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
        currentFile = null;
        fileHasUnsavedChanges = false;

        editor.setText("");
        updateFileLabel();
        refreshProjectTree();

        if (parent != null) {
            parent.setTitle("BlueScript - " + projectPath.getFileName());
        } else {
            frame.setTitle("BlueScript - " + projectPath.getFileName());
        }

        statusLabel.setText("Opened project " + projectPath.getFileName());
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

    private JButton createButton(String text) {
        JButton button = new JButton(text);

        button.setForeground(TEXT);
        button.setBackground(TOOLBAR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(5, 10, 5, 10)));

        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return button;
    }

    //TODO - below code is wrong ai slop probably

    private void runCurrentFile() {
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

        Path packageRoot = findPackageRoot();

        if (packageRoot == null) {
            JOptionPane.showMessageDialog(parent != null ? parent : frame, "Could not find the BlueScript package root.", "Cannot Run", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String programID = packageRoot.relativize(currentFile).toString().replace('\\', '.').replace('/', '.').replaceFirst("\\.bs$", "");

        statusLabel.setText("Running " + programID + "...");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                BlueProgramInterpreter interpreter = new BlueProgramInterpreter();
                interpreter.addPackageRoots(List.of(packageRoot));
                interpreter.run(programID);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    statusLabel.setText("Finished running " + programID);

                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;

                    cause.printStackTrace();

                    statusLabel.setText("Execution failed");

                    JOptionPane.showMessageDialog(parent != null ? parent : frame, cause.getMessage(), "BlueScript Runtime Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private Path findPackageRoot() {
        Path current = currentFile.getParent();

        while (current != null) {
            if (current.getFileName() != null && current.getFileName().toString().equals("bluescript") && current.getParent() != null && current.getParent().getFileName().toString().equals("main")) {
                return current;
            }

            current = current.getParent();
        }

        return null;
    }
}
