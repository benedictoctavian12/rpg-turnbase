package engine.cli;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Enables direct key input using the host terminal, with a line-buffered fallback. */
final class TerminalKeySource implements AutoCloseable {
    private final InputStream stream;
    private final boolean raw;
    private Process windowsReader;
    private String unixMode;

    private TerminalKeySource(InputStream stream, boolean raw) {
        this(stream, raw, null, null);
    }

    private TerminalKeySource(InputStream stream, boolean raw, Process windowsReader, String unixMode) {
        this.stream = stream;
        this.raw = raw;
        this.windowsReader = windowsReader;
        this.unixMode = unixMode;
    }

    static TerminalKeySource open() {
        if (System.console() == null) return new TerminalKeySource(System.in, false);
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        return os.contains("win") ? windows() : unix();
    }

    private static TerminalKeySource windows() {
        TerminalKeySource source = new TerminalKeySource(System.in, false);
        try {
            String script = "$ErrorActionPreference='Stop'; while ($true) { $k=$Host.UI.RawUI.ReadKey('NoEcho,IncludeKeyDown'); if ($k.Character -ne [char]0) { [Console]::Out.Write($k.Character); [Console]::Out.Flush() } }";
            source.windowsReader = new ProcessBuilder("powershell.exe", "-NoLogo", "-NoProfile", "-Command", script)
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            Thread.sleep(100);
            if (source.windowsReader.isAlive())
                return new TerminalKeySource(source.windowsReader.getInputStream(), true, source.windowsReader, null);
        } catch (Exception ignored) { }
        source.close();
        return new TerminalKeySource(System.in, false);
    }

    private static TerminalKeySource unix() {
        TerminalKeySource source = new TerminalKeySource(System.in, false);
        try {
            Process save = new ProcessBuilder("sh", "-c", "stty -g < /dev/tty").start();
            byte[] state = save.getInputStream().readAllBytes();
            if (save.waitFor() != 0) return source;
            source.unixMode = new String(state, StandardCharsets.UTF_8).trim();
            Process rawInput = new ProcessBuilder("sh", "-c", "stty -echo -icanon min 1 time 0 < /dev/tty").start();
            if (rawInput.waitFor() == 0) return new TerminalKeySource(System.in, true, null, source.unixMode);
        } catch (Exception ignored) { }
        return source;
    }

    InputStream stream() { return stream; }
    boolean isRaw() { return raw; }

    @Override
    public void close() {
        try {
            if (unixMode != null) new ProcessBuilder("sh", "-c", "stty " + unixMode + " < /dev/tty").start().waitFor();
        } catch (Exception ignored) { }
        if (windowsReader != null) windowsReader.destroyForcibly();
    }
}
