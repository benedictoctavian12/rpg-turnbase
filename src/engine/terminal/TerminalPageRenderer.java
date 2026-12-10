package engine.terminal;

import engine.combat.Arena;
import model.characters.Hero;
import model.npc.Enemy;
import service.PartyManager;
import service.SaveManager.ProfileSummary;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Builds each screen with the shared vertical information and action layout. */
final class TerminalPageRenderer {
    static final int PAGE_SIZE = 5;
    private final TerminalTextFrame frame;
    private final NumberFormat number = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"));
    private TerminalGameSession currentGame;

    TerminalPageRenderer(boolean ansi) { frame = new TerminalTextFrame(ansi); }

    void render(TerminalGameSession game) {
        currentGame = game;
        frame.setColorAccents(game.isColorAccents());
        switch (game.getPage()) {
            case PROFILE_LIST: profileList(game); break;
            case PROFILE_DETAIL: profileDetail(game); break;
            case PROFILE_DELETE_CONFIRM: profileDelete(game); break;
            case TITLE: title(game); break;
            case HUB: hub(game); break;
            case PARTY_OVERVIEW: partyOverview(game); break;
            case FORMATION: formation(game); break;
            case SLOT_SELECT: slotSelect(game); break;
            case SLOT_ACTION: slotAction(game); break;
            case SLOT_REMOVE_CONFIRM: slotRemoveConfirm(game); break;
            case HERO_PICK: heroPick(game); break;
            case INVENTORY: inventory(game); break;
            case INVENTORY_SEARCH: inventorySearch(game); break;
            case INVENTORY_SORT: inventorySort(game); break;
            case HERO_DETAIL: heroDetail(game); break;
            case UPGRADE_CONFIRM: upgradeConfirm(game); break;
            case DISMISS_CONFIRM: dismissConfirm(game); break;
            case RECRUIT_NAME: recruitName(game); break;
            case RECRUIT_ROLE: recruitRole(game); break;
            case RECRUIT_CONFIRM: recruitConfirm(game); break;
            case GACHA: gacha(game); break;
            case GACHA_RESULT: gachaResult(game); break;
            case SETTINGS: settings(game); break;
            case HELP: help(game); break;
            case BATTLE: battle(game); break;
            case VICTORY: victory(game); break;
            case GAME_OVER: gameOver(game); break;
            case FEEDBACK: feedback(game); break;
            default: page("CYBER-CHRONO", "Menyiapkan sesi permainan.", List.of(), List.of(), "Masukkan pilihan:", false);
        }
    }

    private void profileList(TerminalGameSession game) {
        List<ProfileSummary> profiles = game.getSavedProfiles();
        int profilesPerPage = 2;
        int pages = Math.max(1, (profiles.size() + profilesPerPage - 1) / profilesPerPage);
        int page = Math.min(game.getProfilePage(), pages - 1); game.setProfilePage(page);
        int start = page * profilesPerPage;
        List<String> info = new ArrayList<>();
        info.add("Halaman " + (page + 1) + " dari " + pages);
        info.add("Jumlah profil tersimpan: " + profiles.size());
        info.add("## PROFIL TERSIMPAN");
        if (profiles.isEmpty()) info.add("Belum ada profil. Pilih Buat profil baru untuk memulai.");
        for (int i = start; i < Math.min(start + profilesPerPage, profiles.size()); i++) {
            ProfileSummary p = profiles.get(i);
            info.add("PROFIL " + (i - start + 1) + "  -  " + p.getName());
            info.add("Stage " + p.getStage() + " - Hero " + p.getHeroCount());
            info.add("Gem " + money(p.getGems()) + " - Kredit " + money(p.getCredits()));
            info.add("");
        }
        List<TerminalTextFrame.Action> actions = new ArrayList<>();
        int shown = Math.min(profilesPerPage, profiles.size() - start);
        if (shown > 0) actions.add(a("1-" + shown, "Pilih profil", "Buka detail Commander yang dipilih."));
        actions.add(a("4", "Buat profil baru", "Buat Commander dan Hero awal."));
        if (profiles.size() > profilesPerPage) actions.add(a("5", page > 0 ? "Halaman sebelumnya" : "Halaman berikutnya", "Lihat profil lainnya."));
        actions.add(a("0", "Keluar", "Tutup permainan."));
        page("PROFIL PERMAINAN", "Pilih data permainan yang ingin digunakan.", info, actions, "Masukkan pilihan:", false);
    }

