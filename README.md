# Elden World

Elden Word is a console-based turn-based RPG written in Java. I built it to explore object-oriented design, recursion, testing, file I/O, and interactions between multiple game systems in a project that was more substantial than a collection of isolated programming exercises.

The game is inspired by *Elden Ring*: the player chooses a character class, fights a sequence of bosses, collects loot, and uses class-specific abilities while working toward completing a full run.

## Features

- Four playable classes: Barbarian, Mage, Rogue, and Engineer
- Class-specific stats and special abilities
- Turn-based player and enemy combat
- Critical hits, dodging, defending, and status-style combat effects
- Recursive multi-hit combo attacks
- Recursive linked action tracking for combat events
- Five boss encounters with distinct stats and dialogue
- Malenia second-phase encounter
- Inventory and loot system
- Item-based combat bonuses
- Boss selection and progression
- End-of-run summary written to a text file
- Automated unit tests with JUnit 5

## Character Classes

Each class has different strengths and a distinct special ability:

| Class | Role | Special ability |
| --- | --- | --- |
| Barbarian | High physical damage | Performs a powerful strike |
| Mage | Magic-focused attacker | Restores health |
| Rogue | High speed and evasion | Avoids incoming attacks temporarily |
| Engineer | Defensive specialist | Negates incoming damage temporarily |

## Design

The project is divided into packages for gameplay, characters, equipment, utilities, and tests.

```text
main
  +-- Client
  +-- Action

characters
  +-- CharacterClass
  +-- GameCharacter
  +-- Barbarian
  +-- Mage
  +-- Rogue
  +-- Engineer

equipment
  +-- Inventory
  +-- Item

util
  +-- CombatUtils
  +-- LinkedAction
  +-- RunSummary
```

### Recursion

Recursion is used in two different parts of the project.

`GameCharacter.comboAttack(...)` recursively executes the remaining hits in a multi-hit combo until the base case is reached.

`LinkedAction` represents a linked sequence of combat events. Each node stores one action and references the next node, allowing operations on the chain to be expressed recursively.

### Inventory and progression

Boss victories award items which are stored in an `Inventory`. Item power contributes to combat calculations through a capped bonus, allowing progression to matter without letting loot overwhelm the base character stats.

### Persistence

At the end of a run, `RunSummary` writes a plain-text summary containing information such as the player's class, remaining health, bosses defeated, last boss defeated, cause of defeat where applicable, and collected items.

## Project Structure

```text
elden-word/
├── src/
│   ├── characters/
│   ├── equipment/
│   ├── main/
│   ├── tests/
│   └── util/
├── lib/
│   └── junit-platform-console-standalone-1.7.2.jar
├── RUN_TESTS_MAC_LINUX.sh
├── RUN_TESTS_WINDOWS.bat
└── README.md
```

## Getting Started

### Requirements

- Java 17 or later

### Compile

On macOS or Linux:

```bash
mkdir -p bin
javac -d bin $(find src -path 'src/tests' -prune -o -name '*.java' -print)
```

### Run

```bash
java -cp bin main.Client
```

## Testing

The repository contains **16 JUnit 5 tests** covering areas including:

- character damage and healing
- inventory behaviour
- recursive linked actions
- combat utility behaviour
- run-summary file creation

On macOS or Linux:

```bash
./RUN_TESTS_MAC_LINUX.sh
```

On Windows:

```bat
RUN_TESTS_WINDOWS.bat
```

At the time this repository was prepared, all 16 tests passed successfully.

## What I Learned

This project pushed me to think about how separate systems interact over the lifetime of an application. Combat, character state, inventory, recursion, persistence, and input handling all have to work together rather than independently.

The recursive structures were particularly useful for improving my understanding of base cases and recursive state. The project also gave me more experience debugging behaviour spread across multiple classes and writing tests around game logic.

## Author

**Clarence Tan**  
Software Technology & Cybersecurity student at Macquarie University

- [GitHub](https://github.com/tanouvelle)
- [LinkedIn](https://www.linkedin.com/in/clarence-tan-it/)

## Disclaimer

This is a non-commercial programming project inspired by *Elden Ring*. It is not affiliated with or endorsed by FromSoftware or Bandai Namco Entertainment.
