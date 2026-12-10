package engine.handlers.click;

import engine.InputHandler;
import engine.terminal.TerminalDialogs;
import model.Combatant;
import model.characters.Hero;
import service.GachaService;
import service.PartyManager;
import service.PartyManager.SortCriteria;
import service.PlayerProfile;
import service.SaveManager;
import service.StageManager;
import view.screen.PartyInventoryRenderer;
import view.screen.PartyScreen;
import view.screen.party.PartyInspectorRenderer;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.GridLayout;
import java.awt.Point;
import java.util.List;

/**
 * Handles all interactive clicks on PartyScreen:
 * Search Bar focus/clear, Sorting criteria & direction toggle, Direct Hero Recruit (Create),
 * Squad slot equip/unequip (Update), Hero Level-Up (Update), Hero Rename (Update), and Hero Dismiss (Delete).
 */
public class PartyClickHandler {

    public static void handlePartyScreenClick(Point p, InputHandler input, PartyManager party,
                                              PlayerProfile profile, StageManager stage,
                                              GachaService gacha, JPanel canvas) {
        if (p == null || ProfileClickHandler.isDialogActive()) return;

        // 1. Check Search Bar Focus vs Outside Unfocus
        boolean insideSearch = isInRect(p, PartyInventoryRenderer.SEARCH_X, PartyInventoryRenderer.TOOLBAR_Y,
                PartyInventoryRenderer.SEARCH_W, PartyInventoryRenderer.TOOLBAR_H);
        if (insideSearch) {
            input.setTextInputActive(true);
            return;
        } else if (input.isTextInputActive()) {
            input.setTextInputActive(false);
        }

        // 2. Check Toolbar Controls (Clear, Sort, Asc/Desc, Recruit, Pagination)
        if (p.y >= PartyInventoryRenderer.TOOLBAR_Y && p.y <= PartyInventoryRenderer.TOOLBAR_Y + PartyInventoryRenderer.TOOLBAR_H) {
            if (handleToolbarClick(p, input, party, profile, stage, gacha, canvas)) {
                return;
            }
        }

        // 3. Check Squad Slots (0..4 Active DPS, 5..9 Inactive Support) & [×] Unequip Badges
        for (int i = 0; i < 5; i++) {
            int sx = PartyScreen.SLOT_X_START + i * (PartyScreen.SLOT_W + PartyScreen.SLOT_GAP_X);

            if (isInRect(p, sx, PartyScreen.ACTIVE_ROW_Y, PartyScreen.SLOT_W, PartyScreen.SLOT_H)) {
                if (isInRect(p, sx + PartyScreen.SLOT_W - 32, PartyScreen.ACTIVE_ROW_Y + 6, 24, 22)) {
                    if (party.unequipSlot(i)) {
                        PartyScreen.postNotice("Hero dilepas dari Active DPS Slot [" + (i + 1) + "].");
                        SaveManager.saveGame(profile, party, stage, gacha);
                    } else {
                        PartyScreen.postNotice("Minimal 1 Hero DPS wajib tetap aktif di Squad!");
                    }
                    return;
                }
                PartyScreen.selectedActiveSlot = i;
                if (i < party.getActiveParty().size()) {
                    PartyScreen.selectedHero = party.getActiveParty().get(i);
                }
                return;
            }

            int supSlotIdx = 5 + i;
            if (isInRect(p, sx, PartyScreen.SUPPORT_ROW_Y, PartyScreen.SLOT_W, PartyScreen.SLOT_H)) {
                if (isInRect(p, sx + PartyScreen.SLOT_W - 32, PartyScreen.SUPPORT_ROW_Y + 6, 24, 22)) {
                    if (party.unequipSlot(supSlotIdx)) {
                        PartyScreen.postNotice("Hero dilepas dari Support Slot [S" + (i + 1) + "].");
                        SaveManager.saveGame(profile, party, stage, gacha);
                    }
                    return;
                }
                PartyScreen.selectedActiveSlot = supSlotIdx;
                if (i < party.getInactiveParty().size()) {
                    PartyScreen.selectedHero = party.getInactiveParty().get(i);
                }
                return;
            }
        }

        // 4. Check Inventory Hero Cards Grid (5x2)
        List<Hero> filtered = party.getFilteredAndSortedHeroes(profile.getOwnedHeroes());
        int startIdx = PartyScreen.inventoryPage * 10;
        for (int i = 0; i < 10 && (startIdx + i) < filtered.size(); i++) {
            int col = i % 5;
            int row = i / 5;
            int cx = PartyInventoryRenderer.GRID_START_X + col * (PartyInventoryRenderer.INV_CARD_W + PartyInventoryRenderer.INV_GAP_X);
            int cy = PartyInventoryRenderer.GRID_START_Y + row * (PartyInventoryRenderer.INV_CARD_H + PartyInventoryRenderer.INV_GAP_Y);

            if (isInRect(p, cx, cy, PartyInventoryRenderer.INV_CARD_W, PartyInventoryRenderer.INV_CARD_H)) {
                Hero chosen = filtered.get(startIdx + i);
                PartyScreen.selectedHero = chosen;

                // Clicking the bottom action bar of the card immediately equips the hero
                if (p.y >= cy + 130 && !party.isInAnyParty(chosen)) {
                    equipHeroToMatchingSlot(chosen, party);
                    SaveManager.saveGame(profile, party, stage, gacha);
                }
                return;
            }
        }

        // 5. Check Bottom Inspector Explicit CRUD Action Buttons
        Hero sel = PartyScreen.selectedHero;
        if (sel != null && profile.getOwnedHeroes().contains(sel)) {
            handleInspectorCrudClick(p, sel, party, profile, stage, gacha, canvas);
        }
    }

