package inventory;

// ---------- imports ----------
import java.lang.module.ModuleFinder;
import java.lang.module.ModuleReference;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

// ---------- module system diagnostics ----------
public class ModuleDiag {
    public static void main(String[] args) {
        System.out.println("=== Module System Diagnostics ===");
        System.out.println("java.version: " + System.getProperty("java.version"));
        System.out.println("sun.java.command: " + System.getProperty("sun.java.command", "unknown"));

        Set<String> fxModules = ModuleLayer.boot().modules().stream()
            .map(m -> m.getName())
            .filter(n -> n.contains("javafx"))
            .collect(Collectors.toSet());
        System.out.println("Resolved javafx modules: " + (fxModules.isEmpty() ? "NONE" : fxModules));

        String modPath = System.getProperty("jdk.module.path");
        System.out.println("jdk.module.path: " + (modPath == null ? "NOT SET" : modPath));

        String classPath = System.getProperty("java.class.path");
        System.out.println("java.class.path (first 300 chars): " +
            (classPath == null ? "NOT SET" : classPath.substring(0, Math.min(300, classPath.length()))));

        String[] paths = {
            "C:\\Users\\lopez\\eclipse-workspace\\OOP\\lib",
            "C:\\Users\\lopez\\Downloads\\openjfx-21.0.11_windows-x64_bin-sdk\\javafx-sdk-21.0.11\\lib"
        };
        for (String sp : paths) {
            java.nio.file.Path p = Paths.get(sp);
            boolean exists = java.nio.file.Files.exists(p);
            if (exists) {
                ModuleFinder finder = ModuleFinder.of(p);
                Optional<ModuleReference> found = finder.find("javafx.controls");
                System.out.println("Path[" + sp + "]: " + (found.isPresent() ? "FOUND javafx.controls" : "not found"));
            } else {
                System.out.println("Path[" + sp + "]: DOES NOT EXIST");
            }
        }
    }
}
