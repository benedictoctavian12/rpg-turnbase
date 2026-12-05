package engine.cli;

import model.characters.Hero;
import service.GachaService;
import service.PartyManager;
import service.SaveManager;

import java.util.List;
import java.util.Locale;

final class CliPartyActions {
    private final CliGameContext game;
    private final TerminalInput terminal;

    CliPartyActions(CliGameContext game, TerminalInput terminal) {
        this.game = game;
        this.terminal = terminal;
    }

    void equip(int heroIndex, int slot) {
        List<Hero> heroes = game.profile.getOwnedHeroes();
        if (heroIndex < 0 || heroIndex >= heroes.size() || slot < 0 || slot > 9) {
            CliOutput.notice(terminal, "Nomor hero/slot tidak valid."); return;
        }
        game.party.replacePartyMember(slot, heroes.get(heroIndex)); game.save();
    }

    void upgrade(int index) {
        Hero hero = heroAt(index);
        if (hero == null) return;
        if (game.party.upgradeHero(hero, game.profile)) game.save();
        else CliOutput.notice(terminal, "Credits tidak cukup (butuh " + hero.getUpgradeCost() + ").");
    }

    void rename(int index, String name) {
        Hero hero = heroAt(index);
        if (hero != null && game.party.renameHero(hero, name)) game.save();
    }

    void dismiss(int index) {
        Hero hero = heroAt(index);
        if (hero == null) return;
        String reason = game.party.validateDismissHero(hero, game.profile.getOwnedHeroes());
        if (reason != null) { CliOutput.notice(terminal, reason); return; }
        String prompt = "Hapus " + hero.getName() + " dan terima " + hero.getDismissRefund() + " Credits? ketik yes: ";
        if (terminal.readLine(prompt).equalsIgnoreCase("yes")) {
            game.party.dismissHero(hero, game.profile); game.save();
        }
    }

    void recruit(String role, String name) {
        String normalized = role.substring(0, 1).toUpperCase(Locale.ROOT) + role.substring(1).toLowerCase(Locale.ROOT);
        if (!List.of("Attacker", "Defender", "Healer", "Support").contains(normalized)) {
            CliOutput.notice(terminal, "Role tidak valid."); return;
        }
        if (!game.profile.spendCredits(GachaService.RECRUIT_CREDIT_COST)) {
            CliOutput.notice(terminal, "Recruit membutuhkan 500 Credits."); return;
        }
        Hero hero = game.gacha.recruitMercenary(name.isEmpty() ? null : name, normalized);
        game.profile.addHero(hero); game.party.addHeroToParty(hero); game.party.invalidateInventoryCache(); game.save();
    }

    void sort(String criterion) {
        switch (criterion.toLowerCase(Locale.ROOT)) {
            case "name": game.party.setSortCriteria(PartyManager.SortCriteria.NAME); break;
            case "level": game.party.setSortCriteria(PartyManager.SortCriteria.LEVEL); break;
            case "attack": case "atk": game.party.setSortCriteria(PartyManager.SortCriteria.ATTACK); break;
            case "rarity": game.party.setSortCriteria(PartyManager.SortCriteria.RARITY); break;
            default: CliOutput.notice(terminal, "Sort: name, level, attack, rarity.");
        }
    }

    private Hero heroAt(int index) {
        List<Hero> heroes = game.profile.getOwnedHeroes();
        if (index < 0 || index >= heroes.size()) return null;
        return heroes.get(index);
    }
}
