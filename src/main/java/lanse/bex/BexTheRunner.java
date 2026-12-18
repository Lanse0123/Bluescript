package lanse.bex;

import lanse.bluescript.BlueProgramInterpreter;
import lanse.bluescript.Main;
import lanse.bluescript.editor.AirportTerminal;
import lanse.bluescript.editor.EditorUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

//TODO - I need a way to get a Description and Author from a bex file from the OS, so this might need to do the whole extraction
// Just to find the bong file, and just to show the author and description...
public final class BexTheRunner {

    public static void run (Path bexFile, boolean calledFromBluescriptEditor){
        try (ExtractedProject project = extract(bexFile)) {

            BongConfiguration config = BongTheReader.readFile(project.bongFile);

            Path packageRoot = EditorUtils.findPackageRoot(project.directory);

            String mainFile = config.mainFile().replace(".bs", "");

            if (packageRoot == null){
                System.err.println("Error finding the package root of Bex file?");
            }
            else {
                BlueProgramInterpreter interpreter = new BlueProgramInterpreter(mainFile);
                interpreter.addPackageRoots(List.of(packageRoot));
                Main.bexInterpreters.add(interpreter);

                if (!calledFromBluescriptEditor && config.openTerminal()) {
                    AirportTerminal.openNewAirportTerminalFromBluestoneOS();
                }

                interpreter.run(mainFile, true);
            }
        } catch (Exception e){
            System.out.println("Failed to extract project: " + e);
        }
    }

    public static ExtractedProject extract(Path bexFile) throws IOException {
        Path directory = Files.createTempDirectory("bluescript-");

        try (InputStream in = Files.newInputStream(bexFile);
             ZipInputStream zip = new ZipInputStream(in)) {

            ZipEntry entry;

            while ((entry = zip.getNextEntry()) != null) {
                Path destination = directory.resolve(entry.getName()).normalize();

                // Prevent ZIP path traversal attacks.
                if (!destination.startsWith(directory)) {
                    throw new IOException("Invalid BEX archive entry: " + entry.getName());
                }

                if (entry.isDirectory()) {
                    Files.createDirectories(destination);
                } else {
                    Files.createDirectories(destination.getParent());
                    Files.copy(zip, destination);
                }

                zip.closeEntry();
            }

            Path bong = directory.resolve("project.bong");
            Path code = directory.resolve("code");

            if (!Files.isRegularFile(bong) || !Files.isDirectory(code)) {
                throw new IOException("Invalid BEX project structure!");
            }

            return new ExtractedProject(directory, bong, code);

        } catch (Exception e) {
            deleteDirectory(directory);
            throw e;
        }
    }

    public static void deleteDirectory(Path directory) throws IOException {
        if (!Files.exists(directory)) return;

        try (Stream<Path> paths = Files.walk(directory)) {
            for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        }
    }

    public record ExtractedProject(Path directory, Path bongFile, Path codeDirectory) implements AutoCloseable {
        @Override
        public void close() throws IOException {
            deleteDirectory(directory);
        }
    }
}
