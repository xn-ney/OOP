package inventory.ui;

import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

// ---------- SVG icon generator ----------
public final class IconFactory {
    private IconFactory() {}

    // ---------- create an icon node for UI buttons ----------
    public static Node icon(String name) {
        SVGPath path = new SVGPath();
        path.setContent(pathData(name));
        path.getStyleClass().add("icon-path");

        StackPane frame = new StackPane(path);
        frame.getStyleClass().add("icon");
        return frame;
    }

    // ---------- generate 24x24 stage icon via pixel writer ----------
    public static Image stageIcon() {
        int s = 24;
        Color iconColor = Color.web("#404040");
        WritableImage img = new WritableImage(s, s);
        PixelWriter pw = img.getPixelWriter();

        for (int y = 0; y < s; y++)
            for (int x = 0; x < s; x++)
                pw.setColor(x, y, Color.TRANSPARENT);

        drawFrame(pw, iconColor, 5, 3, 19, 8, 2);
        drawFrame(pw, iconColor, 4, 11, 20, 21, 2);
        for (int x = 7; x <= 17; x++) {
            pw.setColor(x, 16, iconColor);
            pw.setColor(x, 17, iconColor);
        }

        return img;
    }

    // ---------- draw a thick-outline rectangle on the pixel writer ----------
    private static void drawFrame(PixelWriter pw, Color c, int x1, int y1, int x2, int y2, int t) {
        for (int x = x1; x <= x2; x++)
            for (int dy = 0; dy < t; dy++)
                pw.setColor(x, y1 + dy, c);
        for (int x = x1; x <= x2; x++)
            for (int dy = 0; dy < t; dy++)
                pw.setColor(x, y2 - dy, c);
        for (int y = y1 + t; y <= y2 - t; y++)
            for (int dx = 0; dx < t; dx++)
                pw.setColor(x1 + dx, y, c);
        for (int y = y1 + t; y <= y2 - t; y++)
            for (int dx = 0; dx < t; dx++)
                pw.setColor(x2 - dx, y, c);
    }

    // ---------- create a badge icon (larger frame) ----------
    public static Node badge(String name) {
        Node icon = icon(name);
        icon.getStyleClass().add("icon-badge");
        return icon;
    }

    // ---------- SVG path data for each icon name ----------
    private static String pathData(String name) {
        switch (name) {
            case "box":
                return "M3 7 L12 2 L21 7 L12 12 Z M3 7 L3 17 L12 22 L12 12 Z M21 7 L21 17 L12 22 L12 12 Z";
            case "plus":
                return "M11 4 L13 4 L13 11 L20 11 L20 13 L13 13 L13 20 L11 20 L11 13 L4 13 L4 11 L11 11 Z";
            case "edit":
                return "M5 17 L5 20 L8 20 L18.5 9.5 L15.5 6.5 Z M14.5 5.5 L16.5 3.5 L20.5 7.5 L18.5 9.5 Z";
            case "delete":
                return "M7 8 L17 8 L16 21 L8 21 Z M9 4 L15 4 L16 6 L20 6 L20 8 L4 8 L4 6 L8 6 Z";
            case "report":
                return "M6 3 L16 3 L20 7 L20 21 L6 21 Z M15 3 L15 8 L20 8 M9 12 L17 12 M9 16 L17 16";
            case "theme":
                return "M12 3 A9 9 0 1 0 21 12 A7 7 0 0 1 12 3";
            case "logout":
                return "M4 4 L13 4 L13 6 L6 6 L6 18 L13 18 L13 20 L4 20 Z M14 8 L20 12 L14 16 L14 13 L9 13 L9 11 L14 11 Z";
            case "user":
                return "M12 12 A4 4 0 1 0 12 4 A4 4 0 0 0 12 12 M4 21 A8 7 0 0 1 20 21";
            case "lock":
                return "M7 10 L7 8 A5 5 0 0 1 17 8 L17 10 M6 10 L18 10 L18 21 L6 21 Z";
            case "inventory":
                return "M4 5 L20 5 L20 9 L4 9 Z M6 11 L18 11 L18 20 L6 20 Z M9 14 L15 14";
            case "shield":
                return "M12 3 L20 6 L19 12 A10 10 0 0 1 12 21 A10 10 0 0 1 5 12 L4 6 Z M8 12 L11 15 L16 9";
            case "close":
                return "M6 6 L18 18 M18 6 L6 18";
            case "save":
                return "M5 4 L17 4 L20 7 L20 20 L4 20 L4 4 Z M8 4 L8 10 L16 10 L16 4 M8 20 L8 14 L16 14 L16 20";
            case "category":
                return "M4 5 L10 5 L10 11 L4 11 Z M14 5 L20 5 L20 11 L14 11 Z M4 15 L10 15 L10 21 L4 21 Z M14 15 L20 15 L20 21 L14 21 Z";
            case "alert":
                return "M12 3 L22 20 L2 20 Z M12 9 L12 14 M12 17 L12 18";
            default:
                return "M4 4 L20 4 L20 20 L4 20 Z";
        }
    }
}
