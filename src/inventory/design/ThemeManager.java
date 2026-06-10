package inventory.design;

// ---------- imports ----------
import javafx.scene.Scene;
import java.util.HashSet;
import java.util.Set;

// ---------- light/dark theme manager ----------
public class ThemeManager {

    private static final ThemeManager INSTANCE = new ThemeManager();
    private final Set<Scene> scenes;
    private String currentTheme;

    private ThemeManager() {
        scenes = new HashSet<>();
        currentTheme = "light";
    }

    public static ThemeManager getInstance() {
        return INSTANCE;
    }

    // ---------- scene tracking ----------
    public void registerScene(Scene scene) {
        scenes.add(scene);
        applyTheme(scene);
    }

    public void unregisterScene(Scene scene) {
        scenes.remove(scene);
    }

    // ---------- theme switching ----------
    public void setTheme(String theme) {
        if (!theme.equals("light") && !theme.equals("dark")) return;
        currentTheme = theme;
        for (Scene scene : scenes) {
            applyTheme(scene);
        }
    }

    public void toggle() {
        setTheme(currentTheme.equals("light") ? "dark" : "light");
    }

    public String getCurrentTheme() {
        return currentTheme;
    }

    public boolean isDark() {
        return "dark".equals(currentTheme);
    }

    private void applyTheme(Scene scene) {
        scene.getStylesheets().clear();
        scene.getStylesheets().add(
            getClass().getResource("base.css").toExternalForm()
        );
        scene.getStylesheets().add(
            getClass().getResource(currentTheme + ".css").toExternalForm()
        );
    }
}
