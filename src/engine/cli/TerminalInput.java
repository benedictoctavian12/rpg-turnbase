package engine.cli;

import java.io.InputStream;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Queues key presses and provides a small line editor for CLI menus. */
final class TerminalInput implements AutoCloseable {
    private final LinkedBlockingQueue<Integer> keys = new LinkedBlockingQueue<>();
    private TerminalKeySource source;

    void start() {
        source = TerminalKeySource.open();
        Thread reader = new Thread(() -> readKeys(source.stream()), "CliKeyboardReader");
        reader.setDaemon(true);
        reader.start();
    }

    private void readKeys(InputStream stream) {
        try {
            int key;
            while ((key = stream.read()) >= 0) keys.put(key);
        } catch (Exception ignored) { }
    }

    int poll() { Integer key = keys.poll(); return key == null ? -1 : key; }

    int poll(long timeoutMillis) throws InterruptedException {
        Integer key = keys.poll(timeoutMillis, TimeUnit.MILLISECONDS);
        return key == null ? -1 : key;
    }

    String readLine(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        StringBuilder line = new StringBuilder();
        try {
            while (true) {
                int key = keys.take();
                if (key == '\r' || key == '\n') { System.out.println(); return line.toString().trim(); }
                if (key == 3 || key == 4) return "quit";
                editLine(line, key);
                System.out.flush();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "quit";
        }
    }

    private void editLine(StringBuilder line, int key) {
        if (key == 8 || key == 127) {
            if (line.length() > 0) {
                line.setLength(line.length() - 1);
                if (source.isRaw()) System.out.print("\b \b");
            }
        } else if (key >= 32 && key < 127) {
            line.append((char) key);
            if (source.isRaw()) System.out.print((char) key);
        }
    }

    @Override
    public void close() { if (source != null) source.close(); }
}
