package engine.handlers;

import engine.GameCanvas;
import engine.GameState;
import engine.InputHandler;
import engine.terminal.TerminalDialogs;
import engine.handlers.click.PartyClickHandler;
import engine.handlers.click.ProfileClickHandler;
import service.GachaService;
import service.PartyManager;
import service.PlayerProfile;
import service.SaveManager;
import service.SaveManager.ProfileSummary;
import service.StageManager;
import view.component.CyberUIEffects;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Point;
import java.util.List;

public class CanvasClickHandler {

    public static GameState handleClick(GameState state, Point m, CanvasButtonManager btn,
                                        InputHandler input, PlayerProfile profile, PartyManager party,
                                        StageManager stage, GachaService gacha, GachaHandler gachaHandler,
                                        List<ProfileSummary> savedProfiles, GameCanvas canvas) {
        if (CyberUIEffects.isTransitioning() || ProfileClickHandler.isDialogActive()) return state;

        switch (state) {
            case PROFILE_SELECT:
                ProfileClickHandler.handleProfileSelectClick(
                        m, btn, profile, party, stage, gacha, savedProfiles,
                        canvas, canvas::refreshProfiles, canvas::spawnCreeps);
                break;

            case TITLE:
                if (btn.btnStart.contains(m)) {
                    CyberUIEffects.startTransition(GameState.LOBBY, "ENTERING COMMAND HUB...");
                } else if (btn.btnQuit.contains(m)) {
                    if (TerminalDialogs.isActive()) TerminalDialogs.exit();
                    else System.exit(0);
                }
                break;

            case LOBBY:
                if (btn.btnBattle.contains(m)) {
                    canvas.requestFocusInWindow();
                    CyberUIEffects.startTransition(GameState.BATTLE, "DEPLOYING SQUAD TO ARENA...");
                } else if (btn.btnGacha.contains(m)) {
                    CyberUIEffects.startTransition(GameState.GACHA, "OPENING STELLAR PORTAL...");
                } else if (btn.btnParty.contains(m)) {
                    CyberUIEffects.startTransition(GameState.PARTY, "LOADING SQUAD FORMATION...");
                } else if (btn.btnSettings.contains(m)) {
                    CyberUIEffects.startTransition(GameState.SETTINGS, "ACCESSING SYSTEM CONFIG...");
                } else if (btn.btnTrainHero.contains(m)) {
                    ProfileClickHandler.handleTrainHero(profile, party, stage, gacha);
                }
                break;

            case GACHA:
                if (btn.btnBack.contains(m)) {
                    CyberUIEffects.startTransition(GameState.LOBBY, "RETURNING TO COMMAND HUB...");
                } else if (btn.btn1x.contains(m)) {
                    gachaHandler.handlePull(1, 160, profile, gacha, party);
                    SaveManager.saveGame(profile, party, stage, gacha);
                } else if (btn.btn10x.contains(m)) {
                    gachaHandler.handlePull(10, 1600, profile, gacha, party);
                    SaveManager.saveGame(profile, party, stage, gacha);
                }
                break;

            case PARTY:
                if (btn.btnBack.contains(m)) {
                    input.setTextInputActive(false);
                    SaveManager.saveGame(profile, party, stage, gacha);
                    CyberUIEffects.startTransition(GameState.LOBBY, "SAVING SQUAD FORMATION...");
                } else {
                    PartyClickHandler.handlePartyScreenClick(m, input, party, profile, stage, gacha, canvas);
                }
                break;

            case SETTINGS:
                handleSettingsClick(m, btn, profile, party, stage, gacha, canvas);
                break;

            case BATTLE:
                if (btn.btnBack.contains(m)) {
                    CyberUIEffects.startTransition(GameState.LOBBY, "RETREATING TO COMMAND HUB...");
                }
                break;

            case VICTORY:
            case GAME_OVER:
                if (btn.btnReturn.contains(m)) {
                    party.reviveAllParty();
                    stage.resetStageEncounter();
                    canvas.spawnCreeps();
                    CyberUIEffects.startTransition(GameState.LOBBY, "RETURNING TO COMMAND HUB...");
                }
                break;

            default:
                break;
        }
        return state;
    }

    private static void handleSettingsClick(Point m, CanvasButtonManager btn,
                                            PlayerProfile profile, PartyManager party,
                                            StageManager stage, GachaService gacha, GameCanvas canvas) {
        if (btn.btnBack.contains(m)) {
            CyberUIEffects.startTransition(GameState.LOBBY, "RETURNING TO COMMAND HUB...");
        } else if (btn.btnToggleVfx.contains(m)) {
            CyberUIEffects.vfxEnabled = !CyberUIEffects.vfxEnabled;
            btn.btnToggleVfx.setText("VFX PARTICLES: " + (CyberUIEffects.vfxEnabled ? "ENABLED" : "DISABLED"));
        } else if (btn.btnSaveGame.contains(m)) {
            SaveManager.saveGame(profile, party, stage, gacha);
            canvas.refreshProfiles();
            if (TerminalDialogs.isActive()) {
                TerminalDialogs.showMessage("Progress tersimpan di saves/" + profile.getPlayerName() + ".save");
                return;
            }
            if (ProfileClickHandler.tryAcquireDialog()) {
                SwingUtilities.invokeLater(() -> {
                    try {
                        JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(canvas),
                                "Progress berhasil disimpan ke saves/" + profile.getPlayerName() + ".save!");
                    } finally {
                        ProfileClickHandler.releaseDialog(canvas);
                    }
                });
            }
        } else if (btn.btnSwitchProfile.contains(m)) {
            SaveManager.saveGame(profile, party, stage, gacha);
            canvas.refreshProfiles();
            CyberUIEffects.startTransition(GameState.PROFILE_SELECT, "SWITCHING COMMANDER PROFILE...");
        } else if (btn.btnResStandard.contains(m)) {
            if (TerminalDialogs.isActive()) TerminalDialogs.showMessage("Ukuran tampilan terminal diatur dari jendela terminal.");
            else DisplayModeHelper.applyDisplayMode(canvas, true);
        } else if (btn.btnResHD.contains(m)) {
            if (TerminalDialogs.isActive()) TerminalDialogs.showMessage("Ukuran tampilan terminal diatur dari jendela terminal.");
            else DisplayModeHelper.applyDisplayMode(canvas, false);
        }
    }
}
