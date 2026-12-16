package lanse.bluescript.editor;

import lanse.Storage;
import lanse.bex.BongTemplateGenerator;
import lanse.bluestone_os.BluestoneOS;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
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
        JMenuItem moveToDesktop = new JMenuItem("Move To Desktop");

        newFile.addActionListener(_ -> createNewFile(path, projectTree));
        delete.addActionListener(_ -> deleteFile(path, projectTree));
        duplicate.addActionListener(_ -> duplicateFile(path, projectTree));
        rename.addActionListener(_ -> renameFile(path, projectTree));
        moveToDesktop.addActionListener(_ -> moveToDesktop(path, projectTree));

        menu.add(newFile);
        menu.addSeparator();
        menu.add(delete);
        menu.add(duplicate);
        menu.add(rename);
        menu.add(moveToDesktop);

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


    private static void moveToDesktop(Path path, JTree projectTree) {
        Path source = path.toAbsolutePath().normalize();

        if (!Files.exists(source)) {
            showFileError("The selected file or folder no longer exists!", projectTree);
            return;
        }

        try {
            Path desktopDirectory = Storage.DESKTOP_DIR;

            Files.createDirectories(desktopDirectory);

            // Don't allow moving the project root
            Object rootObject = ((DefaultMutableTreeNode) projectTree.getModel().getRoot()).getUserObject();

            Path projectRoot = rootObject instanceof Path p ? p.toAbsolutePath().normalize() : rootObject instanceof File f ? f.toPath().toAbsolutePath().normalize() : null;

            if (source.equals(projectRoot)) {
                showFileError("You cannot move the project root to the desktop!", projectTree);
                return;
            }

            String filename = source.getFileName().toString();
            Path destination = desktopDirectory.resolve(filename);

            String baseName = filename;
            String extension = "";

            if (!Files.isDirectory(source)) {
                int dot = filename.lastIndexOf('.');

                if (dot > 0) {
                    baseName = filename.substring(0, dot);
                    extension = filename.substring(dot);
                }
            }

            for (int i = 2; Files.exists(destination); i++) {
                destination = desktopDirectory.resolve(baseName + " (" + i + ")" + extension);
            }

            int result = JOptionPane.showConfirmDialog(projectTree, "Move \"" + filename + "\" to the desktop?", "Move To Desktop", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

            if (result != JOptionPane.YES_OPTION) return;

            copyRecursively(source, destination);

            // SCARY!
            try {
                deleteRecursively(source);
            } catch (IOException ex) {
                deleteRecursively(destination);
                throw ex;
            }

            if (projectRoot != null) {
                refreshProjectTree(projectTree, projectRoot);
            }

            BluestoneOS.getDesktopPanel().updateDesktop();

        } catch (IOException ex) {
            showFileError("Failed to move to desktop: " + ex.getMessage(), projectTree);
        }
    }


    private static void showFileError(String message, JTree projectTree) {
        JOptionPane.showMessageDialog(projectTree, message, "File Operation Error", JOptionPane.ERROR_MESSAGE);
    }

    public static Path findPackageRoot(Path file) {
        Path start = Files.isDirectory(file) ? file : file.getParent();
        Path current = start;

        while (current != null) {
            if (isPackageRoot(current)) {
                return current;
            }

            current = current.getParent();
        }

        //If scanning parents fails to find the package root, look downwards at the CHILDREN instead

        if (start != null && Files.isDirectory(start)) {
            try (Stream<Path> paths = Files.walk(start)) {
                return paths.filter(Files::isDirectory).filter(EditorUtils::isPackageRoot).findFirst().orElse(null);
            } catch (IOException e) {
                Logger.getGlobal().log(Level.WARNING, "Failed to scan for package root", e);
            }
        }

        return null;
    }

    private static boolean isPackageRoot(Path path) {
        Path parent = path.getParent();

        return path.getFileName() != null
                && path.getFileName().toString().equals("bluescript")
                && parent != null
                && parent.getFileName() != null
                && parent.getFileName().toString().equals("main");
    }

    private static void copyRecursively(Path source, Path destination) throws IOException {
        try {
            Files.walkFileTree(source, new SimpleFileVisitor<>() {

                @NotNull
                @Override
                public FileVisitResult preVisitDirectory(@NotNull Path dir, @NotNull BasicFileAttributes attrs) throws IOException {
                    Path target = destination.resolve(source.relativize(dir));
                    Files.createDirectories(target);
                    return FileVisitResult.CONTINUE;
                }

                @NotNull
                @Override
                public FileVisitResult visitFile(@NotNull Path file, @NotNull BasicFileAttributes attrs) throws IOException {
                    Path target = destination.resolve(source.relativize(file));
                    Files.copy(file, target, LinkOption.NOFOLLOW_LINKS, StandardCopyOption.COPY_ATTRIBUTES);
                    return FileVisitResult.CONTINUE;
                }
            });

        } catch (IOException ex) {
            if (Files.exists(destination)) {
                deleteRecursively(destination);
            }
            throw ex;
        }
    }

    private static void deleteRecursively(Path path) throws IOException {
        Files.walkFileTree(path, new SimpleFileVisitor<>() {

            @NotNull
            @Override
            public FileVisitResult visitFile(@NotNull Path file, @NotNull BasicFileAttributes attrs) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @NotNull
            @Override
            public FileVisitResult postVisitDirectory(@NotNull Path dir, IOException exc) throws IOException {
                if (exc != null) throw exc;
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
