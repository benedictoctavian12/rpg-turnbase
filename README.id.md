<p align="center">
  <a href="README.md">English</a> | <b>Bahasa Indonesia</b>
</p>

---

# ⚔️ Cyber-Chrono ARPG Turn-Based Engine

Game Action RPG Java dengan antarmuka command-line (CLI) dan pertarungan real-time: **Vanguard Arena Fighter** dan **Off-Field Support Resonance**. Pertarungan memakai simulasi 60 tick per detik, kontrol tombol langsung, AI musuh, cooldown, dan arena ASCII yang diperbarui berkala. Data profil tetap menggunakan format save `.save` yang sudah ada.

### Menjalankan

Kompilasi source dengan JDK 11 atau lebih baru, lalu jalankan `App` dari terminal interaktif. Di Windows, kontrol tombol langsung menggunakan PowerShell; di Linux/macOS memakai mode terminal raw. Terminal IDE yang tidak menyediakan input tombol mentah dapat meminta Enter untuk mengirim input.

---

## 🧠 Analisis & Implementasi Algoritma

Untuk memenuhi standar evaluasi teknis, proyek ini mengimplementasikan algoritma komputasi mandiri tanpa library eksternal:

### 1. Collision Detection & Proximity Targeting (Euclidean Geometry)
* **Pendeteksian Tabrakan Lingkaran (Bounding Circle Collision):**
  Deteksi kontak antara entitas sirkular (Vanguard, Creep, dan Boss) dihitung menggunakan jarak Euclidean berbasis teorema Pythagoras:
  * **Rumus Jarak:** `Distance = sqrt((x2 - x1)^2 + (y2 - y1)^2)`
  * Tabrakan terjadi apabila `Distance < (radius1 + radius2)`.
* **Nearest-Neighbor Heuristic Targeting:**
  Digunakan oleh subperan *Ranger* untuk mendeteksi dan mengunci target musuh terdekat dengan kompleksitas waktu $O(N)$ sebelum melepaskan tembakan presisi.

### 2. Finite State Machine (Manajemen Siklus Permainan)
Alur CLI memisahkan menu profil, hub, gacha, party, settings, dan arena. `GameState` menandai hasil siklus combat (`BATTLE`, `VICTORY`, `GAME_OVER`) agar reward, revive, serta perpindahan stage berjalan konsisten.

### 3. Gacha Drop Rate & Dynamic Pity Counter Algorithm
Sistem roll gacha menggunakan pembangkit bilangan acak seragam (*Uniform Distribution Sampling*) dengan mekanisme proteksi bersyarat:
* **Base Pull Rates:** SSR = 2%, SR = 13%, R = 85%.
* **Pity Mechanism:**
  * **Soft Pity:** Setiap kelipatan 10 tarikan tanpa SSR dijamin memberikan minimal rank SR.
  * **Hard Pity:** Jika mencapai 50 tarikan (`pityCounter >= 50`), sistem mengunci probabilitas 100% untuk drop hero SSR dan melakukan reset penghitung ke 0.

### 4. Boss AI State Loop: Telegraphing & Burst Cycle
AI Boss mengadopsi mesin waktu bersiklus (*Time-driven State Cycle*):
1. **Chasing Phase:** Bos bergerak mengejar posisi Vanguard dengan vektor translasi ternormalisasi.
2. **Telegraph Charge Phase:** Kecepatan bos menjadi 0, dan lingkaran radius peringatan (*telegraph zone*) dirender di lantai arena selama durasi tertentu.
3. **AoE Burst Execution:** Saat waktu charge habis, kalkulasi area efek (AoE) dieksekusi secara instan. Entitas yang berada di dalam area menerima damage berlipat.

### 5. Flat-File Serialization Parsing (`.save`)
Mekanisme penyimpanan data lokal mandiri tanpa ketergantungan JSON eksternal menggunakan pemindaian stream berbasis pemisah (*delimiter* `;`):
* Membaca baris secara berurutan menggunakan `BufferedReader`.
* Memisahkan baris *header* (profil akun, mata uang, progres stage, penghitung pity) dari baris entitas dinamis (`HERO;<id>;<role>;...`).
* Mengonstruksi ulang objek hero secara dinamis via polimorfisme saat proses pemuatan file.

### 6. Dynamic Scaling Matrix (Virtual Screen Mapping)
CLI merender posisi hero dan musuh pada peta arena teks. Simulasi tetap memakai koordinat dan batas arena asli, lalu memetakannya ke grid ASCII.

---

## 🎮 Fitur Mekanik Permainan

1. **Sistem Vanguard & Resonance:**
   * **Vanguard (Slot 1):** Khusus untuk tipe **Attacker**. Merupakan karakter utama yang dikontrol langsung di arena.
   * **Resonance Squad (Slot 2–5):** Diisi oleh **Defender**, **Healer**, dan **Support**. Mereka berada di luar arena (*off-field*) dan memicu pasif secara berkala:
     * **Guardian:** Memberikan perisai flat penahan damage.
     * **Paladin:** Memberikan perisai duri (*thorns*) yang memantulkan damage saat musuh menabrak.
     * **Cleric:** Memberikan pemulihan HP burst instan saat darah Vanguard berada di bawah 80%.
     * **Druid:** Memberikan regenerasi HP bertahap (HoT) secara berkelanjutan.
     * **Commander:** Memberikan teriakan perang (+ATK boost tim).
     * **Chronomancer:** Memotong waktu cooldown skill aktif Vanguard.

2. **5 Subperan Attacker:**
   * **Blade Dancer:** Kecepatan gerak tinggi dengan cooldown skill singkat (spam tebasan).
   * **Ranger:** Tembakan terarah dengan damage tinggi ke musuh terdekat.
   * **Berserker:** Pengganda damage meningkat seiring semakin rendahnya sisa HP.
   * **Spellcaster:** Serangan sihir area luas (AoE burst).
   * **Artillery:** Serangan meriam berdaya dorong (*knockback*) menjauhkan musuh.

---

## 🕹️ Skema Kontrol & Input (Keybindings)

| Tombol / Kontrol | Cakupan Mode | Aksi / Fungsi |
| :--- | :--- | :--- |
| **W** | Pertempuran | Bergerak ke Atas |
| **A** | Pertempuran | Bergerak ke Kiri |
| **S** | Pertempuran | Bergerak ke Bawah |
| **D** | Pertempuran | Bergerak ke Kanan |
| **Q** | Pertempuran | Melancarkan Subrole Skill Vanguard |
| **R** | Pertempuran | Melancarkan Ultimate Burst Vanguard |
| **B** | Pertempuran | Menantang Boss Stage (saat creep sudah bersih) |
| **ESC** | Pertempuran | Mundur ke Command Hub |
| **1 - 5 (Angka)** | Tim / Pertempuran | Menukar slot pahlawan secara instan |
| **Perintah teks** | Menu | Navigasi profil, gacha, party, training, dan settings |

Di arena, gerakan WASD berlangsung singkat setiap tombol ditekan dan berulang selama tombol ditahan oleh terminal. `X` juga dapat dipakai untuk mundur.

---

## 🏗️ Struktur Proyek CLI

```text
src/
├── App.java                 # Entry point CLI
├── engine/
│   ├── cli/                 # Menu terminal, arena ASCII, input raw
│   └── combat/              # Arena, state/input, combat loop, AI, resonance
├── model/                   # Hero, musuh, AI, dan skill gameplay
└── service/                 # Profil, party, gacha, stage, dan save
```
