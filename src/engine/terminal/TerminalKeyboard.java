package engine.terminal;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/** Queues terminal keys and collects text for profile and party prompts. */
final class TerminalKeyboard implements AutoCloseable {
    static final int UP = 1001, DOWN = 1002, LEFT = 1003, RIGHT = 1004;
    static final int EOF = -2;

    private final LinkedBlockingDeque<Integer> keys = new LinkedBlockingDeque<>();
    private final AtomicBoolean closed = new AtomicBoolean(false);
    private TerminalKeySource source;

    void start() {
        closed.set(false);
        source = TerminalKeySource.open();
        if (source == null) {
            keys.offerLast(EOF);
            return;
        }
        if (source.isRaw()) startByteReader(source.stream());
        else startLineReader();
    }

    private void startByteReader(InputStream stream) {
        if (stream == null) {
            keys.offerLast(EOF);
            return;
        }
        Thread reader = new Thread(() -> {
            try {
                int key;
                while (!closed.get() && (key = stream.read()) >= 0) {
                    keys.put(key);
                }
            } catch (Exception ignored) {
            } finally {
                keys.offerLast(EOF);
            }
        }, "TerminalKeyReader");
        reader.setDaemon(true);
        reader.start();
    }

    private void startLineReader() {
        Thread reader = new Thread(() -> {
            try {
                BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
                String line;
                while (!closed.get() && (line = input.readLine()) != null) {
                    for (int i = 0; i < line.length(); i++) {
                        keys.put((int) line.charAt(i));
                    }
                    keys.put((int) '\n');
                }
            } catch (Exception ignored) {
            } finally {
                keys.offerLast(EOF);
            }
        }, "TerminalLineReader");
        reader.setDaemon(true);
        reader.start();
    }

    boolean isRaw() {
        return source != null && source.isRaw();
    }

    int poll() {
        Integer value = keys.poll();
        if (value == null) return -1;
        if (value == EOF) {
            keys.offerFirst(EOF);
            return EOF;
        }
        if (value != 27) return value;
        try {
            Integer bracket = keys.poll(25, TimeUnit.MILLISECONDS);
            if (bracket == null) return 27;
            if (bracket == EOF) {
                keys.offerFirst(EOF);
                return 27;
            }
            if (bracket != (int) '[') {
                keys.offerFirst(bracket);
                return 27;
            }
            Integer arrow = keys.poll(25, TimeUnit.MILLISECONDS);
            if (arrow == null) return 27;
            if (arrow == EOF) {
                keys.offerFirst(EOF);
                return 27;
            }
            if (arrow == (int) 'A') return UP;
            if (arrow == (int) 'B') return DOWN;
            if (arrow == (int) 'D') return LEFT;
            if (arrow == (int) 'C') return RIGHT;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return 27;
    }

    String readLine(String label, String initial) {
        String initText = initial == null ? "" : initial;
        StringBuilder result = new StringBuilder(initText);
        System.out.println();
        printLinePrompt(label, result.toString());
        try {
            while (!closed.get()) {
                int key = keys.take();
                if (key == EOF) {
                    keys.offerFirst(EOF);
                    System.out.println();
                    return null;
                }
                if (key == 27) {
                    System.out.println();
                    return null;
                }
                if (key == '\n' || key == '\r') {
                    System.out.println();
                    return result.toString().trim();
                }
                if (key == 8 || key == 127) {
                    if (result.length() > 0) result.setLength(result.length() - 1);
                } else if (key >= 32 && key < 127 && result.length() < 26) {
                    result.append((char) key);
                }
                if (isRaw()) {
                    printLinePrompt(label, result.toString());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return null;
    }

    private void printLinePrompt(String label, String current) {
        if (isRaw()) {
            System.out.print("\r\033[2K> " + label + " [Enter=OK, Esc=Batal]: " + current);
        } else {
            System.out.print("> " + label + " [" + current + "]: ");
        }
        System.out.flush();
    }

    int readChoice(String prompt) {
        boolean yes = false;
        System.out.println();
        printChoicePrompt(prompt, yes);
        try {
            while (!closed.get()) {
                int key = keys.take();
                if (key == EOF) {
                    keys.offerFirst(EOF);
                    System.out.println();
                    return 0;
                }
                if (key == 27) {
                    System.out.println();
                    return 0;
                }
                if (key == 'y' || key == 'Y') {
                    yes = true;
                    if (isRaw()) printChoicePrompt(prompt, yes);
                } else if (key == 'n' || key == 'N') {
                    yes = false;
                    if (isRaw()) printChoicePrompt(prompt, yes);
                } else if (key == '\n' || key == '\r') {
                    System.out.println();
                    return yes ? 1 : 0;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return 0;
    }

    private void printChoicePrompt(String prompt, boolean yes) {
        if (isRaw()) {
            String indicator = yes ? "[Y/n] -> YA" : "[y/N] -> TIDAK";
            System.out.print("\r\033[2K? " + prompt + " " + indicator + " (tekan Y/N lalu Enter): ");
        } else {
            System.out.print("? " + prompt + " [y/N]: ");
        }
        System.out.flush();
    }

    @Override
    public void close() {
        closed.set(true);
        keys.offerFirst(EOF);
        if (source != null) source.close();
    }
}
