package view.screen.party;

import model.characters.Hero;
import service.PartyManager;
import service.PlayerProfile;
import view.component.CyberUIEffects;
import view.component.SpriteRenderer;
import view.component.UITheme;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

public class PartyInspectorRenderer {
    public static final int INSP_X = 60;
    public static final int INSP_Y = 820;
    public static final int INSP_W = 1800;
    public static final int INSP_H = 236;

    public static final int BTN_EQUIP_X   = 1030;
    public static final int BTN_UPGRADE_X = 1435;
    public static final int BTN_RENAME_X  = 1030;
    public static final int BTN_DISMISS_X = 1435;

    public static final int BTN_ROW1_Y = 852;
    public static final int BTN_ROW2_Y = 944;
    public static final int BTN_COL1_W = 390;
    public static final int BTN_COL2_W = 405;
    public static final int BTN_H      = 74;

    private static final Color BTN_RENAME_COL  = new Color(36, 114, 168);
    private static final Color BTN_UPGRADE_COL = new Color(211, 130, 12);
    private static final Color BTN_UNEQUIP_COL = new Color(115, 80, 45);
    private static final Color PEDESTAL_GLOW   = new Color(18, 52, 74);

    public static void renderInspector(Graphics2D g2, Hero hero, PartyManager party,
                                       PlayerProfile profile, int selectedSlot) {
        Color border = (hero != null) ? SpriteRenderer.getRarityColor(hero.getRarity()) : UITheme.CYAN_BORDER;
        CyberUIEffects.drawGlassCard(g2, INSP_X, INSP_Y, INSP_W, INSP_H, border, hero != null);

        if (hero == null) {
            g2.setColor(UITheme.TEXT_SECONDARY);
            g2.setFont(UITheme.FONT_ITALIC_22);
            String msg = "Klik kartu Hero pada Inventory di atas untuk melihat detail lengkap & aksi CRUD.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, INSP_X + (INSP_W - fm.stringWidth(msg)) / 2, INSP_Y + 125);
            return;
        }

        // 1. Left Hero Avatar Showcase
        g2.setColor(PEDESTAL_GLOW);
        g2.fillOval(INSP_X + 35, INSP_Y + 172, 130, 28);
        SpriteRenderer.drawHero(g2, hero, INSP_X + 100, INSP_Y + 135, 2.25f);

        // 2. Detailed Stats Readout (Explicit READ)
        int infoX = INSP_X + 195;
        Color rarCol = SpriteRenderer.getRarityColor(hero.getRarity());
        g2.setColor(rarCol);
        g2.setFont(UITheme.FONT_BOLD_16);
        g2.drawString("★ " + hero.getRarity() + "  •  " + hero.getRole().toUpperCase()
                + " (" + hero.getSubRole() + ")  •  ID: " + hero.getId(), infoX, INSP_Y + 40);

        g2.setColor(Color.WHITE);
        g2.setFont(UITheme.FONT_HEADER_SM);
        g2.drawString(hero.getName(), infoX, INSP_Y + 74);

        int slotIdx = party.getHeroSlotIndex(hero);
        String deployStatus = (slotIdx >= 0 && slotIdx < 5)
                ? ("DEPLOYED: ACTIVE DPS SLOT [" + (slotIdx + 1) + "]")
                : (slotIdx >= 5 ? ("DEPLOYED: AUTO-SUPPORT [S" + (slotIdx - 4) + "]") : "STATUS: STANDBY IN INVENTORY");
        g2.setColor(slotIdx >= 0 ? UITheme.EMERALD_SOFT : UITheme.GOLD_SOFT);
        g2.setFont(UITheme.FONT_BOLD_14);
        g2.drawString(deployStatus, infoX, INSP_Y + 100);

        int spdTenths = Math.round(hero.getSpeed() * 10f);
        g2.setColor(UITheme.TEXT_SECONDARY);
        g2.setFont(UITheme.FONT_BOLD_16);
        String statLine1 = "Level " + hero.getLevel() + " (EXP " + hero.getCurrentExp() + "/" + hero.getExpToNextLevel() + ")"
                + "   |   Max HP: " + hero.getMaxHp()
                + "   |   ATK: " + hero.getAttack()
                + "   |   DEF: " + hero.getDefense()
                + "   |   SPD: " + (spdTenths / 10) + "." + (spdTenths % 10);
        g2.drawString(statLine1, infoX, INSP_Y + 134);

        g2.setColor(UITheme.CYAN_NEON);
        g2.setFont(UITheme.FONT_PLAIN_15);
        g2.drawString("Skill: " + hero.getSkillDescription(), infoX, INSP_Y + 164);

        g2.setColor(UITheme.TEXT_MUTED);
        g2.setFont(UITheme.FONT_ITALIC_13);
        g2.drawString("CRUD Controls: Gunakan tombol di kanan untuk Update (Equip/Level-Up/Rename) atau Delete (Dismiss Hero).",
                infoX, INSP_Y + 202);

        g2.setColor(UITheme.CYAN_LINE);
        g2.drawLine(1008, INSP_Y + 20, 1008, INSP_Y + INSP_H - 20);

        // 3. Explicit CRUD Action Buttons
        boolean inSquad = slotIdx >= 0;
        boolean canUnequip = inSquad && (slotIdx >= 5 || party.getActiveParty().size() > 1);
        String equipTitle;
        String equipSub;
        Color equipBg;

        if (inSquad) {
            equipTitle = canUnequip ? "UNEQUIP FROM SQUAD" : "ACTIVE VANGUARD LOCKED";
            equipSub = canUnequip ? "Lepas dari slot formasi aktif" : "Minimal 1 DPS wajib aktif";
            equipBg = canUnequip ? BTN_UNEQUIP_COL : UITheme.BTN_DISABLED;
        } else {
            String target = hero.isVanguardEligible()
                    ? ("DPS SLOT [" + ((selectedSlot < 5 ? selectedSlot : 0) + 1) + "]")
                    : ("SUPPORT [S" + ((selectedSlot >= 5 ? selectedSlot - 5 : 0) + 1) + "]");
            equipTitle = "EQUIP TO " + target;
            equipSub = "Update Formasi Squad";
            equipBg = UITheme.EMERALD_DARK;
        }
        drawActionBtn(g2, BTN_EQUIP_X, BTN_ROW1_Y, BTN_COL1_W, BTN_H, equipTitle, equipSub, equipBg);

        int upgCost = hero.getUpgradeCost();
        boolean canAfford = profile.getCredits() >= upgCost;
        drawActionBtn(g2, BTN_UPGRADE_X, BTN_ROW1_Y, BTN_COL2_W, BTN_H,
                "▲ LEVEL UP (+1 LVL)",
                "Cost: " + upgCost + " Credits (+250 HP, +40 ATK, +15 DEF)",
                canAfford ? BTN_UPGRADE_COL : UITheme.BTN_DISABLED);

        drawActionBtn(g2, BTN_RENAME_X, BTN_ROW2_Y, BTN_COL1_W, BTN_H,
                "✎ RENAME NICKNAME",
                "Ubah nama panggilan Hero (Update)",
                BTN_RENAME_COL);

        boolean canDismiss = party.validateDismissHero(hero, profile.getOwnedHeroes()) == null;
        drawActionBtn(g2, BTN_DISMISS_X, BTN_ROW2_Y, BTN_COL2_W, BTN_H,
                "🗑 DISMISS / DELETE HERO",
                canDismiss ? ("Hapus Hero & Refund +" + hero.getDismissRefund() + " Credits") : "Protected (Hero Vanguard Terakhir)",
                canDismiss ? UITheme.CRIMSON_DARK : UITheme.BTN_DISABLED);
    }

    private static void drawActionBtn(Graphics2D g2, int x, int y, int w, int h, String title, String sub, Color bg) {
        g2.setColor(bg);
        g2.fillRect(x, y, w, h);
        g2.setColor(UITheme.CYAN_LINE);
        g2.drawRect(x, y, w, h);

        g2.setColor(Color.WHITE);
        g2.setFont(UITheme.FONT_BOLD_16);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(title, x + (w - fm.stringWidth(title)) / 2, y + 32);

        g2.setColor(UITheme.TEXT_SECONDARY);
        g2.setFont(UITheme.FONT_PLAIN_12);
        fm = g2.getFontMetrics();
        g2.drawString(sub, x + (w - fm.stringWidth(sub)) / 2, y + 56);
    }
}
