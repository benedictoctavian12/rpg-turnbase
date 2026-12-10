package engine.terminal;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/** Chooses a terminal viewport from environment settings or the Windows console size. */
final class TerminalDimensions {
    private TerminalDimensions() { }

    static int[] discover(boolean raw) {
        int columns = 160, rows = raw ? 48 : 36;
        String envCols = System.getenv("COLUMNS"), envRows = System.getenv("LINES");
        try { if (envCols != null) columns = Integer.parseInt(envCols); } catch (NumberFormatException ignored) { }
        try { if (envRows != null) rows = Integer.parseInt(envRows); } catch (NumberFormatException ignored) { }
        if (raw && (envCols == null || envRows == null) && isWindows()) {
            int[] size = queryWindowsConsole();
            if (size != null) { columns = size[0]; rows = size[1]; }
        }
        return new int[]{Math.max(60, columns), Math.max(24, rows)};
    }

    static int setting(String env, String property, int fallback) {
        try { return Integer.parseInt(System.getProperty(property, System.getenv(env))); }
        catch (Exception ignored) { return fallback; }
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    private static int[] queryWindowsConsole() {
        try {
            Process p = new ProcessBuilder("powershell.exe", "-NoLogo", "-NoProfile", "-Command",
                    "$s=$Host.UI.RawUI.WindowSize; Write-Output ($s.Width.ToString()+','+$s.Height.ToString())")
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            if (!p.waitFor(800, TimeUnit.MILLISECONDS)) { p.destroyForcibly(); return null; }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line = reader.readLine();
                if (line == null) return null;
                String[] size = line.trim().split(",");
                return new int[]{Integer.parseInt(size[0]), Integer.parseInt(size[1])};
            }
        } catch (Exception ignored) { return null; }
    }
}
