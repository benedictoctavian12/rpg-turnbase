package engine.terminal;

import engine.combat.Arena;
import model.characters.Hero;
import model.npc.Enemy;

import java.util.ArrayList;
import java.util.List;

final class TerminalBattleView {
    private static final int MAP_W = 56, MAP_H = 15;
    private TerminalBattleView() { }

    static void show(TerminalTextFrame frame, TerminalGameSession game) {
        Hero hero = game.getParty().getActiveHero();
        List<String> rows = new ArrayList<>();
        rows.add("STAGE " + game.getStage().getCurrentStage() + "    CREEPS " + game.getStage().getCreepsDefeated()
                + "/" + game.getStage().getCreepsRequired() + (game.getStage().isBossActive() ? "    BOSS ACTIVE" : ""));
        if (hero != null) {
            rows.add("VANGUARD " + hero.getName() + " [" + hero.getSubRole() + "]  HP "
                    + bar(hero.getCurrentHp(), hero.getMaxHp(), 18) + " " + hero.getCurrentHp() + "/" + hero.getMaxHp()
                    + "  ATK " + hero.getAttack() + "  DEF " + hero.getDefense());
            rows.add("SKILL " + cooldown(hero.getSkillCdCurrent()) + "    ULTIMATE " + cooldown(hero.getUltCdCurrent())
                    + "    GEMS " + game.getProfile().getCyberGems());
        }
        rows.addAll(arena(game, hero));
        rows.add("ENEMIES: " + game.getEnemies().size());
        for (Enemy enemy : game.getEnemies()) {
            rows.add("  " + (enemy.isBoss() ? "BOSS" : "CREEP") + "  HP " + enemy.getCurrentHp() + "/" + enemy.getMaxHp()
                    + (enemy.isCharging() ? "  !! TELEGRAPH !!" : ""));
        }
        rows.add("RESONANCE: " + game.getParty().getInactiveParty().size() + " support(s) on-field effect");
        frame.show("BATTLE ARENA", "Real-time combat // terminal map uses @ for Vanguard, E for enemies", rows,
                "WASD MOVE  |  Q SKILL  |  R ULTIMATE  |  B BOSS CHALLENGE  |  1-5 SWITCH  |  ESC RETREAT");
    }

    private static List<String> arena(TerminalGameSession game, Hero hero) {
        char[][] map = new char[MAP_H][MAP_W];
        for (char[] row : map) java.util.Arrays.fill(row, ' ');
        if (hero != null) put(map, hero.getX(), hero.getY(), '@');
        for (Enemy enemy : game.getEnemies()) {
            char token = enemy.isBoss() ? 'B' : 'E';
            if (enemy.isCharging()) ring(map, enemy.getX(), enemy.getY());
            put(map, enemy.getX(), enemy.getY(), token);
        }
        List<String> rows = new ArrayList<>();
        rows.add("+" + "-".repeat(MAP_W) + "+");
        for (char[] row : map) rows.add("|" + new String(row) + "|");
        rows.add("+" + "-".repeat(MAP_W) + "+");
        return rows;
    }

    private static void ring(char[][] map, float x, float y) {
        int cx = (int) (x * (MAP_W - 1) / Arena.WIDTH), cy = (int) (y * (MAP_H - 1) / Arena.HEIGHT);
        for (int dy = -2; dy <= 2; dy++) for (int dx = -4; dx <= 4; dx++) {
            if (dx * dx + dy * dy >= 10 && dx * dx + dy * dy <= 18) set(map, cx + dx, cy + dy, 'o');
        }
    }

    private static void put(char[][] map, float x, float y, char token) {
        set(map, (int) (x * (MAP_W - 1) / Arena.WIDTH), (int) (y * (MAP_H - 1) / Arena.HEIGHT), token);
    }

    private static void set(char[][] map, int x, int y, char token) {
        if (x >= 0 && x < MAP_W && y >= 0 && y < MAP_H) map[y][x] = token;
    }

    private static String bar(int current, int max, int width) {
        int fill = max <= 0 ? 0 : Math.max(0, Math.min(width, current * width / max));
        return "[" + "#".repeat(fill) + ".".repeat(width - fill) + "]";
    }

    private static String cooldown(int ticks) { return ticks <= 0 ? "READY" : (ticks / 60 + 1) + "s"; }
}
