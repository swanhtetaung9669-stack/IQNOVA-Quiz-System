package quiz;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import javax.swing.ImageIcon;
import javax.swing.JFrame;

public final class IQNOVABranding {

    private IQNOVABranding() {
    }

    public static void applyWindowIcon(JFrame frame) {
        var logo = IQNOVABranding.class.getResource(
                "/assets/images/iqnova-logo.jpg");
        if (logo == null) {
            throw new IllegalStateException(
                    "IQNOVA logo resource is unavailable.");
        }
        frame.setIconImage(new ImageIcon(logo).getImage());
    }

    public static Font getMyanmarFont(int style, int size) {
        String[] preferredFonts = {
                "Noto Sans Myanmar",
                "Myanmar Text",
                "Myanmar3",
                "Noto Serif Myanmar"
        };
        String[] availableFonts = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();

        for (String preferredFont : preferredFonts) {
            for (String availableFont : availableFonts) {
                if (preferredFont.equalsIgnoreCase(availableFont)) {
                    return new Font(availableFont, style, size);
                }
            }
        }

        return new Font(Font.DIALOG, style, size);
    }
}
