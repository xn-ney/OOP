package inventory;

// ---------- classpath diagnostics ----------
public class ModuleDiag2 {
    public static void main(String[] args) {
        String modPath = System.getProperty("jdk.module.path");
        String classPath = System.getProperty("java.class.path");
        System.out.println("=== Eclipse Launch Diagnostic ===");
        System.out.println("jdk.module.path: " + (modPath == null ? "NOT SET" : modPath));
        System.out.println("java.class.path: " + (classPath == null ? "NOT SET" : classPath.length() + " chars"));
        if (classPath != null && classPath.length() > 0) {
            for (String entry : classPath.split(";")) {
                System.out.println("  CP: " + entry);
            }
        }
        System.out.println("sun.java.command: " + System.getProperty("sun.java.command", "unknown"));
    }
}
