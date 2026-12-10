package engine.terminal;

import model.characters.Hero;

import java.util.ArrayList;
import java.util.List;

final class TerminalGachaView {
    private TerminalGachaView() { }

    static void show(TerminalTextFrame frame, TerminalGameSession game) {
        int pity = game.getGacha().getPityCounter();
        StringBuilder meter = new StringBuilder("SSR PITY [");
        for (int i = 0; i < 20; i++) meter.append(i < pity * 20 / 50 ? '#' : '.');
        meter.append("] ").append(pity).append(" / 50");
        List<String> rows = new ArrayList<>();
        rows.add("STELLAR PORTAL  //  SUMMON NEW HEROES");
        rows.add("GEMS " + game.getProfile().getCyberGems() + "    " + meter);
        rows.add("");
        rows.add("[1] SINGLE SUMMON   - 160 GEMS");
        rows.add("[2] TEN SUMMONS    - 1600 GEMS");
        rows.add("");
        if (!game.getGacha().getLastPulledBatch().isEmpty()) {
            rows.add("LATEST DROP");
            for (Hero hero : game.getGacha().getLastPulledBatch())
                rows.add("  " + hero.getRarity() + "  " + hero.getName() + "  /  " + hero.getRole() + " - " + hero.getSubRole());
        } else rows.add("Belum ada summon pada sesi ini.");
        if (!game.getGachaNotice().isEmpty()) rows.add("NOTICE: " + game.getGachaNotice());
        if (!game.getNotice().isEmpty()) rows.add(game.getNotice());
        frame.show("GACHA PORTAL", "Recruit and collect heroes for your squad", rows,
                "1 PULL x1  |  2 PULL x10  |  ESC BACK TO HUB");
    }
}
