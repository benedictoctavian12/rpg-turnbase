<p align="center">
  <a href="README.md">English</a> | <b>Bahasa Indonesia</b>
</p>

---

# Cyber-Chrono CLI

Cyber-Chrono adalah game action RPG real-time yang dimainkan lewat terminal. Setiap layar memakai informasi dan pilihan tindakan vertikal dalam Bahasa Indonesia. CLI mengelola state permainan sendiri tanpa Swing, klik sintetis, atau source GUI.

## Menjalankan

Gunakan JDK 11 atau lebih baru, lalu jalankan `App` dari terminal interaktif. Jika dibuka dari Eclipse tanpa console, launcher membuka terminal PowerShell. Profil tersimpan di folder `saves/`.

## Navigasi

- Daftar profil: pilih profil dengan `1`–`2`, buat profil dengan `4`, ganti halaman dengan `5`, atau keluar dengan `0`. Pilihan profil membuka halaman detail sebelum dapat dimuat, diganti namanya, atau dihapus.
- Title: `1` mulai permainan, `2` pilih Commander lain, `3` keluar.
- Command Hub: `1` Battle, `2` Kelola Party, `3` Summon Hero, `4` Pengaturan, `5` Simpan, `6` Ganti profil, `0` keluar.
- Kelola Party: buka Formasi, Inventory, atau Rekrut Mercenary. Formasi meminta kelompok dan nomor slot; kandidat hanya berisi role yang sesuai. Inventory menampilkan lima Hero per halaman; detail Hero memuat posisi, statistik, biaya upgrade, dan tindakan.
- Summon: biaya, saldo, peluang dasar, dan pity ditampilkan sebelum pull. Hasil summon muncul pada halaman terpisah.
- Pengaturan: aksen warna terminal jika didukung, simpan permainan, ganti profil, dan bantuan kontrol.
- Pada semua halaman, `0` kembali atau membatalkan sesuai konteks. Pilihan penting seperti hapus profil, dismiss Hero, upgrade, dan rekrut memiliki konfirmasi.

## Battle

Battle tetap real-time. Pada terminal interaktif, gunakan `W/A/S/D` untuk bergerak, `Q` untuk Skill, `R` untuk Ultimate, `1`–`5` untuk mengganti Vanguard, dan `Esc` untuk mundur. Terminal menampilkan HP, cooldown, daftar musuh, grid arena, party aktif, serta peringatan berwarna ketika Boss mengisi serangan. Halaman bantuan kontrol tersedia dari Pengaturan.

## Sistem permainan

- Lima slot Vanguard dan lima slot Support off-field. Defender, Healer, dan Support memicu efek resonansi.
- Musuh mengejar real-time, collision damage, pergantian hero, Skill, Ultimate, creep wave, Boss, progres stage, EXP, dan reward.
- Peluang dasar Gacha: SSR 3%, SR 15%, R 82%. Pity ke-10 menjamin minimal SR; tarikan ke-50 menjamin SSR.
- Kelola Hero dengan search, sort, pagination, recruit, equip, upgrade, rename, dan dismiss.
- Save otomatis menulis perubahan yang belum tersimpan tiap 15 detik dan saat aplikasi keluar normal. Format v2 memakai checksum dan backup `.bak`; format save lama dimigrasikan saat save berikutnya. Jika file utama rusak, loader mencoba memulihkan backup.
- Save mencakup saldo, stage, progress creep, pity, level/EXP, formasi, dan Vanguard aktif. HP sementara, posisi, cooldown, I-frame, serta buff direset saat profil dimuat. Jika keluar saat melawan Boss, Boss muncul kembali dengan HP penuh pada stage yang sama.

## Struktur proyek

```text
src/
├── App.java
├── engine/
│   ├── GameInputState.java
│   ├── GameState.java
│   ├── combat/                 # Combat dan support resonance
│   └── terminal/               # Halaman CLI, input, navigasi, dan game loop
├── model/                      # Combatant, Hero, Skill, dan AI musuh
└── service/                    # Profil, Party, Gacha, stage, dan save
saves/                          # Profil Commander lokal
```
