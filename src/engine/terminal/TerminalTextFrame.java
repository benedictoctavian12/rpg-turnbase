package engine.terminal;

import java.util.List;

/** Readable text frame with colored terminal blocks that echo the game's cyber palette. */
final class TerminalTextFrame {
    private static final int WIDTH = Math.min(118,
            Math.max(76, TerminalDimensions.setting("CYBER_COLUMNS", "cyber.columns",
                    TerminalDimensions.discover(System.console() != null)[0]) - 2));
    private final boolean ansi;
    private boolean effectsEnabled = true;

    TerminalTextFrame(boolean ansi) { this.ansi = ansi; }
    void setEffectsEnabled(boolean enabled) { effectsEnabled = enabled; }

    void show(String title, String subtitle, List<String> rows, String footer) {
        String cyan = ansi ? "\033[96m" : "", reset = ansi ? "\033[0m" : "";
        StringBuilder out = new StringBuilder(6000);
        if (ansi) out.append("\033[2J\033[H");
        out.append(cyan).append('+').append("-".repeat(WIDTH - 2)).append('+').append(reset).append('\n');
        row(out, "CYBER-CHRONO  //  " + title.toUpperCase(), cyan, reset);
        row(out, subtitle, cyan, reset);
        out.append(colorBlocks()).append('\n');
        out.append(cyan).append('+').append("-".repeat(WIDTH - 2)).append('+').append(reset).append('\n');
        int limit = Math.max(16, TerminalDimensions.setting("CYBER_ROWS", "cyber.rows", 40) - 8);
        int count = 0;
        for (String line : rows) {
            if (count++ >= limit) { row(out, "... terminal diperbesar untuk melihat semua item ...", "", ""); break; }
            row(out, line, "", "");
        }
        out.append(cyan).append('+').append("-".repeat(WIDTH - 2)).append('+').append(reset).append('\n');
        row(out, footer, "", "");
        if (ansi) out.append("\033[J");
        System.out.print(out);
        System.out.flush();
    }

    private void row(StringBuilder out, String text, String prefix, String reset) {
        int max = WIDTH - 4;
        String value = text == null ? "" : text;
        if (value.length() > max) value = value.substring(0, Math.max(0, max - 3)) + "...";
        out.append(prefix).append('|').append(reset).append(' ').append(value)
                .append(" ".repeat(Math.max(0, max - value.length()))).append(' ')
                .append(prefix).append('|').append(reset).append('\n');
    }

    private String colorBlocks() {
        if (!ansi || !effectsEnabled) return "  [ CYAN ]" + "=".repeat((WIDTH - 16) / 2) + "[ VIOLET ]";
        int segment = (WIDTH - 2) / 4;
        return block("0;196;220", segment) + block("28;58;100", segment)
                + block("126;63;170", segment) + block("211;135;18", WIDTH - 2 - segment * 3) + "\033[0m";
    }

    private String block(String rgb, int cells) { return "\033[48;2;" + rgb + "m" + " ".repeat(cells); }
}
