package engine.terminal;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Selects raw host-terminal input or standard input and restores terminal mode on exit. */
final class TerminalKeySource implements AutoCloseable {
    private InputStream stream;
    private boolean raw;
    private Process windowsReader;
    private String savedTty;

    private TerminalKeySource(InputStream stream, boolean raw) {
        this.stream = stream;
        this.raw = raw;
    }

    static TerminalKeySource open() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        TerminalKeySource source = new TerminalKeySource(System.in, false);
        try {
            if (os.contains("win")) return source.openWindows();
            if (System.console() != null) return source.openUnix();
            return source;
        } catch (Exception ignored) {
            source.close();
            return new TerminalKeySource(System.in, false);
        }
    }

    private TerminalKeySource openWindows() throws Exception {
        String script = "$ErrorActionPreference='Stop'; while ($true) {"
                + "$k=$Host.UI.RawUI.ReadKey('NoEcho,IncludeKeyDown');"
                + "switch ($k.VirtualKeyCode) {38 {[Console]::Out.Write([char]27+'[A');continue}"
                + "40 {[Console]::Out.Write([char]27+'[B');continue}"
                + "37 {[Console]::Out.Write([char]27+'[D');continue}"
                + "39 {[Console]::Out.Write([char]27+'[C');continue}}"
                + "if ($k.VirtualKeyCode -eq 13) {[Console]::Out.Write([char]10)}"
                + "elseif ($k.Character -ne [char]0) {[Console]::Out.Write($k.Character)}"
                + "[Console]::Out.Flush() }";
        windowsReader = new ProcessBuilder(
                "powershell.exe", "-NoLogo", "-NoProfile", "-ExecutionPolicy", "Bypass", "-Command", script)
                .redirectInput(ProcessBuilder.Redirect.INHERIT)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();
        Thread.sleep(150);
        if (!windowsReader.isAlive()) throw new IllegalStateException("Key reader did not start");
        stream = windowsReader.getInputStream();
        raw = true;
        return this;
    }

    private TerminalKeySource openUnix() throws Exception {
        Process save = new ProcessBuilder("sh", "-c", "stty -g < /dev/tty").start();
        byte[] state = save.getInputStream().readAllBytes();
        if (save.waitFor() != 0) return this;
        savedTty = new String(state, StandardCharsets.UTF_8).trim();
        Process mode = new ProcessBuilder("sh", "-c", "stty -echo -icanon min 1 time 0 < /dev/tty").start();
        if (mode.waitFor() == 0) { stream = System.in; raw = true; }
        return this;
    }

    InputStream stream() { return stream; }
    boolean isRaw() { return raw; }

    @Override
    public void close() {
        if (savedTty != null) {
            try { new ProcessBuilder("sh", "-c", "stty " + savedTty + " < /dev/tty").start().waitFor(); }
            catch (Exception ignored) { }
            savedTty = null;
        }
        if (windowsReader != null) { windowsReader.destroyForcibly(); windowsReader = null; }
    }
}