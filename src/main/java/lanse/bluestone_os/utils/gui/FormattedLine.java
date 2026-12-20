package lanse.bluestone_os.utils.gui;

import org.intellij.lang.annotations.MagicConstant;

import java.awt.*;
import java.util.stream.Stream;

/**
 * Territory of James
 * <br><br>
 * Contains a line of text, and some formatting customizations. Mainly used to provide styling for {@link TextRenderer}.
 * You can call any of the constructors, or create and cache a specific {@link FormatSetting} object. One special note:
 * most constructors have default values for unspecified attributes ({@code color = Color.WHITE} and {@code fontStyle = Font.PLAIN})
 * but if you call the constructor with _no_ attributes (or pass in a {@code null} {@link FormatSetting}, then it
 * causes <em>no</em> formatting to be applied, so whatever was set last will be used.
 */
public record FormattedLine(String line, FormatSetting formatting, boolean hardLineBreak) {
    public static final FormatSetting DEFAULT_FORMAT = new FormatSetting(12f, Font.PLAIN, Color.WHITE);

    public FormattedLine(String line) {
        this(line, (FormatSetting) null, true);
    }

    public void applyFormatting(Graphics g) {
        if (formatting != null) {
            formatting.apply(g);
        }
    }

    public FontMetrics getMetrics(Graphics g) {
        if (formatting != null) {
            return g.getFontMetrics(g.getFont().deriveFont(formatting.fontSize()).deriveFont(formatting.fontStyle()));
        }
        else {
            return g.getFontMetrics();
        }
    }

    public Stream<FormattedLine> breakOnNewline() {
        return line.lines().map(text -> new FormattedLine(text, formatting, true));
    }

    public record FormatSetting(float fontSize, @MagicConstant(flags = {Font.PLAIN, Font.BOLD, Font.ITALIC}) int fontStyle, Color color) {
        void apply(Graphics g) {
            g.setFont(g.getFont().deriveFont(fontSize).deriveFont(fontStyle));
            g.setColor(color);
        }
    }
}