    private void profileDetail(TerminalGameSession game) {
        ProfileSummary p = game.getSelectedProfile();
        if (p == null) { game.setPage(TerminalPage.PROFILE_LIST); return; }
        page("DETAIL PROFIL", "Periksa Commander sebelum melanjutkan permainan.", Arrays.asList(
                        "## COMMANDER", p.getName(), "## PROGRESS", "Stage terakhir: " + p.getStage(),
                        "Jumlah Hero: " + p.getHeroCount(), "## SALDO", "Gem: " + money(p.getGems()),
                        "Kredit: " + money(p.getCredits())), TerminalTextFrame.actions(
                        a("1", "Lanjutkan permainan", "Muat data Commander ini."),
                        a("2", "Ganti nama profil", "Ubah nama file profil."),
                        a("3", "Hapus profil", "Buka konfirmasi sebelum menghapus data."),
                        a("0", "Kembali ke daftar profil", "Pilih Commander lain.")), "Masukkan pilihan:", false);
    }

    private void profileDelete(TerminalGameSession game) {
        ProfileSummary p = game.getSelectedProfile();
        page("KONFIRMASI HAPUS PROFIL", "Profil hanya dihapus setelah kamu mengonfirmasi tindakan ini.",
                p == null ? List.of() : List.of("Commander", p.getName(), "Data yang terhapus", "File save dan semua progress profil."),
                TerminalTextFrame.actions(a("1", "Ya, hapus profil", "Tindakan ini tidak dapat dibatalkan."),
                        a("2", "Tidak, batalkan", "Kembali ke detail profil."), a("0", "Kembali", "Batalkan penghapusan.")),
                "Masukkan pilihan:", true);
    }

    private void title(TerminalGameSession game) {
        page("CYBER-CHRONO", "VANGUARD ARENA\nDunia ini membutuhkan Vanguard untuk menghadapi ancaman yang terus berkembang.",
                List.of("Commander aktif", game.getProfile().getPlayerName()), TerminalTextFrame.actions(
                        a("1", "Mulai permainan", "Masuk ke Command Hub."),
                        a("2", "Ganti Commander", "Pilih profil permainan lain."),
                        a("3", "Keluar", "Tutup permainan."), a("0", "Kembali ke profil", "Pilih Commander lain.")),
                "Masukkan pilihan:", false);
    }

    private void hub(TerminalGameSession game) {
        page("COMMAND HUB", "Selamat datang, Commander " + game.getProfile().getPlayerName() + ".",
                List.of("## PROGRESS PERMAINAN", "Stage saat ini: " + game.getStage().getCurrentStage(),
                        "Cyber Gems: " + money(game.getProfile().getCyberGems()),
                        "Kredit: " + money(game.getProfile().getCredits())), TerminalTextFrame.actions(
                        a("1", "Mulai Battle", "Masuk arena dan hadapi musuh."),
                        a("2", "Kelola Party", "Atur formasi dan Hero milikmu."),
                        a("3", "Summon Hero", "Gunakan Gems untuk mendapatkan Hero."),
                        a("4", "Pengaturan", "Atur tampilan dan penyimpanan."),
                        a("5", "Simpan permainan", "Simpan progress Commander saat ini."),
                        a("6", "Ganti profil", "Simpan progress lalu pilih Commander lain."),
                        a("0", "Keluar", "Tutup permainan.")), "Masukkan pilihan:", false);
    }

    private void partyOverview(TerminalGameSession game) {
        PartyManager party = game.getParty();
        page("KELOLA PARTY", "Kelola susunan Hero dan siapkan tim sebelum memasuki pertempuran.",
                List.of("## RINGKASAN PARTY", "Vanguard terpasang: " + party.getActiveParty().size() + " / 5",
                        "Support terpasang: " + party.getInactiveParty().size() + " / 5",
                        "Total Hero dimiliki: " + game.getProfile().getOwnedHeroes().size()), TerminalTextFrame.actions(
                        a("1", "Lihat Formasi", "Atur slot Vanguard dan Support."),
                        a("2", "Lihat Inventory Hero", "Cari Hero dan buka detailnya."),
                        a("3", "Rekrut Mercenary", "Rekrut Hero dengan biaya 500 Kredit."),
                        a("0", "Kembali ke Hub", "Kembali ke menu utama.")), "Masukkan pilihan:", false);
    }

    private void formation(TerminalGameSession game) {
        List<String> info = new ArrayList<>();
        info.add("Susunan ringkas. Pilih kelompok, lalu slot tertentu untuk mengganti Hero.");
        info.add("## VANGUARD"); addSlots(info, game.getParty().getActiveParty(), 0);
        info.add("## SUPPORT"); addSlots(info, game.getParty().getInactiveParty(), 5);
        page("FORMASI", "Susun Hero untuk pertempuran. Role Hero menentukan kelompok slot yang tersedia.", info,
                TerminalTextFrame.actions(a("1", "Atur Vanguard", "Pilih satu dari lima slot Vanguard."),
                        a("2", "Atur Support", "Pilih satu dari lima slot Support."),
                        a("3", "Lihat detail formasi", "Tampilkan Hero dan posisi mereka."),
                        a("0", "Kembali", "Kembali ke Kelola Party.")), "Masukkan pilihan:", false);
    }

