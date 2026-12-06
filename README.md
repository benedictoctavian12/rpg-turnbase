<p align="center">
  <b>English</b> | <a href="README.id.md">Bahasa Indonesia</a>
</p>

---

# ⚔️ Cyber-Chrono ARPG Turn-Based Engine

A Java Action RPG with a command-line interface (CLI) and real-time combat: **Vanguard Arena Combat** with automated **Off-Field Support Resonance**. Combat runs at 60 simulation ticks per second, accepts direct key input, updates enemy AI and cooldowns, and redraws an ASCII arena. Existing `.save` profiles remain supported.

### Running

Compile the source with JDK 11 or newer, then run `App` in an interactive terminal. Windows reads direct key input through PowerShell; Linux/macOS use raw terminal mode. IDE terminals without raw-key support may require Enter to send input.

---

## 🧠 Algorithmic Foundation & Technical Implementation

To satisfy technical academic evaluation, this project implements core computer science algorithms from scratch without external dependencies:

### 1. Collision Detection & Proximity Targeting (Euclidean Geometry)
* **Bounding Circle Collision Detection:**
  Contact between circular hitboxes (Vanguard, Creeps, and Bosses) is evaluated using the Euclidean distance metric:
  * **Distance Formula:** `Distance = sqrt((x2 - x1)^2 + (y2 - y1)^2)`
  * A collision occurs whenever `Distance < (radius1 + radius2)`.
* **Nearest-Neighbor Heuristic Targeting:**
  Used by the *Ranger* subrole to locate and lock onto the single closest enemy entity with $O(N)$ linear time complexity before firing targeted projectiles.

### 2. Finite State Machine (Game Lifecycle Management)
CLI flow separates profile selection, hub, gacha, party, settings, and arena menus. `GameState` records combat outcomes (`BATTLE`, `VICTORY`, `GAME_OVER`) so rewards, revive, and stage progression remain consistent.

### 3. Probability Distribution & Gacha Pity Counter Algorithm
The hero recruitment portal utilizes pseudo-random uniform distribution sampling with conditional guarantee logic:
* **Base Pull Rates:** SSR = 2%, SR = 13%, R = 85%.
* **Pity Mechanism:**
  * **Soft Pity:** Guaranteed minimum of SR rarity every 10 consecutive pulls.
  * **Hard Pity:** Accumulating 50 pulls (`pityCounter >= 50`) forces a 100% guaranteed SSR outcome, resetting the counter back to 0.

### 4. Boss AI State Loop: Telegraphing & Burst Cycle
The stage boss runs on a cyclic time-driven AI state machine:
1. **Chasing State:** The boss paths toward the Vanguard's coordinates using normalized directional velocity.
2. **Telegraph Charge State:** Velocity drops to 0, and a circular warning indicator is rendered over the floor for a fixed duration.
3. **AoE Burst Execution:** When the timer expires, an area-of-effect check runs instantaneously. Targets caught inside receive amplified multiplier damage.

### 5. Flat-File Serialization Parsing (`.save`)
Lightweight local persistence without heavyweight external JSON dependencies using stream-based delimiter parsing (`;`):
* Reads lines sequentially through `BufferedReader`.
* Differentiates header records (account profile, currencies, stage progress, pity status) from dynamic entity records (`HERO;<id>;<role>;...`).
* Reconstructs runtime hero instances via object polymorphism during loading.

### 6. Dynamic Scaling Matrix (Virtual Screen Mapping)
The CLI maps the original arena coordinates and boundaries onto an ASCII grid showing hero and enemy positions.

---

## 🎮 Core Game Mechanics

1. **Vanguard & Resonance System:**
   * **Vanguard (Slot 1):** Reserved exclusively for **Attacker** units. The primary hero controlled in the combat arena.
   * **Resonance Squad (Slots 2–5):** Filled by **Defender**, **Healer**, and **Support** units. They remain off-field and automatically trigger support skills periodically:
     * **Guardian:** Deploys a high-capacity flat shield damage buffer.
     * **Paladin:** Provides an Aegis thorns shield reflecting damage upon enemy contact.
     * **Cleric:** Fires an emergency burst heal when Vanguard HP drops below 80%.
     * **Druid:** Applies consistent Heal-over-Time (HoT) regeneration.
     * **Commander:** Triggers a War Cry empowering Vanguard attack power.
     * **Chronomancer:** Directly shaves active cooldown seconds off Vanguard skills.

2. **5 Distinct Attacker Subroles:**
   * **Blade Dancer:** High mobility and minimal skill cooldown for rapid slashes.
   * **Ranger:** High-multiplier precision long-range shots against the closest target.
   * **Berserker:** Attack multiplier escalates drastically as current HP depletes.
   * **Spellcaster:** Wide-radius area-of-effect elemental burst circles.
   * **Artillery:** Heavy cannon fire delivering massive target knockback.

---

## 🕹️ Control Scheme & Keybindings

| Key / Input | Context | Action / Function |
| :--- | :--- | :--- |
| **W** | Combat Arena | Move Up |
| **A** | Combat Arena | Move Left |
| **S** | Combat Arena | Move Down |
| **D** | Combat Arena | Move Right |
| **Q** | Combat Arena | Cast Vanguard Subrole Skill |
| **R** | Combat Arena | Cast Vanguard Ultimate Burst |
| **B** | Combat Arena | Trigger Boss Encounter (when creeps cleared) |
| **ESC** | Combat Arena | Retreat to Command Hub |
| **1 - 5 (Digits)** | Party / Combat | Direct Hero Slot Swapping |
| **Text commands** | Menus | Profile, gacha, party, training, and settings navigation |

In combat, each WASD press moves briefly; repeated key input while held continues movement. `X` also retreats to the hub.

---

## 🏗️ CLI Project Structure

```text
src/
├── App.java                 # CLI application entry point
├── engine/
│   ├── cli/                 # Terminal menus, ASCII arena, raw input
│   └── combat/              # Arena, state/input, combat loop, AI, resonance
├── model/                   # Heroes, enemies, AI, and gameplay skills
└── service/                 # Profiles, party, gacha, stages, and saves
```
