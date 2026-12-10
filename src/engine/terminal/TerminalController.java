package engine.terminal;

import engine.GameInputState;
import model.characters.Hero;

/** Reads one selection at a time and routes live battle keys without menu-coordinate mapping. */
final class TerminalController {
    private final TerminalKeyboard keyboard;
    private final TerminalGameSession game;
    private final GameInputState input;
    private final Runnable exit;
    private final TerminalMenuActions menus;
    private final TerminalBattleControls battle;
    private final StringBuilder line = new StringBuilder();

    TerminalController(TerminalKeyboard keyboard, TerminalGameSession game, Runnable exit) {
        this.keyboard = keyboard; this.game = game; this.input = game.getInput(); this.exit = exit;
        menus = new TerminalMenuActions(game, exit); battle = new TerminalBattleControls(input);
    }

    boolean poll(TerminalPage page) {
        if (keyboard.isRaw()) {
            int key = keyboard.poll();
            if (key == TerminalKeyboard.EOF) { exit.run(); return true; }
            return key >= 0 && handleKey(key, page);
        }
        int key; boolean changed = false;
        while ((key = keyboard.poll()) >= 0) {
            if (key == TerminalKeyboard.EOF) { exit.run(); return true; }
            if (key == '\n' || key == '\r') {
                String command = line.toString().trim().toLowerCase(); line.setLength(0);
                changed |= handleCommand(command, page);
            } else if (key == 8 || key == 127) {
                if (line.length() > 0) line.setLength(line.length() - 1);
            } else if (key >= 32 && key < 127 && line.length() < 64) line.append((char) key);
        }
        return changed;
    }

    void expireKeys(long now) { battle.expire(now); }

    private boolean handleCommand(String command, TerminalPage page) {
        if (command.isEmpty()) return handleKey('\n', page);
        if ("enter".equals(command) || "select".equals(command)) return handleKey('\n', page);
        if ("escape".equals(command) || "esc".equals(command)) return back(page);
        if (page == TerminalPage.BATTLE && command.length() > 1) {
            boolean changed = false;
            for (int i = 0; i < command.length(); i++) changed |= handleKey(command.charAt(i), page);
            return changed;
        }
        if (command.length() == 1) return handleKey(command.charAt(0), page);
        return false;
    }

    private boolean handleKey(int key, TerminalPage page) {
        if (key >= 'A' && key <= 'Z') key = Character.toLowerCase((char) key);
        if (page == TerminalPage.BATTLE) {
            if (key == 27) { input.escPressed = true; return true; }
            if (key == 'x' || key == 3) { exit.run(); return true; }
            Hero hero = game.getParty().getActiveHero();
            if (key == 'q' && hero != null && hero.getSkillCdCurrent() > 0) {
                game.setBattleNotice("Skill belum siap. Sisa cooldown " + (hero.getSkillCdCurrent() / 60 + 1) + " detik.");
                return true;
            }
            if (key == 'r' && hero != null && hero.getUltCdCurrent() > 0) {
                game.setBattleNotice("Ultimate belum siap. Sisa cooldown " + (hero.getUltCdCurrent() / 60 + 1) + " detik.");
                return true;
            }
            if (key == 'b' && !game.canChallengeBoss()) {
                int defeated = game.getStage().getCreepsDefeated();
                int needed = game.getStage().getCreepsRequired();
                game.setBattleNotice(game.getStage().isBossActive()
                        ? "Boss sudah berada di arena. Kalahkan Boss untuk menyelesaikan stage."
                        : "Tantangan Boss terbuka setelah " + needed + " creep dikalahkan (" + defeated + "/" + needed + ").");
                return true;
            }
            if (key >= '1' && key <= '5' && key - '1' >= game.getParty().getActiveParty().size()) {
                game.setBattleNotice("Vanguard slot " + (key - '0') + " masih kosong.");
                return true;
            }
            return battle.handle(key);
        }
        if (key == 27) return back(page);
        if (page == TerminalPage.TITLE && (key == '\n' || key == '\r')) key = '1';
        return menus.handle(key, page);
    }

    private boolean back(TerminalPage page) {
        if (page == TerminalPage.BATTLE) { input.escPressed = true; return true; }
        if (menus.handle('0', page)) return true;
        switch (page) {
            case PROFILE_LIST: exit.run(); break;
            case PROFILE_DETAIL: game.setPage(TerminalPage.PROFILE_LIST); break;
            case PROFILE_DELETE_CONFIRM: game.setPage(TerminalPage.PROFILE_DETAIL); break;
            case TITLE: game.setPage(TerminalPage.PROFILE_LIST); break;
            case HUB: game.setPage(TerminalPage.TITLE); break;
            case PARTY_OVERVIEW: case GACHA: case SETTINGS: game.setPage(TerminalPage.HUB); break;
            case FORMATION: case INVENTORY: game.setPage(TerminalPage.PARTY_OVERVIEW); break;
            case SLOT_SELECT: case HERO_DETAIL: game.setPage(page == TerminalPage.HERO_DETAIL ? TerminalPage.INVENTORY : TerminalPage.FORMATION); break;
            case SLOT_ACTION: game.setPage(TerminalPage.SLOT_SELECT); break;
            case SLOT_REMOVE_CONFIRM: game.setPage(TerminalPage.SLOT_ACTION); break;
            case HERO_PICK: game.setPage(TerminalPage.SLOT_ACTION); break;
            case INVENTORY_SEARCH: case INVENTORY_SORT: game.setPage(TerminalPage.INVENTORY); break;
            case UPGRADE_CONFIRM: case DISMISS_CONFIRM: game.setPage(TerminalPage.HERO_DETAIL); break;
            case RECRUIT_NAME: game.setPage(TerminalPage.PARTY_OVERVIEW); break;
            case RECRUIT_ROLE: game.setPage(TerminalPage.RECRUIT_NAME); break;
            case RECRUIT_CONFIRM: game.setPage(TerminalPage.RECRUIT_ROLE); break;
            case GACHA_RESULT: case VICTORY: case GAME_OVER: game.returnToHub(); break;
            case HELP: game.setPage(TerminalPage.SETTINGS); break;
            case FEEDBACK: game.dismissFeedback(); break;
            default: break;
        }
        return true;
    }
}
