package view.screen;

import engine.GameState;
import view.component.CyberUIEffects;
import view.component.UIButton;
import view.component.cyber.StaticScreenCache;

import java.awt.Graphics2D;

public class SettingsScreen {

    public static void render(Graphics2D g2, UIButton btnBack, UIButton btnRes1, UIButton btnRes2,
                              UIButton btnVfx, UIButton btnSave, UIButton btnSwitchProfile) {
        // Static card, title, subtitle, divider, and footer pre-rendered once in StaticScreenCache
        StaticScreenCache.drawStaticScreen(g2, GameState.SETTINGS, CyberUIEffects.vfxEnabled);

        if (btnBack != null) btnBack.draw(g2);
        if (btnRes1 != null) btnRes1.draw(g2);
        if (btnRes2 != null) btnRes2.draw(g2);
        if (btnVfx != null) btnVfx.draw(g2);
        if (btnSave != null) btnSave.draw(g2);
        if (btnSwitchProfile != null) btnSwitchProfile.draw(g2);
    }
}
