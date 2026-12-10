package service;

import model.characters.Hero;
import service.save.HeroSaveSerializer;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SaveManager {
    private static final String SAVE_DIR = "saves";
    private static final int SAVE_VERSION = 2;
    private static final int MAX_HEROES = 500;
    private static final long MAX_SAVE_BYTES = 2_000_000L;
    private static final int MAX_CURRENCY = 1_000_000_000;
    private static final int MAX_STAGE = 1_000_000;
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

    public static synchronized boolean saveGame(PlayerProfile profile, PartyManager party, StageManager stage, GachaService gacha) {
        String safeName = sanitizeProfileName(profile.getPlayerName());
        Path saveDirectory = new File(SAVE_DIR).toPath().toAbsolutePath().normalize();
        if (safeName.isEmpty()) {
            lastSaveError = "Nama profil kosong atau tidak valid.";
            return false;
        }
        try {
            Files.createDirectories(saveDirectory);
            Path lockPath = saveDirectory.resolve(safeName + ".save.lock");
            try (FileChannel channel = FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 FileLock ignored = channel.lock()) {
                return saveGameLocked(profile, party, stage, gacha);
            }
        } catch (IOException e) {
            lastSaveError = describeSaveError(e, saveDirectory.resolve(safeName + ".save").toString());
            return false;
        }
    }

    private static boolean saveGameLocked(PlayerProfile profile, PartyManager party, StageManager stage, GachaService gacha) {
        String safeName = sanitizeProfileName(profile.getPlayerName());
        if (safeName.isEmpty()) {
            lastSaveError = "Nama profil kosong atau tidak valid.";
            return false;
        }
        if (profile.getOwnedHeroes().size() > MAX_HEROES || stage.getCurrentStage() < 1
                || stage.getCurrentStage() > MAX_STAGE || stage.getCreepsDefeated() < 0
                || stage.getCreepsDefeated() > stage.getCreepsRequired()
                || gacha.getPityCounter() < 0 || gacha.getPityCounter() >= 50
                || profile.getCyberGems() < 0 || profile.getCyberGems() > MAX_CURRENCY
                || profile.getCredits() < 0 || profile.getCredits() > MAX_CURRENCY) {
            lastSaveError = "State game berada di luar batas save yang valid.";
            return false;
        }

        Path saveDirectory = new File(SAVE_DIR).toPath().toAbsolutePath().normalize();
        Path file = saveDirectory.resolve(safeName + ".save");
        Path backup = saveDirectory.resolve(safeName + ".save.bak");
        Path temp = null;
        try {
            Files.createDirectories(saveDirectory);
            temp = Files.createTempFile(saveDirectory, "cc-" + safeName + ".", ".save.tmp");
        } catch (IOException e) {
            lastSaveError = describeSaveError(e, saveDirectory.toAbsolutePath().toString());
            return false;
        }

        try {
            String content = serializeSave(safeName, profile, party, stage, gacha);
            Files.write(temp, content.getBytes(StandardCharsets.UTF_8), StandardOpenOption.WRITE,
                    StandardOpenOption.TRUNCATE_EXISTING);
            parseSave(temp); // Reject invalid output before replacing the last known good file.
            if (Files.exists(file) && isValidSave(file)) Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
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
        } catch (Exception e) {
            try { Files.deleteIfExists(temp); } catch (IOException ignored) { }
            lastSaveError = e instanceof IOException
                    ? describeSaveError((IOException) e, file.toAbsolutePath().toString())
                    : "File: " + file + " - " + e.getMessage();
            e.printStackTrace();
            return false;
        }
    }

    private static String serializeSave(String safeName, PlayerProfile profile, PartyManager party,
                                        StageManager stage, GachaService gacha) {
        List<String> rows = new ArrayList<>();
        rows.add(safeName + ";" + profile.getCyberGems() + ";" + profile.getCredits() + ";"
                + stage.getCurrentStage() + ";" + gacha.getPityCounter() + ";"
                + stage.getCreepsDefeated() + ";" + stage.isBossActive() + ";" + SAVE_VERSION
                + ";" + party.getActiveIndex());
        List<Hero> owned = profile.getOwnedHeroes();
        Set<String> ids = new HashSet<>();
        for (Hero hero : owned) {
            if (hero == null || !ids.add(hero.getId())) throw new IllegalArgumentException("Hero ID duplikat atau kosong.");
            rows.add(HeroSaveSerializer.serializeHero(hero));
        }
        rows.add(buildSquadIndicesLine("SQUAD_ACTIVE", party.getActiveParty(), owned));
        rows.add(buildSquadIndicesLine("SQUAD_INACTIVE", party.getInactiveParty(), owned));
        String payload = String.join("\n", rows) + "\n";
        return payload + "CHECKSUM;" + sha256(payload.getBytes(StandardCharsets.UTF_8)) + "\n";
    }

    private static String sha256(byte[] data) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) hex.append(String.format(java.util.Locale.ROOT, "%02x", b & 0xff));
            return hex.toString();
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is unavailable", impossible);
        }
    }

    private static boolean isValidSave(Path path) {
        try { parseSave(path); return true; }
        catch (Exception ignored) { return false; }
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
            if (h == null || idx < 0) throw new IllegalArgumentException("Squad berisi Hero yang tidak dimiliki.");
            sb.append(';').append(idx);
        }
        return sb.toString();
    }

    public static synchronized boolean loadGame(String username, PlayerProfile profile, PartyManager party, StageManager stage, GachaService gacha) {
        ensureDirectory();
        String safeName = sanitizeProfileName(username);
        if (safeName.isEmpty()) { lastSaveError = "Nama profil kosong atau tidak valid."; return false; }
        Path file = new File(SAVE_DIR, safeName + ".save").toPath();
        Path backup = new File(SAVE_DIR, safeName + ".save.bak").toPath();
        ParsedSave parsed;
        try {
            parsed = parseSave(file);
        } catch (Exception primaryError) {
            try {
                parsed = parseSave(backup);
                try { Files.copy(backup, file, StandardCopyOption.REPLACE_EXISTING); }
                catch (IOException ignored) { }
                System.err.println("Save utama tidak valid; progress dipulihkan dari backup: " + primaryError.getMessage());
            } catch (Exception backupError) {
                lastSaveError = "Save dan backup tidak valid. Save: " + primaryError.getMessage()
                        + "; backup: " + backupError.getMessage();
                return false;
            }
        }

        profile.setPlayerName(safeName);
        profile.setGems(parsed.gems);
        profile.setCredits(parsed.credits);
        profile.getOwnedHeroes().clear();
        for (Hero hero : parsed.heroes) {
            hero.resetSessionState();
            profile.addHero(hero);
        }
        party.loadFormation(parsed.active, parsed.inactive, parsed.activeIndex);
        party.reviveAllParty();
        stage.setCurrentStage(parsed.stage);
        stage.restoreEncounterProgress(parsed.creepsDefeated, parsed.bossActive);
        gacha.setPityCounter(parsed.pity);
        gacha.startNewBatch();
        party.invalidateInventoryCache();
        lastSaveError = "";
        return true;
    }

    private static ParsedSave parseSave(Path path) throws IOException {
        if (!Files.isRegularFile(path)) throw new IOException("File tidak ditemukan: " + path.toAbsolutePath());
        if (Files.size(path) > MAX_SAVE_BYTES) throw new IOException("Ukuran file save melewati batas");
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.isEmpty()) throw new IOException("File save kosong");
        String[] header = lines.get(0).split(";", -1);
        if (header.length < 5) throw new IOException("Header save tidak lengkap");
        int version = header.length >= 8 && String.valueOf(SAVE_VERSION).equals(header[7]) ? SAVE_VERSION : 1;
        if (version == SAVE_VERSION) {
            if (header.length != 9) throw new IOException("Header versi 2 tidak valid");
            verifyChecksum(lines);
        } else if (header.length != 5 && header.length != 7) {
            throw new IOException("Format header save lama tidak dikenal");
        }

        String savedName = sanitizeProfileName(header[0]);
        if (savedName.isEmpty() || !savedName.equals(header[0])) throw new IOException("Nama profil pada save tidak valid");
        int gems = boundedNonNegative(header[1], MAX_CURRENCY, "Gems");
        int credits = boundedNonNegative(header[2], MAX_CURRENCY, "Kredit");
        int savedStage = Integer.parseInt(header[3].trim());
        if (savedStage < 1 || savedStage > MAX_STAGE) throw new IOException("Stage di luar batas valid");
        int pity = boundedNonNegative(header[4], 49, "Pity");
        int creeps = header.length >= 7 ? boundedNonNegative(header[5], 8, "Creep") : 0;
        boolean boss = header.length >= 7 && parseBoolean(header[6], "status Boss");
        if (boss && creeps < 8) throw new IOException("Status Boss aktif sebelum syarat creep terpenuhi");
        int activeIndex = version == SAVE_VERSION ? boundedNonNegative(header[8], PartyManager.MAX_PARTY_SIZE - 1, "Active Vanguard") : 0;

        int end = version == SAVE_VERSION ? lines.size() - 1 : lines.size();
        if (version == SAVE_VERSION && !lines.get(lines.size() - 1).startsWith("CHECKSUM;"))
            throw new IOException("Checksum record hilang");
        List<Hero> heroes = new ArrayList<>();
        Set<String> heroIds = new HashSet<>();
        List<Integer> activeIndices = null, inactiveIndices = null;
        for (int i = 1; i < end; i++) {
            String line = lines.get(i);
            if (line.isEmpty()) throw new IOException("Record kosong pada baris " + (i + 1));
            if (line.startsWith("HERO;")) {
                if (activeIndices != null || inactiveIndices != null) throw new IOException("Record Hero setelah formasi");
                if (heroes.size() >= MAX_HEROES) throw new IOException("Jumlah Hero melewati batas " + MAX_HEROES);
                Hero hero = version == SAVE_VERSION ? HeroSaveSerializer.deserializeHeroV2(line)
                        : HeroSaveSerializer.deserializeHero(line);
                if (!heroIds.add(hero.getId())) {
                    if (version == SAVE_VERSION) throw new IOException("ID Hero duplikat: " + hero.getId());
                    hero = HeroSaveSerializer.reidentify(hero);
                    if (!heroIds.add(hero.getId())) throw new IOException("Tidak dapat memperbaiki ID Hero lama");
                }
                heroes.add(hero);
            } else if (line.startsWith("SQUAD_ACTIVE;" ) || "SQUAD_ACTIVE".equals(line)) {
                if (activeIndices != null) throw new IOException("Duplicate SQUAD_ACTIVE");
                activeIndices = parseSquadIndices(line);
            } else if (line.startsWith("SQUAD_INACTIVE;") || "SQUAD_INACTIVE".equals(line)) {
                if (inactiveIndices != null) throw new IOException("Duplicate SQUAD_INACTIVE");
                inactiveIndices = parseSquadIndices(line);
            } else throw new IOException("Record save tidak dikenal pada baris " + (i + 1));
        }

        List<Hero> active = new ArrayList<>(), inactive = new ArrayList<>();
        if ((activeIndices == null) != (inactiveIndices == null)) throw new IOException("Record formasi tidak lengkap");
        if (activeIndices == null) {
            for (Hero hero : heroes) (hero.isVanguardEligible() && active.size() < PartyManager.MAX_PARTY_SIZE
                    ? active : inactive).add(hero);
        } else {
            Set<Integer> seen = new HashSet<>();
            collectFormation(activeIndices, heroes, active, inactive, seen, version == SAVE_VERSION, true);
            collectFormation(inactiveIndices, heroes, active, inactive, seen, version == SAVE_VERSION, false);
        }
        if (active.isEmpty()) throw new IOException("Save tidak memiliki Vanguard");
        if (activeIndex >= active.size()) throw new IOException("Active Vanguard index di luar formasi");
        return new ParsedSave(gems, credits, savedStage, pity, creeps, boss, activeIndex, heroes, active, inactive);
    }

    private static void verifyChecksum(List<String> lines) throws IOException {
        if (lines.size() < 4) throw new IOException("Save versi 2 terlalu pendek");
        String checksumLine = lines.get(lines.size() - 1);
        String[] parts = checksumLine.split(";", -1);
        if (parts.length != 2 || !"CHECKSUM".equals(parts[0]) || !parts[1].matches("[0-9a-f]{64}"))
            throw new IOException("Checksum record tidak valid");
        String payload = String.join("\n", lines.subList(0, lines.size() - 1)) + "\n";
        String expected = sha256(payload.getBytes(StandardCharsets.UTF_8));
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.US_ASCII), parts[1].getBytes(StandardCharsets.US_ASCII)))
            throw new IOException("Checksum tidak cocok; file save berubah atau rusak");
    }

    private static int boundedNonNegative(String value, int max, String label) throws IOException {
        int parsed;
        try { parsed = Integer.parseInt(value.trim()); }
        catch (NumberFormatException e) { throw new IOException(label + " bukan angka valid", e); }
        if (parsed < 0 || parsed > max) throw new IOException(label + " di luar batas valid");
        return parsed;
    }

    private static boolean parseBoolean(String value, String label) throws IOException {
        if ("true".equalsIgnoreCase(value.trim())) return true;
        if ("false".equalsIgnoreCase(value.trim())) return false;
        throw new IOException("Nilai " + label + " tidak valid");
    }

    private static void collectFormation(List<Integer> indices, List<Hero> owned,
                                         List<Hero> active, List<Hero> inactive, Set<Integer> seen,
                                         boolean strictRole, boolean activeRecord) throws IOException {
        for (int idx : indices) {
            if (idx < 0 || idx >= owned.size()) throw new IOException("Invalid squad hero index: " + idx);
            if (!seen.add(idx)) throw new IOException("Hero index muncul lebih dari sekali: " + idx);
            Hero hero = owned.get(idx);
            if (strictRole && hero.isVanguardEligible() != activeRecord)
                throw new IOException("Role Hero tidak cocok dengan record formasi: " + idx);
            (hero.isVanguardEligible() ? active : inactive).add(hero);
        }
        if (active.size() > PartyManager.MAX_PARTY_SIZE || inactive.size() > PartyManager.MAX_INACTIVE_SIZE)
            throw new IOException("Squad exceeds supported size");
    }

    private static final class ParsedSave {
        final int gems, credits, stage, pity, creepsDefeated, activeIndex;
        final boolean bossActive;
        final List<Hero> heroes, active, inactive;
        ParsedSave(int gems, int credits, int stage, int pity, int creepsDefeated, boolean bossActive,
                   int activeIndex, List<Hero> heroes, List<Hero> active, List<Hero> inactive) {
            this.gems = gems; this.credits = credits; this.stage = stage; this.pity = pity;
            this.creepsDefeated = creepsDefeated; this.bossActive = bossActive; this.activeIndex = activeIndex;
            this.heroes = heroes; this.active = active; this.inactive = inactive;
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
        if (safeOld.equalsIgnoreCase(safeNew)) return true;
        if (!safeOld.equalsIgnoreCase(safeNew) && profileExists(safeNew)) return false;

        File oldFile = new File(SAVE_DIR, safeOld + ".save");
        if (!oldFile.exists()) return false;

        Path oldPath = oldFile.toPath();
        Path targetPath = new File(SAVE_DIR, safeNew + ".save").toPath();
        Path newBackup = new File(SAVE_DIR, safeNew + ".save.bak").toPath();
        Path tempPath = null;
        boolean installed = false;
        try {
            List<String> lines = Files.readAllLines(oldPath, StandardCharsets.UTF_8);
            if (lines.isEmpty()) return false;
            parseSave(oldPath);
            String[] header = lines.get(0).split(";", -1);
            header[0] = safeNew;
            lines.set(0, String.join(";", header));
            String output;
            if (header.length >= 8 && String.valueOf(SAVE_VERSION).equals(header[7])) {
                if (!lines.get(lines.size() - 1).startsWith("CHECKSUM;")) return false;
                lines.remove(lines.size() - 1);
                String payload = String.join("\n", lines) + "\n";
                output = payload + "CHECKSUM;" + sha256(payload.getBytes(StandardCharsets.UTF_8)) + "\n";
            } else output = String.join(System.lineSeparator(), lines) + System.lineSeparator();
            tempPath = Files.createTempFile(new File(SAVE_DIR).toPath(), "cc-" + safeNew + ".", ".rename.tmp");
            Files.write(tempPath, output.getBytes(StandardCharsets.UTF_8), StandardOpenOption.TRUNCATE_EXISTING);
            parseSave(tempPath);
            try { Files.move(tempPath, targetPath, StandardCopyOption.ATOMIC_MOVE); }
            catch (IOException atomicError) { Files.move(tempPath, targetPath); }
            installed = true;
            Files.copy(targetPath, newBackup, StandardCopyOption.REPLACE_EXISTING);
            Files.delete(oldPath);
            try { Files.deleteIfExists(new File(SAVE_DIR, safeOld + ".save.bak").toPath()); }
            catch (IOException ignored) { }
            return true;
        } catch (Exception e) {
            if (tempPath != null) try { Files.deleteIfExists(tempPath); } catch (IOException ignored) { }
            if (installed && Files.exists(oldPath)) {
                try { Files.deleteIfExists(targetPath); } catch (IOException ignored) { }
                try { Files.deleteIfExists(newBackup); } catch (IOException ignored) { }
            }
            lastSaveError = "Gagal mengganti nama profil: " + e.getMessage();
            return false;
        }
    }

    public static boolean deleteProfile(String username) {
        ensureDirectory();
        String safeName = sanitizeProfileName(username);
        if (safeName.isEmpty()) return false;
        Path file = new File(SAVE_DIR, safeName + ".save").toPath();
        Path backup = new File(SAVE_DIR, safeName + ".save.bak").toPath();
        if (!Files.exists(file)) return false;
        try {
            Files.deleteIfExists(backup);
            Files.delete(file);
            return true;
        } catch (IOException e) {
            lastSaveError = "Gagal menghapus profil: " + e.getMessage();
            return false;
        }
    }
}