    private void slotSelect(TerminalGameSession game) {
        int base = game.isEditingVanguard() ? 0 : 5;
        List<String> info = new ArrayList<>();
        info.add("Pilih slot yang ingin diubah. Slot kosong hanya dapat diisi berurutan agar posisi tidak bergeser.");
        for (int i = 0; i < 5; i++) {
            Hero hero = game.getHeroAtSlot(base + i);
            info.add("Slot " + (i + 1));
            info.add(hero == null ? (i == game.getSquadSize(base) ? "Kosong  -  slot berikutnya yang dapat diisi" : "Kosong  -  isi slot sebelumnya terlebih dahulu")
                    : hero.getName() + "  -  " + hero.getRole() + "  -  Level " + hero.getLevel());
        }
        int size = game.getSquadSize(base);
        List<TerminalTextFrame.Action> actions = new ArrayList<>();
        int selectable = Math.min(5, size + 1);
        for (int i = 0; i < selectable; i++) {
            Hero h = game.getHeroAtSlot(base + i);
            actions.add(a(String.valueOf(i + 1), "Slot " + (i + 1), h == null ? "Pilih slot kosong berikutnya." : "Saat ini: " + h.getName()));
        }
        actions.add(a("0", "Kembali", "Kembali ke Formasi."));
        page(game.isEditingVanguard() ? "ATUR VANGUARD" : "ATUR SUPPORT",
                "Setiap pilihan mengacu langsung pada nomor slot yang ditampilkan.", info,
                actions, "Masukkan nomor slot:", false);
    }

    private void slotAction(TerminalGameSession game) {
        Hero hero = game.getHeroAtSlot(game.getTargetSlot());
        List<TerminalTextFrame.Action> actions = TerminalTextFrame.actions(
                a("1", hero == null ? "Pilih Hero untuk slot ini" : "Ganti Hero pada slot ini", "Hanya Hero dengan role yang sesuai akan ditampilkan."));
        if (hero != null) actions.add(a("2", "Lepas Hero dari slot", "Hero tetap tersimpan di Inventory."));
        actions.add(a("0", "Kembali", "Kembali ke daftar slot."));
        page("DETAIL " + game.slotLabel(game.getTargetSlot()).toUpperCase(), "Periksa target sebelum mengubah formasi.",
                List.of("Target", game.slotLabel(game.getTargetSlot()), "Hero saat ini", hero == null ? "Kosong" : hero.getName(),
                        "Role yang diterima", game.isEditingVanguard() ? "Attacker / Vanguard" : "Defender, Healer, Support"),
                actions, "Masukkan pilihan:", false);
    }

    private void slotRemoveConfirm(TerminalGameSession game) {
        page("KONFIRMASI LEPAS HERO", "Periksa dampak pada susunan party sebelum melanjutkan.",
                game.getRemovalImpact(), TerminalTextFrame.actions(
                        a("1", "Ya, lepas Hero", "Terapkan perubahan yang dijelaskan di atas."),
                        a("2", "Tidak, batalkan", "Pertahankan formasi saat ini."),
                        a("0", "Kembali", "Kembali ke detail slot.")), "Masukkan pilihan:", true);
    }

    private void heroPick(TerminalGameSession game) {
        List<Hero> eligible = game.getEligibleCandidates();
        int start = game.getPickerPage() * 4;
        List<String> info = new ArrayList<>(List.of("Target slot", game.slotLabel(game.getTargetSlot()),
                "Pilih hanya Hero yang memenuhi syarat role."));
        info.add("## KANDIDAT HERO");
        for (int i = start; i < Math.min(start + 4, eligible.size()); i++) {
            Hero hero = eligible.get(i);
            info.add("[" + (i - start + 1) + "] " + hero.getName());
            info.add(hero.getRole() + "  -  " + hero.getRarity() + "  -  Level " + hero.getLevel());
        }
        if (eligible.isEmpty()) info.add("Tidak ada Hero yang cocok. Rekrut atau summon Hero dengan role yang sesuai.");
        List<TerminalTextFrame.Action> actions = new ArrayList<>();
        int shown = Math.min(4, eligible.size() - start);
        if (shown > 0) actions.add(a("1-" + shown, "Pilih Hero", "Pilihan hanya berisi kandidat yang role-nya sesuai."));
        if (start + 4 < eligible.size()) actions.add(a("5", "Hero berikutnya", "Lihat kandidat selanjutnya."));
        if (game.getPickerPage() > 0) actions.add(a("6", "Hero sebelumnya", "Kembali ke kandidat sebelumnya."));
        actions.add(a("0", "Kembali", "Kembali ke detail slot tanpa mengubah formasi."));
        page("PILIH HERO", "Hero yang tidak cocok tidak dapat dipilih dan tidak akan dipindahkan otomatis.", info,
                actions, "Masukkan pilihan:", false);
    }

