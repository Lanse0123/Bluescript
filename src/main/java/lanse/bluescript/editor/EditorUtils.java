package lanse.bluescript.editor;

import lanse.bex.BongTemplateGenerator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public class EditorUtils {

    protected static final Color BACKGROUND = new Color(43, 43, 43);
    protected static final Color PANEL = new Color(49, 51, 53);
    protected static final Color TOOLBAR = new Color(60, 63, 65);
    protected static final Color BORDER = new Color(70, 73, 75);
    protected static final Color TEXT = new Color(220, 220, 220);
    protected static final Color MUTED = new Color(150, 150, 150);

    public static JButton createButton(String text) {
        JButton button = new JButton(text);

        button.setForeground(TEXT);
        button.setBackground(TOOLBAR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(5, 10, 5, 10)));

        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return button;
    }

    private static DefaultMutableTreeNode buildDirectoryTree(Path path) {
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(new BlueScriptEditor.FileNode(path));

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

    public static void refreshProjectTree(JTree projectTree, Path projectPath) {
        DefaultMutableTreeNode root = buildDirectoryTree(projectPath);
        projectTree.setModel(new DefaultTreeModel(root));
        projectTree.expandPath(new TreePath(root.getPath()));
    }

    public static void openRightClickMenu(Path path, int x, int y, JTree projectTree) {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem newFile = new JMenuItem("New File");
        JMenuItem delete = new JMenuItem("Delete");
        JMenuItem duplicate = new JMenuItem("Duplicate");
        JMenuItem rename = new JMenuItem("Rename");

        newFile.addActionListener(_ -> createNewFile(path, projectTree));
        delete.addActionListener(_ -> deleteFile(path, projectTree));
        duplicate.addActionListener(_ -> duplicateFile(path, projectTree));
        rename.addActionListener(_ -> renameFile(path, projectTree));

        menu.add(newFile);
        menu.addSeparator();
        menu.add(delete);
        menu.add(duplicate);
        menu.add(rename);

        menu.show(projectTree, x, y);
    }

    private static void createNewFile(Path path, JTree projectTree) {
        Path directory = Files.isDirectory(path) ? path : path.getParent();

        if (directory == null) return;

        JTextField nameField = new JTextField(20);
        JComboBox<String> typeSelector = new JComboBox<>(new String[]{".bs", ".bong"});

        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("File name:"));
        panel.add(nameField);
        panel.add(new JLabel("File type:"));
        panel.add(typeSelector);

        int result = JOptionPane.showConfirmDialog(projectTree, panel, "Create New File", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        String extension = (String) typeSelector.getSelectedItem();

        if (name.isEmpty()) {
            showFileError("Please enter a file name!", projectTree);
            return;
        }

        try {
            assert extension != null;
            if (!name.endsWith(extension)) {
                name += extension;
            }

            Path newFile = directory.resolve(name).normalize();

            if (!newFile.startsWith(directory.normalize())) {
                showFileError("Invalid file name!", projectTree);
                return;
            }

            Files.createFile(newFile);

            if (extension.equals(".bong")) {
                Files.writeString(newFile, BongTemplateGenerator.makeTemplate());
            }

            refreshProjectTree(projectTree, path);

        } catch (IOException ex) {
            showFileError("Failed to create file: " + ex.getMessage(), projectTree);
        }
    }

    private static void deleteFile(Path path, JTree projectTree) {
        path = path.toAbsolutePath().normalize();

        if (path.equals(path.toAbsolutePath().normalize())) {
            showFileError("You cannot delete the project root directory!", projectTree);
            return;
        }

        int result = JOptionPane.showConfirmDialog(projectTree,
                "Are you sure you want to delete:\n" + path.getFileName() + "?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE
        );

        if (result != JOptionPane.YES_OPTION) return;

        try {
            if (Files.isDirectory(path)) {
                try (var paths = Files.walk(path)) {
                    for (Path file : paths.sorted(Comparator.reverseOrder()).toList()) {
                        Files.delete(file);
                    }
                }
            } else {
                Files.delete(path);
            }

            refreshProjectTree(projectTree, path);

        } catch (IOException ex) {
            showFileError("Failed to delete: " + ex.getMessage(), projectTree);
        }
    }

    private static void duplicateFile(Path path, JTree projectTree) {
        try {
            Path parent = path.getParent();

            if (parent == null) return;

            boolean isDirectory = Files.isDirectory(path);
            String filename = path.getFileName().toString();

            String extension = "";
            String baseName = filename;

            if (!isDirectory) {
                int dot = filename.lastIndexOf('.');

                if (dot > 0) {
                    baseName = filename.substring(0, dot);
                    extension = filename.substring(dot);
                }
            }

            Path duplicate;

            for (int i = 1; ; i++) {
                String suffix = i == 1 ? " (Copy)" : " (Copy " + i + ")";

                Path candidate = parent.resolve(baseName + suffix + extension);

                if (!Files.exists(candidate)) {
                    duplicate = candidate;
                    break;
                }
            }

            Path finalDuplicate = duplicate;

            if (isDirectory) {
                try (var paths = Files.walk(path)) {
                    for (Path source : paths.toList()) {
                        Path relative = path.relativize(source);
                        Path destination = finalDuplicate.resolve(relative);

                        if (Files.isDirectory(source)) {
                            Files.createDirectories(destination);
                        } else {
                            Files.copy(source, destination);
                        }
                    }
                }
            } else {
                Files.copy(path, duplicate);
            }

            refreshProjectTree(projectTree, path);

        } catch (IOException ex) {
            showFileError("Failed to duplicate: " + ex.getMessage(), projectTree);
        }
    }

    private static void renameFile(Path path, JTree projectTree) {
        String oldName = path.getFileName().toString();

        String newName = JOptionPane.showInputDialog(projectTree, "Enter the new name:", oldName);

        if (newName == null) return;

        newName = newName.trim();

        if (newName.isEmpty() || newName.equals(oldName)) return;

        try {
            Path namePath = Path.of(newName);

            if (namePath.isAbsolute() || namePath.getNameCount() != 1 || newName.equals(".") || newName.equals("..")) {
                showFileError("Invalid file name!", projectTree);
                return;
            }

            Path newPath = path.resolveSibling(newName);

            if (Files.exists(newPath)) {
                showFileError("A file with that name already exists!", projectTree);
                return;
            }

            Files.move(path, newPath);

            refreshProjectTree(projectTree, path);

        } catch (IOException | InvalidPathException ex) {
            showFileError("Failed to rename: " + ex.getMessage(), projectTree);
        }
    }

    private static void showFileError(String message, JTree projectTree) {
        JOptionPane.showMessageDialog(projectTree, message, "File Operation Error", JOptionPane.ERROR_MESSAGE);
    }

    public static Path findPackageRoot(Path file) {
        Path current = file.getParent();

        while (current != null) {
            if (current.getFileName() != null && current.getFileName().toString().equals("bluescript") && current.getParent() != null && current.getParent().getFileName().toString().equals("main")) {
                return current;
            }

            current = current.getParent();
        }

        return null;
    }
}
