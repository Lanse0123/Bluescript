package lanse.bex;

public class BongTemplateGenerator {

    public static String makeTemplate(){
        return """
                "ProjectName" = "Your project name goes here.",
                
                "MainFile" = "Your main BlueScript file goes here.",
                
                "IconFile" = "Your path to a png file goes here.",
                
                "Author" = "Your name goes here.",
                
                "Description" = "Project Description goes here.",
                
                "Obfuscate" = false,
                
                "OpenTerminal" = false
               
                
                """;
    }
}
