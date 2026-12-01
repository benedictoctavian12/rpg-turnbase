package service.party;

import model.characters.Hero;
import service.PartyManager;

import java.util.List;

public class SquadFormationHelper {

    /**
     * slotIndex 0..4 = Active Party (Vanguard / Attacker)
     * slotIndex 5..9 = Inactive Party (Off-Field Defender / Healer / Support)
     */
    public static void replaceMember(List<Hero> activeParty, List<Hero> inactiveParty,
                                     int slotIndex, Hero newHero) {
        if (newHero == null || activeParty.contains(newHero) || inactiveParty.contains(newHero)) return;

        if (newHero.isVanguardEligible()) {
            int targetIdx = (slotIndex >= 0 && slotIndex < PartyManager.MAX_PARTY_SIZE)
                    ? slotIndex : activeParty.size();
            if (targetIdx < activeParty.size()) {
                Hero old = activeParty.get(targetIdx);
                newHero.setX(old.getX());
                newHero.setY(old.getY());
                activeParty.set(targetIdx, newHero);
            } else if (activeParty.size() < PartyManager.MAX_PARTY_SIZE) {
                activeParty.add(newHero);
            }
        } else {
            int inactSlot = (slotIndex >= 5 && slotIndex < 10)
                    ? (slotIndex - 5) : inactiveParty.size();
            if (inactSlot < inactiveParty.size()) {
                inactiveParty.set(inactSlot, newHero);
            } else if (inactiveParty.size() < PartyManager.MAX_INACTIVE_SIZE) {
                inactiveParty.add(newHero);
            }
        }
    }

    public static void transferPositionAndBuffs(Hero fromHero, Hero toHero) {
        if (fromHero == null || toHero == null) return;
        toHero.setX(fromHero.getX());
        toHero.setY(fromHero.getY());
        if (fromHero.getBonusDefTimer() > 0) {
            toHero.applyDefBuff(fromHero.getBonusDefAmount(), fromHero.getBonusDefTimer());
        }
        if (fromHero.getBonusAtkTimer() > 0) {
            toHero.applyAtkBuff(fromHero.getBonusAtkAmount(), fromHero.getBonusAtkTimer());
        }
    }
}
