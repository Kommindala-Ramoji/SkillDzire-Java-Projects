# Virtual Pet Simulator

A pure Java SE desktop application built with **Java Swing** that lets you adopt and care for a virtual **Dog**, **Cat**, or **Bird** in real time. Designed cleanly around the four pillars of Object-Oriented Programming (**Encapsulation**, **Abstraction**, **Inheritance**, and **Polymorphism**) with zero external dependencies.

---

## Features

- **Pet Adoption Screen (`PetSelectionPanel`)** — Interactive species cards for **Dog**, **Cat**, and **Bird** with trait summaries, ASCII previews, and validated pet naming.
- **Live Habitat & ASCII Art (`GamePanel`)** — Dynamic species-specific ASCII illustrations and mood reactions that adapt to the pet's current `PetState` (`HAPPY`, `NEUTRAL`, `HUNGRY`, `SAD`, `TIRED`, `RAN_AWAY`).
- **Color-Coded Vital Bars** — Custom-rendered `JProgressBar` indicators for **Hunger** (red, lower is better), **Happiness** (amber/gold), and **Energy** (blue).
- **Real-Time Auto-Decay** — Powered by `javax.swing.Timer`, stats naturally evolve every 2.5 seconds unless you **Feed**, **Play**, or **Rest** with your companion.
- **Timestamped Activity Log** — Auto-scrolling event feed tracking care actions, stat changes, and mood alerts.
- **Game Over & Re-Adoption (`GameOverPanel`)** — Displays survival statistics and runaway cause when hunger reaches `100` or happiness drops to `0`, with one-click reset via **Adopt New Pet**.

---

## OOP Architecture Overview

| OOP Pillar | Implementation in Project |
| :--- | :--- |
| **Encapsulation** | `Pet` keeps `name`, `hunger`, `happiness`, and `energy` `private`, exposing read-only getters and bounded mutators (`adjustHunger`, `adjustHappiness`, `adjustEnergy`) clamped strictly within `[0, 100]`. |
| **Abstraction** | `Pet` is an `abstract` class defining common lifecycle rules (`feed()`, `play()`, `rest()`, `tick()`, `getState()`) while declaring `abstract` methods `react()`, `getAsciiArt()`, and `getSpecies()` for subclasses to fulfill. |
| **Inheritance** | `Dog`, `Cat`, and `Bird` extend `Pet`, inheriting vital management and state evaluation while customizing species-specific decay rates and care bonuses. |
| **Polymorphism** | `PetManager` and `GamePanel` operate exclusively on a `Pet` reference—calling `pet.react()`, `pet.getAsciiArt()`, `pet.feed()`, `pet.play()`, and `pet.rest()` dispatches dynamically to the adopted concrete subclass. |

---

## Project Structure

```text
VirtualPetSimulator/
├── .gitignore
├── README.md
└── src/
    └── main/
        └── java/
            └── com/
                └── skilldezire/
                    └── virtualpet/
                        ├── VirtualPetSimulator.java
                        ├── model/
                        │   ├── Bird.java
                        │   ├── Cat.java
                        │   ├── Dog.java
                        │   ├── Pet.java
                        │   └── PetState.java
                        ├── service/
                        │   └── PetManager.java
                        └── ui/
                            ├── GameFrame.java
                            ├── GameOverPanel.java
                            ├── GamePanel.java
                            └── PetSelectionPanel.java
```

---

## How to Compile and Run

### Prerequisites
- **Java Development Kit (JDK) 8 or newer** (pure Java SE, no external libraries or build tools required).

### Compile

From the `VirtualPetSimulator` root directory:

**Windows (PowerShell):**
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$sources = Get-ChildItem -Path src\main\java -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $sources
```

**macOS / Linux:**
```bash
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
```

### Run

```bash
java -cp out com.skilldezire.virtualpet.VirtualPetSimulator
```

---

## Gameplay Tips

- **Hunger** rises slowly over time (`0` = full, `100` = starving). Feed your pet before Hunger hits `70` to avoid extra happiness loss.
- **Play** boosts Happiness significantly, but consumes Energy and increases Hunger.
- **Rest** restores Energy—if Energy falls below `15`, your pet will refuse to play until rested.
- **Game Over** occurs if Hunger reaches `100` or Happiness drops to `0`.