    private static boolean handleToolbarClick(Point p, InputHandler input, PartyManager party,
                                              PlayerProfile profile, StageManager stage,
                                              GachaService gacha, JPanel canvas) {
        if (isInRect(p, PartyInventoryRenderer.CLEAR_X, PartyInventoryRenderer.TOOLBAR_Y,
                PartyInventoryRenderer.CLEAR_W, PartyInventoryRenderer.TOOLBAR_H)) {
            input.clearTextInput();
            party.clearSearchQuery();
            PartyScreen.inventoryPage = 0;
            PartyScreen.postNotice("Filter pencarian dibersihkan.");
            return true;
        }

        if (isInRect(p, PartyInventoryRenderer.SORT_NAME_X, PartyInventoryRenderer.TOOLBAR_Y,
                PartyInventoryRenderer.SORT_BTN_W, PartyInventoryRenderer.TOOLBAR_H)) {
            applySort(party, SortCriteria.NAME);
            return true;
        }
        if (isInRect(p, PartyInventoryRenderer.SORT_LEVEL_X, PartyInventoryRenderer.TOOLBAR_Y,
                PartyInventoryRenderer.SORT_BTN_W, PartyInventoryRenderer.TOOLBAR_H)) {
            applySort(party, SortCriteria.LEVEL);
            return true;
        }
        if (isInRect(p, PartyInventoryRenderer.SORT_ATK_X, PartyInventoryRenderer.TOOLBAR_Y,
                PartyInventoryRenderer.SORT_BTN_W, PartyInventoryRenderer.TOOLBAR_H)) {
            applySort(party, SortCriteria.ATTACK);
            return true;
        }
        if (isInRect(p, PartyInventoryRenderer.SORT_RARITY_X, PartyInventoryRenderer.TOOLBAR_Y,
                PartyInventoryRenderer.SORT_RARITY_W, PartyInventoryRenderer.TOOLBAR_H)) {
            applySort(party, SortCriteria.RARITY);
            return true;
        }
        if (isInRect(p, PartyInventoryRenderer.SORT_DIR_X, PartyInventoryRenderer.TOOLBAR_Y,
                PartyInventoryRenderer.SORT_DIR_W, PartyInventoryRenderer.TOOLBAR_H)) {
            party.toggleSortDirection();
            PartyScreen.inventoryPage = 0;
            PartyScreen.postNotice("Urutan diubah ke " + (party.isSortAscending() ? "Ascending ▲" : "Descending ▼"));
            return true;
        }

        if (isInRect(p, PartyInventoryRenderer.RECRUIT_X, PartyInventoryRenderer.TOOLBAR_Y,
                PartyInventoryRenderer.RECRUIT_W, PartyInventoryRenderer.TOOLBAR_H)) {
            openRecruitDialog(party, profile, stage, gacha, canvas);
            return true;
        }

        List<Hero> filtered = party.getFilteredAndSortedHeroes(profile.getOwnedHeroes());
        int maxPage = Math.max(0, (filtered.size() - 1) / 10);
        if (isInRect(p, PartyInventoryRenderer.PREV_X, PartyInventoryRenderer.TOOLBAR_Y,
                PartyInventoryRenderer.PAGE_BTN_W, PartyInventoryRenderer.TOOLBAR_H) && PartyScreen.inventoryPage > 0) {
            PartyScreen.inventoryPage--;
            return true;
        }
        if (isInRect(p, PartyInventoryRenderer.NEXT_X, PartyInventoryRenderer.TOOLBAR_Y,
                PartyInventoryRenderer.NEXT_BTN_W, PartyInventoryRenderer.TOOLBAR_H) && PartyScreen.inventoryPage < maxPage) {
            PartyScreen.inventoryPage++;
            return true;
        }
        return false;
    }