    private void inventory(TerminalGameSession game) {
        List<Hero> heroes = game.getParty().getFilteredAndSortedHeroes(game.getProfile().getOwnedHeroes());
        int pages = Math.max(1, (heroes.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        game.setInventoryPage(Math.min(game.getInventoryPage(), pages - 1));
        int start = game.getInventoryPage() * PAGE_SIZE;
        List<String> info = new ArrayList<>(List.of("Hero dimiliki: " + heroes.size(),
                "Urutan: " + game.getParty().getCurrentSortCriteria().getLabel()
                        + (game.getParty().isSortAscending() ? " naik" : " turun"),
                "Pencarian: " + (game.getParty().getSearchQuery().isEmpty() ? "tidak aktif" : game.getParty().getSearchQuery()),
                "Halaman " + (game.getInventoryPage() + 1) + " dari " + pages, "## DAFTAR HERO"));
        for (int i = start; i < Math.min(start + PAGE_SIZE, heroes.size()); i++) {
            Hero h = heroes.get(i);
            info.add("[" + (i - start + 1) + "] " + h.getName());
            info.add(h.getRarity() + "  -  " + h.getRole() + "  -  Level " + h.getLevel());
            info.add("Posisi: " + game.getHeroPosition(h));
        }
        if (heroes.isEmpty()) info.add("Belum ada Hero yang sesuai dengan pencarian.");
        List<TerminalTextFrame.Action> actions = new ArrayList<>();
        int shown = Math.min(PAGE_SIZE, heroes.size() - start);
        if (shown > 0) actions.add(a("1-" + shown, "Pilih Hero", "Buka detail Hero pada halaman ini."));
        actions.addAll(TerminalTextFrame.actions(
                a("6", "Cari Hero", "Cari berdasarkan nama, role, sub-role, atau rarity."),
                a("7", "Urutkan Hero", "Pilih kriteria dan arah pengurutan.")));
        if (game.getInventoryPage() + 1 < pages) actions.add(a("8", "Halaman berikutnya", "Lihat Hero selanjutnya."));
        if (game.getInventoryPage() > 0) actions.add(a("9", "Halaman sebelumnya", "Kembali ke Hero sebelumnya."));
        actions.add(a("0", "Kembali", "Kembali ke Kelola Party."));
        page("INVENTORY HERO", "Pilih Hero untuk melihat statistik dan tindakan yang tersedia.", info, actions,
                "Masukkan pilihan:", false);
    }

    private void inventorySearch(TerminalGameSession game) {
        page("CARI HERO", "Masukkan kata kunci. Pencarian mempertahankan kriteria sort dan halaman Inventory.",
                List.of("Filter saat ini", game.getParty().getSearchQuery().isEmpty() ? "Tidak aktif" : game.getParty().getSearchQuery()),
                TerminalTextFrame.actions(a("1", "Masukkan kata kunci", "Cocokkan nama, role, sub-role, dan rarity."),
                        a("2", "Hapus pencarian", "Tampilkan semua Hero lagi."),
                        a("0", "Kembali", "Kembali ke Inventory tanpa mengubah filter.")), "Masukkan pilihan:", false);
    }

    private void inventorySort(TerminalGameSession game) {
        page("URUTKAN HERO", "Pilih satu kriteria. Memilih kriteria yang sama akan membalik urutannya.",
                List.of("Urutan saat ini", sortLabel(game.getParty().getCurrentSortCriteria())
                        + (game.getParty().isSortAscending() ? " naik" : " turun")),
                TerminalTextFrame.actions(a("1", "Rarity tertinggi", "Kelompokkan Hero menurut rarity."),
                        a("2", "Level tertinggi", "Urutkan menurut level."),
                        a("3", "Attack tertinggi", "Urutkan menurut Attack."),
                        a("4", "Nama A-Z", "Urutkan menurut nama."),
                        a("5", "Balik arah urutan", "Balik urutan yang sedang dipakai."),
                        a("0", "Kembali", "Kembali ke Inventory.")), "Masukkan pilihan:", false);
    }

    private void heroDetail(TerminalGameSession game) {
        Hero h = game.getSelectedHero(); if (h == null) { game.setPage(TerminalPage.INVENTORY); return; }
        page("DETAIL HERO", "Periksa statistik dan posisi sebelum mengambil tindakan.",
                List.of("## INFORMASI", "Rarity: " + h.getRarity(), "Role: " + h.getRole(),
                        "Sub-role: " + h.getSubRole(), "Level: " + h.getLevel(), "## STATISTIK",
                        "Health: " + money(h.getCurrentHp()) + " / " + money(h.getMaxHp()),
                        "Attack: " + money(h.getAttack()), "Defense: " + money(h.getDefense()),
                        "## PROGRESSION", "EXP: " + money(h.getCurrentExp()) + " / " + money(h.getExpToNextLevel()),
                        "Biaya upgrade berikutnya: " + money(h.getUpgradeCost()) + " Kredit",
                        "Posisi Party: " + game.getHeroPosition(h)),
                TerminalTextFrame.actions(a("1", "Pasang atau ganti posisi", "Pilih kelompok dan slot yang dituju."),
                        a("2", "Upgrade Hero", "Periksa biaya dan saldo sebelum konfirmasi."),
                        a("3", "Ganti nama", "Ubah nama Hero."),
                        a("4", "Dismiss Hero", "Lihat konfirmasi dan jumlah refund."),
                        a("0", "Kembali ke Inventory", "Kembali ke daftar Hero.")), "Masukkan pilihan:", false);
    }

    private void upgradeConfirm(TerminalGameSession game) {
        Hero h = game.getSelectedHero(); if (h == null) { game.setPage(TerminalPage.INVENTORY); return; }
        int cost = h.getUpgradeCost(), balance = game.getProfile().getCredits();
        page("KONFIRMASI UPGRADE", "Pastikan biaya dan saldo sebelum mengonfirmasi.",
                List.of("Hero", h.getName(), "Level sekarang", String.valueOf(h.getLevel()),
                        "Level setelah upgrade", String.valueOf(h.getLevel() + 1),
                        "Biaya", money(cost) + " Kredit", "Saldo saat ini", money(balance) + " Kredit",
                        "Saldo setelah upgrade", money(Math.max(0, balance - cost)) + " Kredit"),
                TerminalTextFrame.actions(a("1", "Ya, upgrade Hero", "Kredit akan dipotong setelah dipilih."),
                        a("2", "Tidak, kembali", "Tidak ada perubahan pada saldo atau level."),
                        a("0", "Kembali", "Kembali ke detail Hero.")), "Masukkan pilihan:", true);
    }

    private void dismissConfirm(TerminalGameSession game) {
        Hero h = game.getSelectedHero(); if (h == null) { game.setPage(TerminalPage.INVENTORY); return; }
        page("KONFIRMASI DISMISS HERO", "Hero dihapus dari roster dan tidak dapat dipulihkan.",
                List.of("Hero", h.getName(), "Role", h.getRole(), "Refund", money(h.getDismissRefund()) + " Kredit",
                        "Saldo setelah dismiss", money(game.getProfile().getCredits() + h.getDismissRefund()) + " Kredit"),
                TerminalTextFrame.actions(a("1", "Ya, dismiss Hero", "Hero akan dihapus dan refund ditambahkan."),
                        a("2", "Tidak, kembali", "Hero tetap berada di roster."),
                        a("0", "Kembali", "Kembali ke detail Hero.")), "Masukkan pilihan:", true);
    }

    private void recruitName(TerminalGameSession game) {
        page("REKRUT MERCENARY", "Langkah 1 dari 3  -  masukkan nama sebelum memilih role.",
                List.of("Biaya rekrut: " + money(500) + " Kredit", "Saldo: " + money(game.getProfile().getCredits()) + " Kredit"),
                TerminalTextFrame.actions(a("1", "Masukkan nama Hero", "Nama kosong akan memakai nama default role."),
                        a("0", "Kembali", "Batalkan proses rekrut.")), "Masukkan pilihan:", false);
    }

    private void recruitRole(TerminalGameSession game) {
        page("REKRUT MERCENARY", "Langkah 2 dari 3  -  pilih role Hero.",
                List.of("Nama Hero", game.getRecruitName().isEmpty() ? "Nama default" : game.getRecruitName(),
                        "Biaya rekrut: " + money(500) + " Kredit", "Saldo: " + money(game.getProfile().getCredits()) + " Kredit"),
                TerminalTextFrame.actions(a("1", "Attacker", "Vanguard untuk bertarung aktif."),
                        a("2", "Defender", "Support dengan resonansi pertahanan."),
                        a("3", "Healer", "Support dengan resonansi pemulihan."),
                        a("4", "Support", "Support dengan efek buff dan cooldown."),
                        a("0", "Kembali", "Kembali memasukkan nama.")), "Masukkan pilihan:", false);
    }

    private void recruitConfirm(TerminalGameSession game) {
        page("KONFIRMASI REKRUT", "Langkah 3 dari 3  -  tinjau biaya dan role sebelum merekrut.",
                List.of("Nama", game.getRecruitName().isEmpty() ? "Nama default" : game.getRecruitName(),
                        "Role", game.getRecruitRole(), "Biaya", money(500) + " Kredit",
                        "Saldo saat ini", money(game.getProfile().getCredits()) + " Kredit",
                        "Saldo setelah rekrut", money(Math.max(0, game.getProfile().getCredits() - 500)) + " Kredit"),
                TerminalTextFrame.actions(a("1", "Ya, rekrut Mercenary", "Hero akan ditambahkan setelah biaya dibayar."),
                        a("2", "Tidak, batalkan", "Tidak ada Kredit yang digunakan."),
                        a("0", "Kembali", "Kembali memilih role.")), "Masukkan pilihan:", true);
    }

    private void gacha(TerminalGameSession game) {
        int pity = game.getGacha().getPityCounter();
        page("SUMMON PORTAL", "Rekrut Hero baru melalui Stellar Portal.",
                List.of("## SALDO", money(game.getProfile().getCyberGems()) + " Gems",
                        "## SSR PITY", pity + " dari 50 tarikan", (pity * 100 / 50) + "%",
                        "## PELUANG DASAR", "SSR: 3%", "SR: 15%", "R: 82%",
                        "Tarikan pity ke-10 menjamin minimal SR. Tarikan ke-50 menjamin SSR.",
                        "## BIAYA", "Summon 1x: 160 Gems", "Summon 10x: 1.600 Gems"),
                TerminalTextFrame.actions(a("1", "Summon 1x", "Gunakan 160 Gems."),
                        a("2", "Summon 10x", "Gunakan 1.600 Gems."),
                        a("0", "Kembali ke Hub", "Kembali tanpa menggunakan Gems.")), "Masukkan pilihan:", false);
    }

    private void gachaResult(TerminalGameSession game) {
        List<String> info = new ArrayList<>(List.of("Summon selesai.", "## HERO YANG DIDAPATKAN"));
        int i = 1;
        for (Hero h : game.getGacha().getLastPulledBatch()) {
            info.add("Hero " + i++ + "  -  " + h.getName());
            info.add(h.getRarity() + "  -  " + h.getRole() + "  -  " + h.getSubRole());
        }
        info.add("## STATUS SUMMON");
        info.add("Gems digunakan: " + money(game.getLastGachaCost()));
        info.add("Sisa Gems: " + money(game.getProfile().getCyberGems()));
        info.add("Pity saat ini: " + game.getGacha().getPityCounter() + " / 50");
        if (!game.getGachaNotice().isEmpty()) info.add("Status: " + game.getGachaNotice());
        info.add("Hero baru ditambahkan ke Inventory.");
        page("HASIL SUMMON", "Hasil summon ditampilkan terpisah dari pilihan summon.", info,
                TerminalTextFrame.actions(a("1", "Summon lagi 1x", "Gunakan 160 Gems."),
                        a("2", "Summon lagi 10x", "Gunakan 1.600 Gems."),
                        a("0", "Kembali ke Hub", "Kembali tanpa melakukan summon lagi.")), "Masukkan pilihan:", false);
    }

    private void settings(TerminalGameSession game) {
        List<TerminalTextFrame.Action> actions = new ArrayList<>();
        if (game.isColorSupported()) actions.add(a("1", "Aksen warna terminal", "Aktif/nonaktifkan highlight warna ANSI."));
        List<String> info = new ArrayList<>(List.of("## TAMPILAN",
                        "Aksen warna terminal: " + (game.isColorSupported() ? (game.isColorAccents() ? "Aktif" : "Nonaktif") : "Tidak didukung terminal ini"),
                        "## COMMANDER", game.getProfile().getPlayerName(),
                        "Stage saat ini: " + game.getStage().getCurrentStage()));
        actions.addAll(TerminalTextFrame.actions(a("2", "Simpan permainan", "Simpan progress Commander saat ini."),
                a("3", "Ganti profil", "Simpan progress lalu pilih Commander lain."),
                a("4", "Bantuan kontrol", "Lihat kontrol menu dan battle."),
                a("0", "Kembali", "Kembali ke Command Hub.")));
        page("PENGATURAN", "Sesuaikan permainan dan pengelolaan data.", info, actions, "Masukkan pilihan:", false);
    }

    private void help(TerminalGameSession game) {
        page("BANTUAN KONTROL", "Kontrol tersedia di dalam game; pemain tidak perlu membuka README.",
                List.of("## MENU", "Masukkan nomor tindakan lalu tekan Enter.", "0 selalu kembali atau membatalkan.",
                        "## BATTLE", "W  -  bergerak ke atas", "A  -  bergerak ke kiri", "S  -  bergerak ke bawah",
                        "D  -  bergerak ke kanan", "Q  -  gunakan Skill", "R  -  gunakan Ultimate",
                        "1-5  -  ganti Vanguard", "Esc  -  mundur dari Battle",
                        "## TUJUAN", "Kalahkan creep wave, lalu tantang Boss setelah syarat stage terpenuhi."),
                TerminalTextFrame.actions(a("0", "Kembali ke Pengaturan", "Kembali ke halaman sebelumnya."),
                        a("1", "Kembali ke Command Hub", "Kembali ke menu utama.")), "Masukkan pilihan:", false);
    }

    private void battle(TerminalGameSession game) {
        Hero hero = game.getParty().getActiveHero();
        boolean bossWarning = false;
        for (Enemy enemy : game.getEnemies()) if (enemy.isBoss() && enemy.isCharging()) bossWarning = true;
        String title = bossWarning ? "PERINGATAN  -  BOSS MENGISI SERANGAN" : "BATTLE ARENA";
        List<String> info = new ArrayList<>();
        info.add("Stage " + game.getStage().getCurrentStage());
        info.add("Tujuan: kalahkan creep, lalu tantang Boss.");
        info.add("Progress creep: " + game.getStage().getCreepsDefeated() + " / " + game.getStage().getCreepsRequired());
        if (game.canChallengeBoss()) info.add("Boss siap ditantang  -  tekan B.");
        else if (game.getStage().isBossActive()) info.add("Boss sedang berada di arena.");
        else info.add("Tantangan Boss terbuka setelah " + game.getStage().getCreepsRequired() + " creep dikalahkan.");
        if (!game.getBattleNotice().isEmpty()) info.add("## STATUS AKSI\n" + game.getBattleNotice());
        if (bossWarning) {
            info.add("## BAHAYA BOSS"); info.add("Area serangan akan segera aktif.");
            info.add("Segera pindahkan Hero dari area bahaya.");
        }
        info.add("## HERO AKTIF");
        if (hero == null) info.add("Tidak ada Vanguard aktif.");
        else {
            info.add(hero.getName()); info.add(hero.getRole() + "  -  Level " + hero.getLevel());
            info.add("HP " + hero.getCurrentHp() + " / " + hero.getMaxHp() + " " + bar(hero.getCurrentHp(), hero.getMaxHp(), 22));
            info.add("Skill: " + cooldown(hero.getSkillCdCurrent()));
            info.add("Ultimate: " + cooldown(hero.getUltCdCurrent()));
        }
        info.add("## ARENA"); info.addAll(arena(game));
        info.add("## MUSUH");
        if (game.getEnemies().isEmpty()) info.add("Menyiapkan creep wave berikutnya.");
        int enemyNo = 1;
        for (Enemy e : game.getEnemies()) {
            info.add((e.isBoss() ? "Boss" : "Creep " + enemyNo++) + "  -  HP " + e.getCurrentHp() + " / " + e.getMaxHp());
            if (e.isBoss() && e.isCharging()) info.add("BAHAYA: Boss sedang mengisi serangan! Menjauh dari Boss.");
        }
        info.add("## PERGANTIAN VANGUARD");
        List<Hero> squad = game.getParty().getActiveParty();
        for (int i = 0; i < squad.size(); i++) {
            Hero h = squad.get(i);
            info.add("[" + (i + 1) + "] " + h.getName() + "  -  " + h.getRole() + "  -  " + (h == hero ? "Aktif" : h.isAlive() ? "Tersedia" : "Kalah"));
        }
        info.add("## KONTROL");
        info.add("W  -  Bergerak ke atas"); info.add("A  -  Bergerak ke kiri");
        info.add("S  -  Bergerak ke bawah"); info.add("D  -  Bergerak ke kanan");
        info.add("Q  -  Skill " + (hero == null ? "" : cooldown(hero.getSkillCdCurrent())));
        info.add("R  -  Ultimate " + (hero == null ? "" : cooldown(hero.getUltCdCurrent())));
        info.add(squad.isEmpty() ? "Belum ada Vanguard" : "1-" + squad.size() + "  -  Ganti Vanguard");
        info.add("B  -  Tantang Boss " + (game.canChallengeBoss() ? "(siap)" : "(belum terbuka)"));
        info.add("Esc  -  Mundur dari Battle");
        page(title, bossWarning ? "Boss menyiapkan serangan area. Perhatikan posisi dan segera bergerak." : "Pertempuran berlangsung real-time.",
                info, TerminalTextFrame.actions(a("Esc", "Mundur dari Battle", "Kembali ke Command Hub.")), null, bossWarning);
    }

    private void victory(TerminalGameSession game) {
        page("STAGE CLEARED", "Pertempuran berhasil diselesaikan. Seluruh musuh telah dikalahkan.",
                List.of("## REWARD", "Cyber Gems: +" + money(game.getVictoryGems()),
                        "Kredit: +" + money(game.getVictoryCredits()),
                        "Stage berikutnya: Stage " + game.getStage().getCurrentStage()),
                TerminalTextFrame.actions(a("0", "Kembali ke Hub", "Squad akan dipulihkan untuk persiapan berikutnya.")),
                "Masukkan pilihan:", false);
    }

    private void gameOver(TerminalGameSession game) {
        page("GAME OVER", "Seluruh Vanguard telah dikalahkan. Party tidak dapat melanjutkan pertempuran.",
                List.of("## SARAN PERSIAPAN", "Periksa level Hero.", "Perbaiki susunan Vanguard.",
                        "Manfaatkan Hero Support.", "Tingkatkan atribut Hero."),
                TerminalTextFrame.actions(a("0", "Kembali ke Hub", "Pulihkan squad dan persiapkan ulang.")),
                "Masukkan pilihan:", true);
    }

    private void feedback(TerminalGameSession game) {
        List<String> info = new ArrayList<>();
        info.addAll(game.getFeedbackInfo());
        page(game.getFeedbackTitle(), game.getFeedbackContext(), info,
                TerminalTextFrame.actions(a("0", "Kembali", "Lanjutkan ke halaman sebelumnya.")),
                "Masukkan pilihan:", !game.isFeedbackSuccess());
    }

    private List<String> arena(TerminalGameSession game) {
        int width = 42, height = 11;
        char[][] cells = new char[height][width];
        for (char[] row : cells) Arrays.fill(row, '.');
        for (Enemy enemy : game.getEnemies()) if (enemy.isBoss() && enemy.isCharging()) ring(cells, enemy.getX(), enemy.getY());
        Hero hero = game.getParty().getActiveHero();
        if (hero != null) put(cells, hero.getX(), hero.getY(), '@');
        for (Enemy enemy : game.getEnemies()) put(cells, enemy.getX(), enemy.getY(), enemy.isBoss() ? 'B' : 'E');
        List<String> rows = new ArrayList<>();
        rows.add("+" + "-".repeat(width) + "+");
        for (char[] row : cells) rows.add("|" + new String(row) + "|");
        rows.add("+" + "-".repeat(width) + "+");
        rows.add("@ Vanguard  -  E Creep  -  B Boss  -  ! area bahaya  -  . arena kosong");
        return rows;
    }

    private void ring(char[][] cells, float x, float y) {
        int cx = Math.max(0, Math.min(cells[0].length - 1, (int) (x * (cells[0].length - 1) / Arena.WIDTH)));
        int cy = Math.max(0, Math.min(cells.length - 1, (int) (y * (cells.length - 1) / Arena.HEIGHT)));
        int rx = Math.max(1, (int) Math.ceil(130f * (cells[0].length - 1) / Arena.WIDTH));
        int ry = Math.max(1, (int) Math.ceil(130f * (cells.length - 1) / Arena.HEIGHT));
        for (int dy = -ry; dy <= ry; dy++) for (int dx = -rx; dx <= rx; dx++) {
            double radius = (dx * dx) / (double) (rx * rx) + (dy * dy) / (double) (ry * ry);
            int px = cx + dx, py = cy + dy;
            if (radius >= 0.62 && radius <= 1.5 && px >= 0 && px < cells[0].length && py >= 0 && py < cells.length) cells[py][px] = '!';
        }
    }

    private void put(char[][] cells, float x, float y, char token) {
        int cx = Math.max(0, Math.min(cells[0].length - 1, (int) (x * (cells[0].length - 1) / Arena.WIDTH)));
        int cy = Math.max(0, Math.min(cells.length - 1, (int) (y * (cells.length - 1) / Arena.HEIGHT)));
        cells[cy][cx] = token;
    }
    private void addSlots(List<String> info, List<Hero> squad, int base) {
        for (int i = 0; i < 5; i++) {
            Hero h = i < squad.size() ? squad.get(i) : null;
            info.add("Slot " + (i + 1));
            info.add(h == null ? "Kosong" : h.getName() + "  -  " + h.getRole() + "  -  Level " + h.getLevel());
        }
    }
    private String money(int value) { return number.format(value); }
    private String sortLabel(PartyManager.SortCriteria criteria) {
        switch (criteria) {
            case RARITY: return "Rarity";
            case LEVEL: return "Level";
            case ATTACK: return "Attack";
            case NAME: return "Nama";
            default: return criteria.getLabel();
        }
    }
    private String cooldown(int ticks) { return ticks <= 0 ? "Siap" : "Cooldown " + (ticks / 60 + 1) + " dtk"; }
    private String bar(int current, int max, int width) {
        int fill = max <= 0 ? 0 : Math.max(0, Math.min(width, current * width / max));
        return "[" + "#".repeat(fill) + ".".repeat(width - fill) + "]";
    }
    private TerminalTextFrame.Action a(String key, String label, String description) {
        return new TerminalTextFrame.Action(key, label, description);
    }
    private void page(String title, String context, List<String> info, List<TerminalTextFrame.Action> actions,
                      String prompt, boolean alert) {
        if (currentGame.hasActiveProfile() && currentGame.getPage() != TerminalPage.PROFILE_LIST
                && currentGame.getPage() != TerminalPage.PROFILE_DETAIL
                && currentGame.getPage() != TerminalPage.PROFILE_DELETE_CONFIRM) {
            context += "\nAuto-save: " + currentGame.getAutoSaveStatus();
        }
        frame.show(title, context, info, actions, prompt, alert);
    }
}
