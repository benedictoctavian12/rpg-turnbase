package engine.handlers.click;

import engine.GameState;
import engine.handlers.CanvasButtonManager;
import engine.terminal.TerminalDialogs;
import model.characters.Attacker;
import model.characters.Hero;
import service.GachaService;
import service.PartyManager;
import service.PlayerProfile;
import service.SaveManager;
import service.SaveManager.ProfileSummary;
import service.StageManager;
import view.component.CyberUIEffects;
import view.screen.PartyScreen;
import view.screen.ProfileSelectScreen;
import view.screen.ProfileSelectScreen.ProfileCardAction;
import view.screen.ProfileSelectScreen.ProfileClickResult;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Point;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class ProfileClickHandler {
    private static final AtomicBoolean DIALOG_ACTIVE = new AtomicBoolean(false);

    public static boolean tryAcquireDialog() {
        return DIALOG_ACTIVE.compareAndSet(false, true);
    }

    public static void releaseDialog(JPanel canvas) {
        DIALOG_ACTIVE.set(false);
        if (canvas != null) {
            canvas.requestFocusInWindow();
        }
    }

    public static boolean isDialogActive() {
        return DIALOG_ACTIVE.get();
    }

    public static void handleProfileSelectClick(Point m, CanvasButtonManager btn,
                                                PlayerProfile profile, PartyManager party,
                                                StageManager stage, GachaService gacha,
                                                List<ProfileSummary> savedProfiles, JPanel canvas,
                                                Runnable onProfilesUpdated, Runnable onProfileLoaded) {
        if (DIALOG_ACTIVE.get()) return;

        ProfileClickResult res = ProfileSelectScreen.resolveClick(m, savedProfiles.size());
        if (res.action == ProfileCardAction.PAGE_PREV) {
            ProfileSelectScreen.profilePage = Math.max(0, ProfileSelectScreen.profilePage - 1);
            return;
        }
        if (res.action == ProfileCardAction.PAGE_NEXT) {
            ProfileSelectScreen.profilePage++;
            return;
        }

        if (res.action == ProfileCardAction.LOAD && res.profileIndex >= 0 && res.profileIndex < savedProfiles.size()) {
            String targetName = savedProfiles.get(res.profileIndex).getName();
            if (SaveManager.loadGame(targetName, profile, party, stage, gacha)) {
                PartyScreen.selectedHero = party.getActiveHero();
                PartyScreen.inventoryPage = 0;
                onProfileLoaded.run();
                CyberUIEffects.startTransition(GameState.TITLE, "LOADING COMMANDER: " + targetName + "...");
            }
            return;
        }

        if (res.action == ProfileCardAction.RENAME && res.profileIndex >= 0 && res.profileIndex < savedProfiles.size()) {
            String oldName = savedProfiles.get(res.profileIndex).getName();
            if (TerminalDialogs.isActive()) {
                String value = TerminalDialogs.readLine("Nama baru untuk Commander '" + oldName + "'", oldName);
                if (value != null) {
                    String cleaned = SaveManager.sanitizeProfileName(value);
                    if (cleaned.isEmpty()) TerminalDialogs.showMessage("Nama profil tidak boleh kosong.");
                    else if (!cleaned.equalsIgnoreCase(oldName) && SaveManager.profileExists(cleaned))
                        TerminalDialogs.showMessage("Profil '" + cleaned + "' sudah digunakan.");
                    else if (SaveManager.renameProfile(oldName, cleaned)) {
                        if (oldName.equalsIgnoreCase(profile.getPlayerName())) profile.setPlayerName(cleaned);
                        onProfilesUpdated.run();
                    }
                }
                return;
            }
            if (!tryAcquireDialog()) return;
            SwingUtilities.invokeLater(() -> {
                try {
                    Object inputVal = JOptionPane.showInputDialog(
                            SwingUtilities.getWindowAncestor(canvas),
                            "Masukkan nama baru untuk Commander '" + oldName + "':",
                            "Rename Commander Profile (Update)",
                            JOptionPane.PLAIN_MESSAGE,
                            null, null, oldName);
                    if (inputVal != null) {
                        String cleaned = SaveManager.sanitizeProfileName(inputVal.toString());
                        if (cleaned.isEmpty()) {
                            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(canvas),
                                    "Nama profil tidak boleh kosong!", "Validasi Profil", JOptionPane.WARNING_MESSAGE);
                        } else if (!cleaned.equalsIgnoreCase(oldName) && SaveManager.profileExists(cleaned)) {
                            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(canvas),
                                    "Profil dengan nama '" + cleaned + "' sudah digunakan!", "Validasi Profil", JOptionPane.WARNING_MESSAGE);
                        } else if (SaveManager.renameProfile(oldName, cleaned)) {
                            if (oldName.equalsIgnoreCase(profile.getPlayerName())) {
                                profile.setPlayerName(cleaned);
                            }
                            onProfilesUpdated.run();
                        }
                    }
                } finally {
                    releaseDialog(canvas);
                }
            });
            return;
        }

        if (res.action == ProfileCardAction.DELETE && res.profileIndex >= 0 && res.profileIndex < savedProfiles.size()) {
            String targetName = savedProfiles.get(res.profileIndex).getName();
            if (TerminalDialogs.isActive()) {
                if (TerminalDialogs.confirm("Hapus profil Commander '" + targetName + "' secara permanen?")) {
                    if (SaveManager.deleteProfile(targetName)) onProfilesUpdated.run();
                }
                return;
            }
            if (!tryAcquireDialog()) return;
            SwingUtilities.invokeLater(() -> {
                try {
                    int confirm = JOptionPane.showConfirmDialog(
                            SwingUtilities.getWindowAncestor(canvas),
                            "Hapus profil Commander '" + targetName + "' secara permanen?",
                            "Delete Commander Profile",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);
                    if (confirm == JOptionPane.YES_OPTION && SaveManager.deleteProfile(targetName)) {
                        onProfilesUpdated.run();
                    }
                } finally {
                    releaseDialog(canvas);
                }
            });
            return;
        }

        if (btn.btnNewProfile.contains(m)) {
            if (TerminalDialogs.isActive()) {
                createTerminalProfile(profile, party, stage, gacha, TerminalDialogs.readLine("Nama Commander baru", ""),
                        onProfilesUpdated, onProfileLoaded);
                return;
            }
            if (!tryAcquireDialog()) return;
            SwingUtilities.invokeLater(() -> {
                try {
                    String rawName = JOptionPane.showInputDialog(
                            SwingUtilities.getWindowAncestor(canvas),
                            "Masukkan Nama Commander Baru:",
                            "Create New Profile",
                            JOptionPane.PLAIN_MESSAGE);
                    if (rawName != null) {
                        String cleanName = SaveManager.sanitizeProfileName(rawName);
                        if (cleanName.isEmpty()) {
                            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(canvas),
                                    "Nama Commander tidak valid / kosong!", "Create Profile", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        if (SaveManager.profileExists(cleanName)) {
                            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(canvas),
                                    "Profil '" + cleanName + "' sudah ada! Pilih nama lain.", "Create Profile", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        profile.setPlayerName(cleanName);
                        profile.setGems(1600);
                        profile.setCredits(2500);
                        profile.getOwnedHeroes().clear();
                        party.resetForProfileLoad();
                        stage.setCurrentStage(1);
                        gacha.setPityCounter(0);
                        gacha.startNewBatch();

                        Attacker starter = new Attacker(
                                "HERO_" + (System.currentTimeMillis() % 10000),
                                "Dawn Blade Dancer", "SR", "Blade Dancer", 1600, 180, 50);
                        profile.addHero(starter);
                        party.addHeroToParty(starter);
                        party.invalidateInventoryCache();
                        PartyScreen.selectedHero = starter;
                        PartyScreen.inventoryPage = 0;

                        SaveManager.saveGame(profile, party, stage, gacha);
                        onProfilesUpdated.run();
                        onProfileLoaded.run();
                        CyberUIEffects.startTransition(GameState.TITLE, "INITIALIZING COMMANDER: " + cleanName + "...");
                    }
                } finally {
                    releaseDialog(canvas);
                }
            });
        } else if (btn.btnQuitProfile.contains(m)) {
            if (TerminalDialogs.isActive()) TerminalDialogs.exit();
            else System.exit(0);
        }
    }

    private static void createTerminalProfile(PlayerProfile profile, PartyManager party, StageManager stage,
                                              GachaService gacha, String rawName,
                                              Runnable onProfilesUpdated, Runnable onProfileLoaded) {
        if (rawName == null) return;
        String cleanName = SaveManager.sanitizeProfileName(rawName);
        if (cleanName.isEmpty()) { TerminalDialogs.showMessage("Nama Commander tidak valid atau kosong."); return; }
        if (SaveManager.profileExists(cleanName)) { TerminalDialogs.showMessage("Profil '" + cleanName + "' sudah ada."); return; }
        profile.setPlayerName(cleanName);
        profile.setGems(1600);
        profile.setCredits(2500);
        profile.getOwnedHeroes().clear();
        party.resetForProfileLoad();
        stage.setCurrentStage(1);
        gacha.setPityCounter(0);
        gacha.startNewBatch();
        Attacker starter = new Attacker("HERO_" + (System.currentTimeMillis() % 10000),
                "Dawn Blade Dancer", "SR", "Blade Dancer", 1600, 180, 50);
        profile.addHero(starter);
        party.addHeroToParty(starter);
        party.invalidateInventoryCache();
        PartyScreen.selectedHero = starter;
        PartyScreen.inventoryPage = 0;
        SaveManager.saveGame(profile, party, stage, gacha);
        onProfilesUpdated.run();
        onProfileLoaded.run();
        CyberUIEffects.startTransition(GameState.TITLE, "INITIALIZING COMMANDER: " + cleanName + "...");
    }

    public static void handleTrainHero(PlayerProfile profile, PartyManager party, StageManager stage, GachaService gacha) {
        Hero leader = party.getActiveHero();
        if (leader == null) {
            if (TerminalDialogs.isActive()) TerminalDialogs.showMessage("Tidak ada Vanguard aktif untuk di-train.");
            return;
        }
        int cost = leader.getUpgradeCost();
        if (party.upgradeHero(leader, profile)) {
            SaveManager.saveGame(profile, party, stage, gacha);
            if (TerminalDialogs.isActive()) {
                TerminalDialogs.showMessage(leader.getName() + " naik ke Lv." + leader.getLevel() + " (-" + cost + " Credits).");
            }
        } else if (TerminalDialogs.isActive()) {
            TerminalDialogs.showMessage("Credits tidak cukup untuk train " + leader.getName()
                    + " (Butuh " + cost + " Credits, tersedia " + profile.getCredits() + ").");
        }
    }
}