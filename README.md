# Hangman Game (Java Console Edition)

A modular console-based **Hangman** game written in Java. The program loads words from an external `words.txt` dictionary, supports three difficulty levels (**Easy**, **Medium**, **Hard**), provides in-game letter hints (`?`), early exit (`!`), ASCII hangman stage rendering, deterministic word selection via CLI index arguments for automated testing, and replayability (`yes`/`no`).

## Links: Presentation & Video Walkthrough

* **Presentation Slides:** [Open presentation](https://drive.google.com/file/d/1kRz_pXayzr-XBIXX9SWxYvTkNVflta7_/view?usp=sharing)
* **Video Walkthrough (20 min):** [Watch video](https://drive.google.com/file/d/1nT2on0O7E7oD1anomZ2sezRP7UAp05tp/view?usp=sharing)

---

## Project Overview

### Design & Architecture
The application is structured around modular helper methods in `src/Main.java` so that input validation, word loading, game state updates, rendering, and round control remain separated and easy to maintain:
* **Dictionary & Word Selection:** Reads candidate words from `words.txt` and selects either a deterministic word by 0-based CLI index (`args[0]`) or a random word when no index is provided.
* **Difficulty Configuration:** Maps user choices (`1` = Easy with 10 attempts, `2` = Medium with 6 attempts, `3` = Hard with 4 attempts) to allowed wrong guesses.
* **Turn Loop & Commands:** Processes single-letter guesses (case-insensitive), hint requests (`?`), quit requests (`!`), duplicate guesses, invalid inputs, and EOF/stream termination without crashing.
* **Visual Feedback & Replay:** Renders masked word progress, guessed letters, remaining attempts, ASCII hangman stages, win/loss/quit summaries, and an optional new round (`yes`/`no`).

### Challenges Encountered
* **Input Validation & Edge Cases:** Handling multi-character strings, numbers, punctuation, uppercase letters, already-guessed letters, and abrupt input stream endings (`EOF`) without wasting attempts or throwing exceptions.
* **Deterministic Automated Testing:** Random word selection makes automated `stdin`/`stdout` testing unpredictable, so deterministic 0-based index selection (`args[0]`) was added alongside `tests/input` and `tests/expected` fixtures.
* **Windows PowerShell & Git Workflow:** Adapting shell redirection (`Get-Content ... | java ... > ...`) to PowerShell and keeping the repository clean (`src`, `words.txt`, `tests`, `.gitignore`) while excluding IDE/build artifacts.

### Possible Improvements
* **Extract Dedicated Classes:** Split `Main.java` into separate classes (e.g., `DictionaryLoader`, `HangmanRenderer`, `GameEngine`, `Main`) as the codebase grows.
* **Category & Score Tracking:** Group words by topic/difficulty and track win streaks or hints used across rounds.
* **Automated Test Runner Script:** Add a PowerShell/shell script that runs all `tests/input/test*.txt` cases against `tests/expected/test*.txt` and reports pass/fail status automatically.

---

## Algorithms & Data Structures

* **`ArrayList<String>` (Word List):** Stores words loaded from `words.txt` with $O(1)$ indexed access (`words.get(index % words.size())`) for deterministic testing and uniform random selection during normal play.
* **`Set<Character>` / `LinkedHashSet<Character>` (Guessed Letters):** Tracks previously guessed letters in insertion order with fast membership checks so duplicate guesses are detected immediately without penalizing the player.
* **Character Array / Masked Progress (`char[]`):** Represents the currently revealed word state (`_` for unrevealed letters and actual characters for guessed ones), updating matching positions in a single pass over the target word.
* **Input Normalization & Validation:** Trims and lowercases user input, checks for special commands (`?`, `!`), and verifies that a standard guess is a single alphabetic letter (`a`–`z`) before mutating game state.
* **Fixed ASCII Stage Lookup:** Uses difficulty-aware stage indexing to render the hangman figure progressively as wrong guesses accumulate.

---

## Project Structure

```text
.
├── src/
│   └── Main.java
├── tests/
│   ├── input/
│   │   ├── test01.txt
│   │   └── ...
│   └── expected/
│       ├── test01.txt
│       └── ...
├── .gitignore
├── README.md
└── words.txt
```
