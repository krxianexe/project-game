# project-game

Java Sudoku console game with selectable difficulty:
- Easy
- Medium
- Hard
- Extreme
- 16x16

## Features
- Per-difficulty timer limits.
- 3 lives total.
- `hint` command costs 1 life and reveals a correct cell.

## Run (VS Code / terminal)
```bash
javac src/SudokuGame.java
java -cp src SudokuGame
```

## Controls
- `set row col value`
- `hint`
- `quit`

For 16x16 mode, values `10-16` are entered as `A-G`.
