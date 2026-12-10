package engine.terminal;

import java.io.File;
import java.util.Locale;

/** Opens a real terminal window when the IDE launches this program without a console. */
public final class TerminalLauncher {
    private TerminalLauncher() { }

    public static boolean openIfNeeded(String[] args) {
        if (System.console() != null || Boolean.getBoolean("cyber.cli.child")) return false;
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String java = new File(System.getProperty("java.home"), "bin"
                + File.separator + (os.contains("win") ? "java.exe" : "java")).getAbsolutePath();
        String classpath = System.getProperty("java.class.path", "bin");
        try {
            if (os.contains("win")) {
                String script = "$Host.UI.RawUI.WindowTitle='Cyber-Chrono CLI'; chcp 65001 > $null; "
                        + "$env:CYBER_COLUMNS=$Host.UI.RawUI.WindowSize.Width; "
                        + "$env:CYBER_ROWS=$Host.UI.RawUI.WindowSize.Height; & '" + ps(java)
                        + "' '-Dfile.encoding=UTF-8' '-Dcyber.cli.child=true' '-cp' '" + ps(classpath) + "' 'App'";
                String command = "start \"Cyber-Chrono CLI\" powershell.exe -NoLogo -NoExit -Command \""
                        + script.replace("\"", "\\\"") + "\"";
                new ProcessBuilder("cmd.exe", "/c", command).start();
                return true;
            }
            new ProcessBuilder("x-terminal-emulator", "-e", java, "-Dfile.encoding=UTF-8", "-Dcyber.cli.child=true", "-cp", classpath, "App").start();
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static String ps(String value) { return value.replace("'", "''"); }
}