    private static void applySort(PartyManager party, SortCriteria criteria) {
        party.setSortCriteria(criteria);
        PartyScreen.inventoryPage = 0;
        PartyScreen.postNotice("Sorted by " + criteria.getLabel()
                + (party.isSortAscending() ? " (Ascending ▲)" : " (Descending ▼)"));
    }

    private static void equipHeroToMatchingSlot(Hero hero, PartyManager party) {
        if (hero.isVanguardEligible() && PartyScreen.selectedActiveSlot >= 5) {
            PartyScreen.selectedActiveSlot = Math.min(4, party.getActiveParty().size());
        } else if (!hero.isVanguardEligible() && PartyScreen.selectedActiveSlot < 5) {
            PartyScreen.selectedActiveSlot = 5 + Math.min(4, party.getInactiveParty().size());
        }
        party.replacePartyMember(PartyScreen.selectedActiveSlot, hero);
        PartyScreen.postNotice("Deployed " + hero.getName() + " ke Squad!");
    }

    private static void handleInspectorCrudClick(Point p, Hero sel, PartyManager party,
                                                 PlayerProfile profile, StageManager stage,
                                                 GachaService gacha, JPanel canvas) {
        // 1. EQUIP / UNEQUIP Button
        if (isInRect(p, PartyInspectorRenderer.BTN_EQUIP_X, PartyInspectorRenderer.BTN_ROW1_Y,
                PartyInspectorRenderer.BTN_COL1_W, PartyInspectorRenderer.BTN_H)) {
            if (party.isInAnyParty(sel)) {
                if (party.unequipHero(sel)) {
                    PartyScreen.postNotice(sel.getName() + " dilepas dari Squad.");
                    SaveManager.saveGame(profile, party, stage, gacha);
                } else {
                    PartyScreen.postNotice("Minimal 1 Hero DPS wajib tetap berada di Active Squad!");
                }
            } else {
                equipHeroToMatchingSlot(sel, party);
                SaveManager.saveGame(profile, party, stage, gacha);
            }
            return;
        }

        // 2. UPGRADE LEVEL (+1 LVL) Button
        if (isInRect(p, PartyInspectorRenderer.BTN_UPGRADE_X, PartyInspectorRenderer.BTN_ROW1_Y,
                PartyInspectorRenderer.BTN_COL2_W, PartyInspectorRenderer.BTN_H)) {
            int cost = sel.getUpgradeCost();
            if (party.upgradeHero(sel, profile)) {
                PartyScreen.postNotice("Level Up! " + sel.getName() + " naik ke Lv." + sel.getLevel() + " (-" + cost + " Cr)");
                SaveManager.saveGame(profile, party, stage, gacha);
            } else {
                PartyScreen.postNotice("Credits tidak cukup! Butuh " + cost + " Credits.");
            }
            return;
        }

        // 3. RENAME HERO Button (Update)
        if (isInRect(p, PartyInspectorRenderer.BTN_RENAME_X, PartyInspectorRenderer.BTN_ROW2_Y,
                PartyInspectorRenderer.BTN_COL1_W, PartyInspectorRenderer.BTN_H)) {
            if (TerminalDialogs.isActive()) {
                String newName = TerminalDialogs.readLine("Nama baru untuk " + sel.getName(), sel.getName());
                if (newName != null && !newName.trim().isEmpty() && party.renameHero(sel, newName.trim())) {
                    PartyScreen.postNotice("Nama Hero diperbarui menjadi: " + sel.getName());
                    SaveManager.saveGame(profile, party, stage, gacha);
                }
                return;
            }
            if (!ProfileClickHandler.tryAcquireDialog()) return;
            SwingUtilities.invokeLater(() -> {
                try {
                    Object res = JOptionPane.showInputDialog(
                            SwingUtilities.getWindowAncestor(canvas),
                            "Masukkan Nickname baru untuk " + sel.getName() + ":",
                            "Rename Hero (Update)",
                            JOptionPane.PLAIN_MESSAGE,
                            null, null, sel.getName());
                    if (res != null) {
                        String newName = Combatant.sanitizeName(res.toString(), "");
                        if (newName.isEmpty()) {
                            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(canvas),
                                    "Nickname Hero tidak boleh kosong!", "Rename Hero", JOptionPane.WARNING_MESSAGE);
                        } else if (party.renameHero(sel, newName)) {
                            PartyScreen.postNotice("Nama Hero diperbarui menjadi: " + sel.getName());
                            SaveManager.saveGame(profile, party, stage, gacha);
                        }
                    }
                } finally {
                    ProfileClickHandler.releaseDialog(canvas);
                }
            });
            return;
        }

