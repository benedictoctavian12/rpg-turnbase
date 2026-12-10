package engine.combat;

import model.characters.Hero;
import service.PartyManager;

import java.util.List;

public class SupportResonanceEngine {

    /**
     * Polymorphically triggers off-field Resonance skills across Defender, Healer, and Support
     * subclasses without instanceof checks or downcasting.
     */
    public void updateResonance(PartyManager party, Hero vanguard) {
        if (vanguard == null || !vanguard.isAlive()) return;
        List<Hero> supportSquad = party.getInactiveParty();
        if (supportSquad.isEmpty()) return;

        for (Hero support : supportSquad) {
            if (support != null && support.isAlive()) {
                support.tryTriggerResonance(vanguard);
            }
        }
    }
}
