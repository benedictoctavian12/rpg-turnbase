<p align="center">
  <a href="README.md">English</a> | <b>Bahasa Indonesia</b>
</p>

---

# Cyber-Chrono CLI

Cyber-Chrono adalah game action RPG real-time yang dimainkan lewat terminal teks. Tampilan memakai panel teks yang mudah dibaca dan aksen warna ANSI opsional. CLI mengelola state game serta aksi menu sendiri; aplikasi tidak membuat jendela Swing atau menyimulasikan klik mouse.

## Menjalankan

Gunakan JDK 11 atau lebih baru, lalu jalankan `App` dari terminal interaktif. Jika dibuka dari Eclipse tanpa console, launcher akan membuka terminal PowerShell. File save tetap berada di folder `saves/`.

## Kontrol

| Layar | Kontrol |
| --- | --- |
| Profil | `1`–`4` muat profil, `R` ganti nama, `D` hapus, `N` buat, `[`/`]` ganti halaman, `X` keluar |
| Title | `Enter` atau `1` mulai, `2` atau `X` keluar |
| Hub | `1` battle, `2` gacha, `3` party, `4` pengaturan, `5` train hero aktif |
| Gacha | `1` satu pull, `2` sepuluh pull, `Esc` kembali |
| Party | `1`–`0` pilih hero inventori, `G` ganti slot deployment, `E` pasang/lepas, `U` upgrade, `R` ganti nama, `D` dismiss, `P` recruit, `F` cari, `C` hapus pencarian, `N/L/V/Y` urutkan, `O` balik urutan, `[`/`]` halaman |
| Battle | `WASD` bergerak, `Q` skill, `R` ultimate, `B` tantang boss, `1`–`5` ganti vanguard, `Esc` mundur |
| Pengaturan | `1` toggle aksen warna terminal, `2` simpan, `3` ganti profil |

Terminal interaktif menerima tombol secara langsung sehingga gerakan dan combat tetap real-time. Pada input yang dibaca per baris, tekan Enter setelah satu perintah menu atau satu tombol battle (`w`, `a`, `s`, `d`, `q`, `r`, atau `b`).

## Sistem permainan

- Lima slot vanguard aktif dan lima slot support off-field. Hero Defender, Healer, dan Support memicu efek resonansi saat berada di luar arena.
- Musuh mengejar secara real-time, collision damage, pergantian hero, skill, ultimate, creep wave, telegraph boss, progres stage, EXP, dan reward.
- Roll gacha dasar memiliki peluang SSR 3%, SR 15%, dan R 82%. Setiap tarikan pity ke-10 yang belum SSR menjamin minimal SR (SSR 15%, SR 85%); tarikan ke-50 menjamin SSR.
- Manajemen party mencakup recruit, equip, upgrade, rename, dismiss, pencarian, pengurutan, dan pagination.
- Profil menyimpan mata uang, stage, pity, level serta EXP hero, dan indeks squad ke file `.save` lokal. Save dibaca dan divalidasi seluruhnya sebelum state profil aktif diganti.

## Struktur proyek

```text
src/
├── App.java
├── engine/
│   ├── GameState.java
│   ├── combat/                 # Simulasi combat dan support resonance
│   ├── handlers/GachaHandler.java
│   └── terminal/               # Input, layar, menu, dan game loop CLI
├── model/                      # Combatant, hero, skill, dan AI musuh
└── service/                    # Profil, party, gacha, stage, dan save
saves/                          # Profil commander lokal
```
