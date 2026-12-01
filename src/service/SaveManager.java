package service;

import model.characters.Hero;
import service.save.HeroSaveSerializer;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SaveManager {
    private static final String SAVE_DIR = "saves";

    public static class ProfileSummary {
        private final String name;
        private final int gems;
        private final int credits;
        private final int stage;
        private final int heroCount;

        public ProfileSummary(String name, int gems, int credits, int stage, int heroCount) {
            this.name = name;
            this.gems = gems;
            this.credits = credits;
            this.stage = stage;
            this.heroCount = heroCount;
        }

        public String getName() { return name; }
        public int getGems() { return gems; }
        public int getCredits() { return credits; }
        public int getStage() { return stage; }
        public int getHeroCount() { return heroCount; }
    }

    public static void ensureDirectory() {
        File dir = new File(SAVE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static String sanitizeProfileName(String raw) {
        if (raw == null) return "";
        return raw.replaceAll("[\\\\/:*?\"<>|;]", "").trim();
    }

    public static boolean profileExists(String profileName) {
        ensureDirectory();
        String cleaned = sanitizeProfileName(profileName);
        if (cleaned.isEmpty()) return false;
        File dir = new File(SAVE_DIR);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".save"));
        if (files == null) return false;
        for (File f : files) {
            String base = f.getName().substring(0, f.getName().length() - 5);
            if (base.equalsIgnoreCase(cleaned)) return true;
        }
        return false;
    }

    public static List<String> listSavedProfiles() {
        List<ProfileSummary> summaries = listProfileSummaries();
        List<String> names = new ArrayList<>(summaries.size());
        for (ProfileSummary s : summaries) {
            names.add(s.getName());
        }
        return names;
    }

    public static List<ProfileSummary> listProfileSummaries() {
        ensureDirectory();
        List<ProfileSummary> list = new ArrayList<>();
        File dir = new File(SAVE_DIR);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".save"));
        if (files != null) {
            for (File f : files) {
                String fallbackName = f.getName().substring(0, f.getName().length() - 5);
                ProfileSummary summary = readSummaryFile(f, fallbackName);
                if (summary != null) {
                    list.add(summary);
                }
            }
            list.sort(Comparator.comparing(ProfileSummary::getName, String.CASE_INSENSITIVE_ORDER));
        }
        return list;
    }

    private static ProfileSummary readSummaryFile(File file, String fallbackName) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null || header.isBlank()) {
                return new ProfileSummary(fallbackName, 0, 0, 1, 0);
            }
            String[] h = header.split(";");
            int gems = (h.length > 1) ? Integer.parseInt(h[1].trim()) : 0;
            int credits = (h.length > 2) ? Integer.parseInt(h[2].trim()) : 0;
            int stage = (h.length > 3) ? Integer.parseInt(h[3].trim()) : 1;
            int heroes = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("HERO;")) heroes++;
            }
            return new ProfileSummary(fallbackName, gems, credits, stage, heroes);
        } catch (Exception e) {
            return new ProfileSummary(fallbackName, 0, 0, 1, 0);
        }
    }

    public static boolean saveGame(PlayerProfile profile, PartyManager party, StageManager stage, GachaService gacha) {
        ensureDirectory();
        String safeName = sanitizeProfileName(profile.getPlayerName());
        if (safeName.isEmpty()) return false;

        File file = new File(SAVE_DIR, safeName + ".save");
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            StringBuilder headerSb = new StringBuilder(64);
            headerSb.append(safeName).append(';')
                    .append(profile.getCyberGems()).append(';')
                    .append(profile.getCredits()).append(';')
                    .append(stage.getCurrentStage()).append(';')
                    .append(gacha.getPityCounter());
            writer.write(headerSb.toString());
            writer.newLine();

            List<Hero> owned = profile.getOwnedHeroes();
            for (Hero h : owned) {
                writer.write(HeroSaveSerializer.serializeHero(h));
                writer.newLine();
            }

            // Persist exact Active & Support squad slot indices
            writer.write(buildSquadIndicesLine("SQUAD_ACTIVE", party.getActiveParty(), owned));
            writer.newLine();
            writer.write(buildSquadIndicesLine("SQUAD_INACTIVE", party.getInactiveParty(), owned));
            writer.newLine();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static String buildSquadIndicesLine(String prefix, List<Hero> squad, List<Hero> owned) {
        StringBuilder sb = new StringBuilder(32);
        sb.append(prefix);
        for (Hero h : squad) {
            int idx = owned.indexOf(h);
            if (idx >= 0) {
                sb.append(';').append(idx);
            }
        }
        return sb.toString();
    }

    public static boolean loadGame(String username, PlayerProfile profile, PartyManager party, StageManager stage, GachaService gacha) {
        ensureDirectory();
        String safeName = sanitizeProfileName(username);
        File file = new File(SAVE_DIR, safeName + ".save");
        if (!file.exists()) return false;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null) return false;
            String[] hData = header.split(";");
            if (hData.length < 5) return false;

            profile.setPlayerName(safeName);
            profile.setGems(Integer.parseInt(hData[1].trim()));
            profile.setCredits(Integer.parseInt(hData[2].trim()));
            stage.setCurrentStage(Integer.parseInt(hData[3].trim()));
            gacha.setPityCounter(Integer.parseInt(hData[4].trim()));
            gacha.startNewBatch();

            profile.getOwnedHeroes().clear();
            party.resetForProfileLoad();

            List<Integer> savedActiveIndices = null;
            List<Integer> savedInactiveIndices = null;

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("HERO;")) {
                    Hero h = HeroSaveSerializer.deserializeHero(line);
                    profile.addHero(h);
                } else if (line.startsWith("SQUAD_ACTIVE")) {
                    savedActiveIndices = parseSquadIndices(line);
                } else if (line.startsWith("SQUAD_INACTIVE")) {
                    savedInactiveIndices = parseSquadIndices(line);
                }
            }

            List<Hero> owned = profile.getOwnedHeroes();
            if (savedActiveIndices != null || savedInactiveIndices != null) {
                if (savedActiveIndices != null) {
                    for (int idx : savedActiveIndices) {
                        if (idx >= 0 && idx < owned.size()) party.addHeroToParty(owned.get(idx));
                    }
                }
                if (savedInactiveIndices != null) {
                    for (int idx : savedInactiveIndices) {
                        if (idx >= 0 && idx < owned.size()) party.addHeroToParty(owned.get(idx));
                    }
                }
                if (party.getActiveParty().isEmpty()) {
                    for (Hero h : owned) {
                        if (h.isVanguardEligible() && party.addHeroToParty(h)) break;
                    }
                }
            } else {
                // Backward-compatible auto-fill for legacy .save files
                for (Hero h : owned) {
                    party.addHeroToParty(h);
                }
            }
            party.invalidateInventoryCache();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static List<Integer> parseSquadIndices(String line) {
        String[] parts = line.split(";");
        List<Integer> indices = new ArrayList<>();
        for (int i = 1; i < parts.length; i++) {
            if (!parts[i].isBlank()) {
                indices.add(Integer.parseInt(parts[i].trim()));
            }
        }
        return indices;
    }

    public static boolean renameProfile(String oldName, String newName) {
        ensureDirectory();
        String safeOld = sanitizeProfileName(oldName);
        String safeNew = sanitizeProfileName(newName);
        if (safeOld.isEmpty() || safeNew.isEmpty()) return false;
        if (safeOld.equals(safeNew)) return true;
        if (!safeOld.equalsIgnoreCase(safeNew) && profileExists(safeNew)) return false;

        File oldFile = new File(SAVE_DIR, safeOld + ".save");
        if (!oldFile.exists()) return false;

        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(oldFile), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null) return false;
            String[] hData = header.split(";");
            StringBuilder newHeader = new StringBuilder(64);
            newHeader.append(safeNew);
            for (int i = 1; i < hData.length; i++) {
                newHeader.append(';').append(hData[i]);
            }
            lines.add(newHeader.toString());

            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        File tempFile = new File(SAVE_DIR, safeNew + ".save.tmp");
        File targetFile = new File(SAVE_DIR, safeNew + ".save");
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(tempFile), StandardCharsets.UTF_8))) {
            for (String l : lines) {
                writer.write(l);
                writer.newLine();
            }
        } catch (IOException e) {
            tempFile.delete();
            e.printStackTrace();
            return false;
        }

        if (!oldFile.delete()) {
            tempFile.delete();
            return false;
        }
        return tempFile.renameTo(targetFile);
    }

    public static boolean deleteProfile(String username) {
        ensureDirectory();
        String safeName = sanitizeProfileName(username);
        if (safeName.isEmpty()) return false;
        File file = new File(SAVE_DIR, safeName + ".save");
        return file.exists() && file.delete();
    }
}
