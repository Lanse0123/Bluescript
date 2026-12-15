
package lanse.bex;

import lanse.bluescript.Main;
import lanse.bluescript.editor.BlueScriptEditor;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class BexTheBuilder {

    public static void build() throws IOException {
        BlueScriptEditor editor = Main.blueScriptEditor;

        Path codeDirectory = editor.getCodeDirectoryPath();
        Path bongFile = editor.getBongFilePath();

        BongConfiguration config = BongTheReader.readFile(bongFile);

        if (config == null) {
            throw new IOException("Could not read bong configuration!");
        }

        if (codeDirectory == null || !Files.isDirectory(codeDirectory)) {
            throw new IOException("Invalid BlueScript code directory!");
        }

        if (!Files.isRegularFile(bongFile)) {
            throw new IOException("Missing bong configuration file!");
        }

        String mainFile = config.mainFile();
        Path outputFile = bongFile.getParent().resolve(config.projectName() + ".bex").toAbsolutePath().normalize();
        boolean shouldObfuscate = config.obfuscate();

        codeDirectory = codeDirectory.toAbsolutePath().normalize();
        bongFile = bongFile.toAbsolutePath().normalize();

        //YES IT CAN! DONT LET YOUR DREAMS BE DREAMS, JUST DO IT!
//        if (outputFile.startsWith(codeDirectory)) {
//            throw new IOException("Output file cannot be inside the code directory!");
//        }

        Path mainPath = codeDirectory.resolve(mainFile).normalize();

        if (!mainPath.startsWith(codeDirectory) || !Files.isRegularFile(mainPath)) {
            Path found = null;

            try (Stream<Path> paths = Files.walk(codeDirectory)) {
                found = paths.filter(Files::isRegularFile).filter(path -> path.endsWith(mainFile)).findFirst().orElse(null);
            }

            if (found == null) {
                throw new IOException("Main file does not exist: " + mainFile);
            }

            mainPath = found;
        }

        Files.createDirectories(outputFile.getParent());

        try (OutputStream out = Files.newOutputStream(outputFile); ZipOutputStream zip = new ZipOutputStream(out)) {
            addFile(zip, bongFile, "project.bong");

            try (Stream<Path> paths = Files.walk(codeDirectory)) {
                for (Path path : paths.sorted(Comparator.naturalOrder()).toList()) {
                    if (Files.isSymbolicLink(path)) {
                        throw new IOException("Symbolic links are not supported: " + path);
                    }

                    Path relative = codeDirectory.relativize(path);

                    String entryName = "code/" + relative.toString().replace('\\', '/');

                    if (Files.isDirectory(path)) {
                        if (!entryName.endsWith("/")) {
                            entryName += "/";
                        }

                        zip.putNextEntry(new ZipEntry(entryName));
                        zip.closeEntry();

                    } else {
                        if (shouldObfuscate){
                            //TODO - obfuscate all non tokens, and rename all variables to generic a, b, c, etc
                            // ALl user defined class names can also be obfuscated to A, B, C, D, etc
                            // then add it
                            // screw proguard
                            // All this should only happen if it is a bs file
                        }
                        // else {
                        addFile(zip, path, entryName);
                    }
                }
            }
        }

        System.out.println("Successfully built: " + outputFile);
    }

    private static void addFile(ZipOutputStream zip, Path file, String entryName) throws IOException {
        zip.putNextEntry(new ZipEntry(entryName));

        try (InputStream in = Files.newInputStream(file)) {
            in.transferTo(zip);
        }

        zip.closeEntry();
    }
}
