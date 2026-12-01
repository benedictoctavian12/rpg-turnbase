package engine.canvas;

import model.characters.Hero;
import service.PartyManager;
import view.component.DamageText;
import view.component.VFXEffect;

import java.util.List;

public class SupportResonanceEngine {

    /**
     * Polymorphically triggers off-field Resonance skills across Defender, Healer, and Support
     * subclasses without instanceof checks or downcasting.
     */
    public void updateResonance(PartyManager party, Hero vanguard, List<VFXEffect> vfxList, List<DamageText> damageTexts) {
        if (vanguard == null || !vanguard.isAlive()) return;
        List<Hero> supportSquad = party.getInactiveParty();
        if (supportSquad.isEmpty()) return;

        for (Hero support : supportSquad) {
            if (support != null && support.isAlive()) {
                support.tryTriggerResonance(vanguard, vfxList, damageTexts);
            }
        }
    }
}
