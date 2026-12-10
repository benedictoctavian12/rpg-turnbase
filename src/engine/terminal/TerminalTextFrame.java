package engine.terminal;

import java.util.ArrayList;
import java.util.List;

/** Shared vertical page layout for every CLI screen. */
final class TerminalTextFrame {
    private static final int WIDTH = Math.min(118,
            Math.max(76, TerminalDimensions.setting("CYBER_COLUMNS", "cyber.columns",
                    TerminalDimensions.discover(System.console() != null)[0]) - 2));
    private final boolean ansi;
    private boolean colorAccents = true;

    TerminalTextFrame(boolean ansi) { this.ansi = ansi; }
    void setColorAccents(boolean enabled) { colorAccents = enabled; }

    void show(String title, String context, List<String> information, List<Action> actions,
              String prompt, boolean alert) {
        String cyan = ansi && colorAccents ? "\033[96m" : "";
        String reset = ansi ? "\033[0m" : "";
        String red = ansi && colorAccents && alert ? "\033[1;37;41m" : "";
        StringBuilder out = new StringBuilder(6000);
        if (ansi) out.append("\033[2J\033[H");
        border(out, cyan, reset);
        row(out, title.toUpperCase(), alert ? red : cyan, reset, true);
        border(out, cyan, reset);
        wrap(out, context, "", reset);
        out.append('\n');
        section(out, "INFORMASI UTAMA", cyan, reset);
        for (String item : information) {
            if (item == null || item.isEmpty()) { out.append('\n'); continue; }
            if (item.startsWith("## ")) section(out, item.substring(3), cyan, reset);
            else wrap(out, item, "", reset);
        }
        out.append('\n');
        section(out, "PILIH TINDAKAN", cyan, reset);
        for (Action action : actions) {
            wrap(out, "[" + action.key + "] " + action.label, "  ", reset);
            if (action.description != null && !action.description.isEmpty()) {
                wrap(out, action.description, "      ", reset);
            }
            out.append('\n');
        }
        if (prompt != null && !prompt.isEmpty()) {
            wrap(out, prompt, "", reset);
            out.append("> ");
        }
        if (ansi) out.append("\033[J");
        System.out.print(out);
        System.out.flush();
    }

    private void border(StringBuilder out, String color, String reset) {
        out.append(color).append("=".repeat(WIDTH)).append(reset).append('\n');
    }
    private void section(StringBuilder out, String title, String color, String reset) {
        out.append(color).append("--- ").append(title).append(" ")
                .append("-".repeat(Math.max(0, WIDTH - title.length() - 5))).append(reset).append('\n');
    }
    private void row(StringBuilder out, String value, String color, String reset, boolean centered) {
        if (!centered) { wrap(out, value, color, reset); return; }
        String clean = value.length() > WIDTH ? value.substring(0, WIDTH) : value;
        int left = Math.max(0, (WIDTH - clean.length()) / 2);
        out.append(color).append(" ".repeat(left)).append(clean).append(reset).append('\n');
    }
    private void wrap(StringBuilder out, String value, String indent, String reset) {
        int max = Math.max(20, WIDTH - indent.length());
        String text = value == null ? "" : value;
        for (String logicalLine : text.split("\\R", -1)) {
            String remaining = logicalLine;
            while (remaining.length() > max) {
                int split = remaining.lastIndexOf(' ', max);
                if (split < 1) split = max;
                out.append(indent).append(remaining, 0, split).append(reset).append('\n');
                remaining = remaining.substring(split).trim();
            }
            out.append(indent).append(remaining).append(reset).append('\n');
        }
    }

    static final class Action {
        final String key, label, description;
        Action(String key, String label, String description) {
            this.key = key; this.label = label; this.description = description;
        }
    }

    static List<Action> actions(Action... values) {
        List<Action> list = new ArrayList<>();
        java.util.Collections.addAll(list, values);
        return list;
    }
}