        // 4. DISMISS / DELETE HERO Button (Delete with safe validation & confirmation)
        if (isInRect(p, PartyInspectorRenderer.BTN_DISMISS_X, PartyInspectorRenderer.BTN_ROW2_Y,
                PartyInspectorRenderer.BTN_COL2_W, PartyInspectorRenderer.BTN_H)) {
            String blockReason = party.validateDismissHero(sel, profile.getOwnedHeroes());
            if (TerminalDialogs.isActive()) {
                if (blockReason != null) { TerminalDialogs.showMessage(blockReason); return; }
                int refund = sel.getDismissRefund();
                if (TerminalDialogs.confirm("Hapus " + sel.getName() + "? Kompensasi +" + refund + " Credits.")) {
                    String removedName = sel.getName();
                    if (party.dismissHero(sel, profile)) {
                        PartyScreen.selectedHero = party.getActiveHero();
                        PartyScreen.postNotice("Hero '" + removedName + "' dihapus (+" + refund + " Credits).");
                        SaveManager.saveGame(profile, party, stage, gacha);
                    }
                }
                return;
            }
            if (!ProfileClickHandler.tryAcquireDialog()) return;
            SwingUtilities.invokeLater(() -> {
                try {
                    if (blockReason != null) {
                        JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(canvas),
                                blockReason, "Proteksi Squad Aktif", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    int refund = sel.getDismissRefund();
                    int confirm = JOptionPane.showConfirmDialog(
                            SwingUtilities.getWindowAncestor(canvas),
                            "Hapus (Dismiss) Hero '" + sel.getName() + "' [" + sel.getRarity() + " Lv." + sel.getLevel() + "]?\n"
                                    + "Anda akan menerima kompensasi +" + refund + " Credits.",
                            "Konfirmasi Dismiss Hero (Delete)",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);
                    if (confirm == JOptionPane.YES_OPTION) {
                        String removedName = sel.getName();
                        if (party.dismissHero(sel, profile)) {
                            PartyScreen.selectedHero = party.getActiveHero();
                            PartyScreen.postNotice("Hero '" + removedName + "' dihapus (+" + refund + " Credits).");
                            SaveManager.saveGame(profile, party, stage, gacha);
                        }
                    }
                } finally {
                    ProfileClickHandler.releaseDialog(canvas);
                }
            });
        }
    }

