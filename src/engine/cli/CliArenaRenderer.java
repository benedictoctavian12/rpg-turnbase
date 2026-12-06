package engine.cli;

import engine.combat.Arena;
import model.characters.Hero;
import model.npc.Enemy;

final class CliArenaRenderer {
    private static final int WIDTH = 64;
    private static final int HEIGHT = 18;

    static void render(CliGameContext game, String message) {
        CliOutput.clear();
        Hero hero = game.party.getActiveHero();
        CliOutput.heading("STAGE " + game.stage.getCurrentStage()
                + (game.stage.isBossActive() ? " — BOSS BATTLE" : " — ARENA"));
        if (hero == null) { System.out.println("Tidak ada Vanguard aktif."); return; }
        showStatus(game, hero);
        char[][] map = createMap();
        showBossTelegraphs(map, game);
        plot(map, hero.getX(), hero.getY(), '@');
        for (Enemy enemy : game.enemies) plot(map, enemy.getX(), enemy.getY(), enemy.isBoss() ? 'B' : 'e');
        for (char[] row : map) System.out.println(row);
        showMessage(game, message);
        System.out.flush();
    }

    private static void showStatus(CliGameContext game, Hero hero) {
        System.out.printf("%s Lv.%d HP %d/%d | ATK %d | Q %d ticks | R %d ticks%n",
                CliOutput.heroLabel(hero), hero.getLevel(), hero.getCurrentHp(), hero.getMaxHp(), hero.getAttack(),
                hero.getSkillCdCurrent(), hero.getUltCdCurrent());
        if (hero.getBonusDefAmount() > 0 || hero.getBonusAtkAmount() > 0)
            System.out.printf("Resonance buffs: +%d ATK | +%d DEF%n", hero.getBonusAtkAmount(), hero.getBonusDefAmount());
        System.out.println("Creep " + game.stage.getCreepsDefeated() + "/" + game.stage.getCreepsRequired()
                + " | Enemies " + game.enemies.size() + " | Gems " + game.profile.getCyberGems()
                + " | Credits " + game.profile.getCredits());
    }

    private static char[][] createMap() {
        char[][] map = new char[HEIGHT][WIDTH];
        for (int y = 0; y < HEIGHT; y++)
            for (int x = 0; x < WIDTH; x++)
                map[y][x] = x == 0 || y == 0 || x == WIDTH - 1 || y == HEIGHT - 1 ? '#' : ' ';
        return map;
    }

    private static void showBossTelegraphs(char[][] map, CliGameContext game) {
        for (Enemy enemy : game.enemies) {
            if (!enemy.isBoss() || !enemy.isCharging()) continue;
            System.out.println("BOSS TELEGRAPH! Zona AoE ditandai titik (charge " + enemy.getChargeTimer() + ")");
            for (int y = 1; y < HEIGHT - 1; y++) {
                for (int x = 1; x < WIDTH - 1; x++) {
                    float worldX = (x - 1) * Arena.WIDTH / (float) (WIDTH - 2);
                    float worldY = (y - 1) * Arena.HEIGHT / (float) (HEIGHT - 2);
                    if (enemy.distanceTo(worldX, worldY) <= enemy.getTelegraphRadius() && map[y][x] == ' ')
                        map[y][x] = '.';
                }
            }
        }
    }

    private static void showMessage(CliGameContext game, String result) {
        if (result != null) {
            System.out.println(result);
            if (game.combat.victoryGems > 0)
                System.out.println("Rewards: +" + game.combat.victoryGems + " Gems, +" + game.combat.victoryCredits + " Credits");
        } else if (game.combat.eventTicks > 0) System.out.println(game.combat.latestEvent);
        else System.out.println("WASD gerak | Q skill | R ultimate | B tantang boss | 1-5 ganti Vanguard | ESC mundur");
    }

    private static void plot(char[][] map, float x, float y, char symbol) {
        int col = clamp(1 + Math.round(x / Arena.WIDTH * (WIDTH - 2)), 1, WIDTH - 2);
        int row = clamp(1 + Math.round(y / Arena.HEIGHT * (HEIGHT - 2)), 1, HEIGHT - 2);
        map[row][col] = symbol;
    }

    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }
}
