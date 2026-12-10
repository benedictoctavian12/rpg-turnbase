package engine.terminal;

import engine.GameState;
import engine.GameInputState;

/** Translates terminal input into menu actions and the original game input state. */
final class TerminalController {
    private final TerminalKeyboard keyboard;
    private final GameInputState input;
    private final TerminalGameSession game;
    private final Runnable exit;
    private final TerminalMenuActions menus;
    private final TerminalBattleControls battle;
    private final StringBuilder line = new StringBuilder();

    TerminalController(TerminalKeyboard keyboard, TerminalGameSession game, Runnable exit) {
        this.keyboard = keyboard;
        this.game = game;
        this.input = game.getInput();
        this.exit = exit;
        menus = new TerminalMenuActions(game, exit);
        battle = new TerminalBattleControls(input);
    }

    boolean poll(GameState state) {
        if (keyboard.isRaw()) {
            int key = keyboard.poll();
            if (key == TerminalKeyboard.EOF) {
                exit.run();
                return true;
            }
            return key >= 0 && handleKey(key, state);
        }
        int key;
        boolean changed = false;
        while ((key = keyboard.poll()) >= 0) {
            if (key == TerminalKeyboard.EOF) {
                exit.run();
                return true;
            }
            if (key == '\n' || key == '\r') {
                String command = line.toString().trim().toLowerCase();
                line.setLength(0);
                changed |= handleCommand(command, state);
            } else if (key == 8 || key == 127) {
                if (line.length() > 0) line.setLength(line.length() - 1);
            } else if (key >= 32 && key < 127 && line.length() < 24) {
                line.append((char) key);
            }
        }
        return changed;
    }

    void expireKeys(long now) { battle.expire(now); }

    String controlHint(GameState state) {
        return state == GameState.BATTLE
                ? "WASD move | Q skill | R ultimate | B boss | 1-5 switch | ESC retreat | X exit"
                : "Number/letter shortcuts run menu actions | ENTER select | ESC back | X exit";
    }

    private boolean handleCommand(String command, GameState state) {
        if (state == GameState.PARTY && input.isTextInputActive()) {
            if (command.isEmpty() || "enter".equals(command) || "select".equals(command) || "escape".equals(command)) {
                input.setTextInputActive(false); return true;
            }
            if ("backspace".equals(command)) { input.deleteTerminalText(); return true; }
            for (int i = 0; i < command.length(); i++) input.appendTerminalText(command.charAt(i));
            return true;
        }
        if (state == GameState.BATTLE && command.length() > 1) {
            boolean changed = false;
            for (int i = 0; i < command.length(); i++) changed |= handleKey(command.charAt(i), state);
            return changed;
        }
        if (command.isEmpty()) {
            if (state == GameState.TITLE || state == GameState.VICTORY || state == GameState.GAME_OVER) {
                return handleKey('\n', state);
            }
            if (state == GameState.PROFILE_SELECT) return false;
            return menus.handle('\n', state);
        }
        if (command.length() == 1) return handleKey(command.charAt(0), state);
        switch (command) {
            case "enter": case "select": return menus.handle('\n', state);
            case "up": return move(0, -1);
            case "down": return move(0, 1);
            case "left": return move(-1, 0);
            case "right": return move(1, 0);
            case "skill": return handleKey('q', state);
            case "ultimate": return handleKey('r', state);
            case "boss": return handleKey('b', state);
            case "escape": return back(state);
            default: return false;
        }
    }

    private boolean handleKey(int key, GameState state) {
        if (state == GameState.PARTY && input.isTextInputActive()) {
            if (key == 27 || key == '\n' || key == '\r') input.setTextInputActive(false);
            else if (key == 8 || key == 127) input.deleteTerminalText();
            else if (key >= 32 && key < 127) input.appendTerminalText((char) key);
            return true;
        }
        if (key >= 'A' && key <= 'Z') key = Character.toLowerCase((char) key);
        if (key == 'x' || key == 3) { exit.run(); return true; }
        if (key == 27) return back(state);
        if (state == GameState.BATTLE) return battle.handle(key);
        if (menus.handle(key, state)) return true;
        switch (key) {
        case 'i': case 'k': case TerminalKeyboard.UP: return move(0, -1);
        case 'j': case TerminalKeyboard.DOWN: return move(0, 1);
        case 'h': case TerminalKeyboard.LEFT: return move(-1, 0);
        case 'l': case TerminalKeyboard.RIGHT: return move(1, 0);
            case '\n': case '\r': case ' ': return menus.handle(key, state);
            default: return false;
        }
    }

    private boolean back(GameState state) {
        if (state == GameState.BATTLE) { input.escPressed = true; return true; }
        if (state == GameState.PARTY || state == GameState.GACHA || state == GameState.SETTINGS) { game.transition(GameState.LOBBY); return true; }
        if (state == GameState.VICTORY || state == GameState.GAME_OVER) {
            game.returnToHub(); return true;
        }
        if (state == GameState.PROFILE_SELECT) exit.run();
        else game.transition(GameState.LOBBY);
        return true;
    }

    private boolean move(int dx, int dy) {
        if (game.getCurrentState() == GameState.PARTY) game.setSelectedSlot(game.getSelectedSlot() + (dy < 0 ? -1 : dy > 0 ? 1 : 0));
        return true;
    }
}
