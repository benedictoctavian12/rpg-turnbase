<p align="center">
  <b>English</b> | <a href="README.id.md">Bahasa Indonesia</a>
</p>

---

# Cyber-Chrono CLI

Cyber-Chrono is a real-time action RPG played in a text terminal. It uses readable text panels and optional ANSI color accents. The CLI owns its game state and menu actions directly; it does not create a Swing window or simulate mouse clicks.

## Run

Use JDK 11 or newer and launch `App` from an interactive terminal. The Eclipse launcher opens a PowerShell terminal when the program has no console. Save files remain in `saves/`.

## Controls

| Screen | Controls |
| --- | --- |
| Profiles | `1`–`4` load, `R` rename, `D` delete, `N` create, `[`/`]` pages, `X` exit |
| Title | `Enter` or `1` start, `2` or `X` exit |
| Hub | `1` battle, `2` gacha, `3` party, `4` settings, `5` train active hero |
| Gacha | `1` one pull, `2` ten pulls, `Esc` return |
| Party | `1`–`0` select inventory hero, `G` cycle deploy slot, `E` equip/unequip, `U` upgrade, `R` rename, `D` dismiss, `P` recruit, `F` search, `C` clear search, `N/L/V/Y` sort, `O` reverse sort, `[`/`]` pages |
| Battle | `WASD` move, `Q` skill, `R` ultimate, `B` challenge boss, `1`–`5` switch vanguard, `Esc` retreat |
| Settings | `1` toggle colored terminal accents, `2` save, `3` switch profile |

An interactive terminal accepts keys directly, so movement and combat stay real-time. In line-buffered input, submit a menu command or one battle key (`w`, `a`, `s`, `d`, `q`, `r`, or `b`) with Enter.

## Gameplay systems

- Five active vanguard slots and five off-field support slots. Defender, Healer, and Support heroes trigger resonance effects while off field.
- Real-time enemy pursuit, collision damage, hero switching, skills, ultimates, creep waves, boss telegraphs, stage progression, EXP, and rewards.
- Gacha pulls use a 3% SSR / 15% SR / 82% R base roll. Every tenth non-SSR pity roll guarantees at least SR (15% SSR, 85% SR); the 50th pull guarantees SSR.
- Party management includes recruit, equip, upgrade, rename, dismiss, search, sorting, and pagination.
- Profiles store currencies, stage, pity, hero levels and EXP, and squad indices in local `.save` files. Loading parses and validates the complete save before replacing the current profile state.

## Project layout

```text
src/
├── App.java
├── engine/
│   ├── GameState.java
│   ├── combat/                 # Combat and support-resonance simulation
│   ├── handlers/GachaHandler.java
│   └── terminal/               # CLI input, screens, menus, and game loop
├── model/                      # Combatants, heroes, skills, and enemy AI
└── service/                    # Profiles, party, gacha, stages, and saves
saves/                          # Local commander profiles
```
