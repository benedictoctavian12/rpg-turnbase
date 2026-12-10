<p align="center">
  <b>English</b> | <a href="README.id.md">Bahasa Indonesia</a>
</p>

---

# Cyber-Chrono CLI

Cyber-Chrono is a real-time action RPG played in a terminal. Every page presents information and numbered actions vertically in Indonesian. The CLI owns game state directly, with no Swing window, synthetic mouse clicks, or GUI source.

## Run

Use JDK 11 or newer and launch `App` from an interactive terminal. If started from Eclipse without a console, the launcher opens PowerShell. Saved profiles are stored in `saves/`.

## Navigation

- Profile list: choose a profile with `1`–`2`, create one with `4`, change pages with `5`, or exit with `0`. A profile opens a detail page before it can be loaded, renamed, or deleted.
- Title: `1` start, `2` choose another Commander, `3` exit.
- Command Hub: `1` Battle, `2` Party, `3` Summon, `4` Settings, `5` Save, `6` Switch profile, `0` exit.
- Party: open Formation, Inventory, or Recruit. Formation asks for a squad and slot; candidate lists include only role-compatible Heroes. Inventory shows five Heroes per page; Hero detail shows position, stats, upgrade cost, and available actions.
- Summon: cost, balance, base rates, and pity are shown before pulling. Results appear on a separate page.
- Settings: terminal color accents when supported, save, switch profile, and control help.
- On every page, `0` returns or cancels according to context. Important actions such as profile deletion, Hero dismissal, upgrades, and recruitment require confirmation.

## Battle

Battle remains real-time. In an interactive terminal, use `W/A/S/D` to move, `Q` for Skill, `R` for Ultimate, `1`–`5` to switch Vanguard, and `Esc` to retreat. The terminal shows HP, cooldowns, enemies, an arena grid, the active party, and a highlighted warning while the Boss charges an attack. Control help is available from Settings.

## Game systems

- Five Vanguard slots and five off-field Support slots. Defender, Healer, and Support heroes trigger resonance effects.
- Real-time enemy pursuit, collision damage, hero switching, Skills, Ultimates, creep waves, Boss fights, stage progression, EXP, and rewards.
- Gacha base rates: SSR 3%, SR 15%, R 82%. The 10th pity roll guarantees at least SR; the 50th pull guarantees SSR.
- Manage Heroes with search, sorting, pagination, recruitment, formation, upgrades, renaming, and dismissal.
- Autosave writes pending changes every 15 seconds and on normal application exit. Save format v2 includes a checksum and `.bak` recovery copy; legacy saves migrate on their next write. If the primary file is corrupt, the loader attempts recovery from backup.
- Saves include currencies, stage, creep progress, pity, Hero levels/EXP, formation, and the active Vanguard. Temporary HP, position, cooldowns, invulnerability frames, and buffs reset when a profile is loaded. Leaving during a Boss fight restarts that Boss at full HP on the same stage.

## Project layout

```text
src/
├── App.java
├── engine/
│   ├── GameInputState.java
│   ├── GameState.java
│   ├── combat/                 # Combat and support-resonance simulation
│   └── terminal/               # CLI pages, input, navigation, and game loop
├── model/                      # Combatants, Heroes, Skills, and enemy AI
└── service/                    # Profiles, Party, Gacha, stages, and saves
saves/                          # Local Commander profiles
```
