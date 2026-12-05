package engine.combat;

import model.characters.Hero;
import service.PartyManager;

import java.util.List;

public class SupportResonanceEngine {

    /**
     * Polymorphically triggers off-field Resonance skills across Defender, Healer, and Support
     * subclasses without instanceof checks or downcasting.
     */
    public String updateResonance(PartyManager party, Hero vanguard) {
        if (vanguard == null || !vanguard.isAlive()) return "";
        List<Hero> supportSquad = party.getInactiveParty();
        if (supportSquad.isEmpty()) return "";

        StringBuilder triggered = new StringBuilder();
        for (Hero support : supportSquad) {
            if (support != null && support.isAlive() && support.tryTriggerResonance(vanguard)) {
                if (triggered.length() > 0) triggered.append(", ");
                triggered.append(support.getSubRole());
            }
        }
        return triggered.toString();
    }
}
