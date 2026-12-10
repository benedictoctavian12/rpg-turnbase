package engine.terminal;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;

/** Queues terminal keys and collects text for profile and party prompts. */
final class TerminalKeyboard implements AutoCloseable {
    static final int UP = 1001, DOWN = 1002, LEFT = 1003, RIGHT = 1004;
    private final LinkedBlockingDeque<Integer> keys = new LinkedBlockingDeque<>();
    private TerminalKeySource source;

    void start() {
        source = TerminalKeySource.open();
        if (source.isRaw()) startByteReader(source.stream());
        else startLineReader();
    }

    private void startByteReader(InputStream stream) {
        Thread reader = new Thread(() -> {
            try { int key; while ((key = stream.read()) >= 0) keys.put(key); }
            catch (Exception ignored) { }
        }, "TerminalKeyReader");
        reader.setDaemon(true);
        reader.start();
    }

    private void startLineReader() {
        Thread reader = new Thread(() -> {
            try (BufferedReader input = new BufferedReader(new InputStreamReader(System.in))) {
                String line;
                while ((line = input.readLine()) != null) {
                    for (int i = 0; i < line.length(); i++) keys.put((int) line.charAt(i));
                    keys.put((int) '\n');
                }
            } catch (Exception ignored) { }
        }, "TerminalLineReader");
        reader.setDaemon(true);
        reader.start();
    }

    boolean isRaw() { return source != null && source.isRaw(); }

    int poll() {
        Integer value = keys.poll();
        if (value == null) return -1;
        if (value != 27) return value;
        try {
            Integer bracket = keys.poll(25, TimeUnit.MILLISECONDS);
            if (bracket == null) return 27;
            if (bracket != (int) '[') { keys.offerFirst(bracket); return 27; }
            Integer arrow = keys.poll(25, TimeUnit.MILLISECONDS);
            if (arrow == null) return 27;
            if (arrow == (int) 'A') return UP;
            if (arrow == (int) 'B') return DOWN;
            if (arrow == (int) 'D') return LEFT;
            if (arrow == (int) 'C') return RIGHT;
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return 27;
    }

    String readLine(String label, String initial) {
        System.out.print("\n" + label + " [" + (initial == null ? "" : initial) + "]: ");
        System.out.flush();
        StringBuilder result = new StringBuilder();
        try {
            while (true) {
                int key = keys.take();
                if (key == '\n' || key == '\r') {
                    System.out.println();
                    return (result.length() == 0 && initial != null ? initial : result.toString()).trim();
                }
                if (key == 27) return null;
                if (key == 8 || key == 127) { if (result.length() > 0) result.setLength(result.length() - 1); }
                else if (key >= 32 && key < 127 && result.length() < 26) result.append((char) key);
                if (isRaw()) {
                    System.out.print("\r" + label + " [Enter=ok, Esc=cancel]: " + result + "  ");
                    System.out.flush();
                }
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); return null; }
    }

    int readChoice(String prompt) {
        System.out.print("\n" + prompt + " [y/N]: ");
        System.out.flush();
        try {
            boolean yes = false;
            int key;
            do {
                key = keys.take();
                if (key == 'y' || key == 'Y') yes = true;
                if (key == 'n' || key == 'N' || key == 27) yes = false;
            } while (key != '\n' && key != '\r');
            return yes ? 1 : 0;
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); return 0; }
    }

    @Override
    public void close() { if (source != null) source.close(); }
}
