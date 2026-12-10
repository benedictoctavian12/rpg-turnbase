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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SaveManager {
    private static final String SAVE_DIR = "saves";
    private static volatile String lastSaveError = "";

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
        String safeName = sanitizeProfileName(profile.getPlayerName());
        if (safeName.isEmpty()) {
            lastSaveError = "Nama profil kosong atau tidak valid.";
            return false;
        }

        Path saveDirectory = new File(SAVE_DIR).toPath();
        Path file = saveDirectory.resolve(safeName + ".save");
        Path temp = null;
        try {
            Files.createDirectories(saveDirectory);
            temp = Files.createTempFile(saveDirectory, safeName + ".", ".save.tmp");
        } catch (IOException e) {
            lastSaveError = describeSaveError(e, saveDirectory.toAbsolutePath().toString());
            return false;
        }

        try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8,
                StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
            StringBuilder headerSb = new StringBuilder(64);
            headerSb.append(safeName).append(';')
                    .append(profile.getCyberGems()).append(';')
                    .append(profile.getCredits()).append(';')
                    .append(stage.getCurrentStage()).append(';')
                    .append(gacha.getPityCounter()).append(';')
                    .append(stage.getCreepsDefeated()).append(';')
                    .append(stage.isBossActive());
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
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicMoveError) {
                try {
                    Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException replacementError) {
                    replacementError.addSuppressed(atomicMoveError);
                    throw replacementError;
                }
            }
            lastSaveError = "";
            return true;
        } catch (IOException e) {
            try { Files.deleteIfExists(temp); } catch (IOException ignored) { }
            lastSaveError = describeSaveError(e, file.toAbsolutePath().toString());
            e.printStackTrace();
            return false;
        }
    }

    public static String getLastSaveError() { return lastSaveError; }

    private static String describeSaveError(IOException error, String target) {
        String detail = error.getMessage();
        return "File: " + target + (detail == null || detail.isBlank() ? " (" + error.getClass().getSimpleName() + ")" : " - " + detail);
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
            int gems = parseNonNegative(hData[1]);
            int credits = parseNonNegative(hData[2]);
            int savedStage = Math.max(1, Integer.parseInt(hData[3].trim()));
            int pity = parseNonNegative(hData[4]);
            int savedCreepsDefeated = hData.length > 5 ? parseNonNegative(hData[5]) : 0;
            boolean savedBossActive = hData.length > 6 && Boolean.parseBoolean(hData[6].trim());
            if (hData.length > 6 && !"true".equalsIgnoreCase(hData[6].trim())
                    && !"false".equalsIgnoreCase(hData[6].trim()))
                throw new IllegalArgumentException("Invalid saved boss state");
            List<Hero> loadedHeroes = new ArrayList<>();
            List<Integer> savedActiveIndices = null;
            List<Integer> savedInactiveIndices = null;

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("HERO;")) {
                    Hero h = HeroSaveSerializer.deserializeHero(line);
                    loadedHeroes.add(h);
                } else if (line.startsWith("SQUAD_ACTIVE")) {
                    if (savedActiveIndices != null) throw new IllegalArgumentException("Duplicate SQUAD_ACTIVE");
                    savedActiveIndices = parseSquadIndices(line);
                } else if (line.startsWith("SQUAD_INACTIVE")) {
                    if (savedInactiveIndices != null) throw new IllegalArgumentException("Duplicate SQUAD_INACTIVE");
                    savedInactiveIndices = parseSquadIndices(line);
                }
            }
            List<Hero> active = new ArrayList<>(), inactive = new ArrayList<>();
            java.util.Set<Integer> seenIndices = new java.util.HashSet<>();
            List<Hero> owned = loadedHeroes;
            if (savedActiveIndices != null || savedInactiveIndices != null) {
                collectFormation(savedActiveIndices, owned, active, inactive, seenIndices);
                collectFormation(savedInactiveIndices, owned, active, inactive, seenIndices);
                if (active.isEmpty()) for (Hero hero : owned) if (hero.isVanguardEligible()) { active.add(hero); break; }
            } else {
                // Backward-compatible auto-fill for legacy .save files
                for (Hero hero : owned) (hero.isVanguardEligible() && active.size() < PartyManager.MAX_PARTY_SIZE
                        ? active : inactive).add(hero);
            }

            // Commit only after every record and formation index has parsed successfully.
            profile.setPlayerName(safeName);
            profile.setGems(gems);
            profile.setCredits(credits);
            profile.getOwnedHeroes().clear();
            for (Hero hero : loadedHeroes) profile.addHero(hero);
            party.loadFormation(active, inactive);
            stage.setCurrentStage(savedStage);
            stage.restoreEncounterProgress(savedCreepsDefeated, savedBossActive);
            gacha.setPityCounter(pity);
            gacha.startNewBatch();
            party.invalidateInventoryCache();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static int parseNonNegative(String value) {
        int parsed = Integer.parseInt(value.trim());
        if (parsed < 0) throw new IllegalArgumentException("Negative save value");
        return parsed;
    }

    private static void collectFormation(List<Integer> indices, List<Hero> owned,
                                         List<Hero> active, List<Hero> inactive,
                                         java.util.Set<Integer> seenIndices) {
        if (indices == null) return;
        for (int idx : indices) {
            if (idx < 0 || idx >= owned.size()) throw new IllegalArgumentException("Invalid squad hero index: " + idx);
            if (!seenIndices.add(idx)) continue;
            Hero hero = owned.get(idx);
            // Classify by role so older malformed squad lines cannot deploy support units as vanguards.
            (hero.isVanguardEligible() ? active : inactive).add(hero);
        }
        if (active.size() > PartyManager.MAX_PARTY_SIZE || inactive.size() > PartyManager.MAX_INACTIVE_SIZE)
            throw new IllegalArgumentException("Squad exceeds supported size");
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

        try {
            Files.move(tempFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            try { Files.deleteIfExists(tempFile.toPath()); } catch (IOException ignored) { }
            return false;
        }
    }

    public static boolean deleteProfile(String username) {
        ensureDirectory();
        String safeName = sanitizeProfileName(username);
        if (safeName.isEmpty()) return false;
        File file = new File(SAVE_DIR, safeName + ".save");
        return file.exists() && file.delete();
    }
}
