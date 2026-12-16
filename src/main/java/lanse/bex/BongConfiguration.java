package lanse.bex;

public record BongConfiguration(String projectName, String mainFile, String iconFile,
                                String author, String description, boolean obfuscate, boolean openTerminal) { }