    private static void openRecruitDialog(PartyManager party, PlayerProfile profile,
                                          StageManager stage, GachaService gacha, JPanel canvas) {
        if (TerminalDialogs.isActive()) {
            if (profile.getCredits() < GachaService.RECRUIT_CREDIT_COST) {
                TerminalDialogs.showMessage("Credits tidak cukup. Butuh " + GachaService.RECRUIT_CREDIT_COST + ".");
                return;
            }
            String name = TerminalDialogs.readLine("Nickname hero (kosong = default)", "");
            if (name == null) return;
            String role = TerminalDialogs.readLine("Role: Attacker / Defender / Healer / Support", "Attacker");
            if (role == null || !profile.spendCredits(GachaService.RECRUIT_CREDIT_COST)) return;
            Hero created = gacha.recruitMercenary(name, normalizeRole(role));
            profile.addHero(created);
            party.addHeroToParty(created);
            party.invalidateInventoryCache();
            PartyScreen.selectedHero = created;
            PartyScreen.postNotice("Recruited: " + created.getName() + " [" + created.getRarity() + " " + created.getRole() + "]!");
            SaveManager.saveGame(profile, party, stage, gacha);
            return;
        }
        if (!ProfileClickHandler.tryAcquireDialog()) return;
        SwingUtilities.invokeLater(() -> {
            try {
                if (profile.getCredits() < GachaService.RECRUIT_CREDIT_COST) {
                    JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(canvas),
                            "Credits tidak mencukupi untuk Recruit Mercenary! (Butuh "
                                    + GachaService.RECRUIT_CREDIT_COST + " Credits)",
                            "Recruit Hero", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                JTextField nameField = new JTextField(16);
                JComboBox<String> roleBox = new JComboBox<>(new String[]{"Attacker", "Defender", "Healer", "Support"});
                JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
                form.add(new JLabel("Nickname Hero (opsional - kosongkan untuk nama default):"));
                form.add(nameField);
                form.add(new JLabel("Pilih Role / Class Hero:"));
                form.add(roleBox);

                int result = JOptionPane.showConfirmDialog(
                        SwingUtilities.getWindowAncestor(canvas),
                        form,
                        "Recruit New Hero (" + GachaService.RECRUIT_CREDIT_COST + " Credits)",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE);

                if (result == JOptionPane.OK_OPTION && profile.spendCredits(GachaService.RECRUIT_CREDIT_COST)) {
                    String role = (String) roleBox.getSelectedItem();
                    Hero created = gacha.recruitMercenary(nameField.getText(), role);
                    profile.addHero(created);
                    party.addHeroToParty(created);
                    party.invalidateInventoryCache();
                    PartyScreen.selectedHero = created;
                    PartyScreen.postNotice("Recruited: " + created.getName() + " [" + created.getRarity() + " " + created.getRole() + "]!");
                    SaveManager.saveGame(profile, party, stage, gacha);
                }
            } finally {
                ProfileClickHandler.releaseDialog(canvas);
            }
        });
    }

    private static String normalizeRole(String role) {
        String value = role == null ? "" : role.trim().toLowerCase();
        if (value.startsWith("d")) return "Defender";
        if (value.startsWith("h")) return "Healer";
        if (value.startsWith("s")) return "Support";
        return "Attacker";
    }

    private static boolean isInRect(Point p, int x, int y, int w, int h) {
        return p.x >= x && p.x <= x + w && p.y >= y && p.y <= y + h;
    }
}
