import java.util.*;

public class SudokuGame {
    private static final Scanner SCANNER = new Scanner(System.in);

    private enum Difficulty {
        EASY("Easy", 9, 12 * 60),
        MEDIUM("Medium", 9, 9 * 60),
        HARD("Hard", 9, 7 * 60),
        EXTREME("Extreme", 9, 5 * 60),
        GRID_16("16x16", 16, 15 * 60);

        final String label;
        final int size;
        final int timeLimitSeconds;

        Difficulty(String label, int size, int timeLimitSeconds) {
            this.label = label;
            this.size = size;
            this.timeLimitSeconds = timeLimitSeconds;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Sudoku Game (Java Console) ===");
        System.out.println("Rules: 3 lives, each hint costs 1 life.");

        Difficulty difficulty = chooseDifficulty();
        int[][] puzzle = getPuzzle(difficulty);
        int[][] solution = getSolution(difficulty);

        playGame(difficulty, puzzle, solution);
    }

    private static Difficulty chooseDifficulty() {
        while (true) {
            System.out.println("Choose difficulty:");
            System.out.println("1) Easy");
            System.out.println("2) Medium");
            System.out.println("3) Hard");
            System.out.println("4) Extreme");
            System.out.println("5) 16x16");
            System.out.print("Enter choice (1-5): ");

            String input = SCANNER.nextLine().trim();
            switch (input) {
                case "1": return Difficulty.EASY;
                case "2": return Difficulty.MEDIUM;
                case "3": return Difficulty.HARD;
                case "4": return Difficulty.EXTREME;
                case "5": return Difficulty.GRID_16;
                default:
                    System.out.println("Invalid choice. Try again.\n");
            }
        }
    }

    private static void playGame(Difficulty difficulty, int[][] puzzle, int[][] solution) {
        int size = difficulty.size;
        int boxSize = (int) Math.sqrt(size);
        int lives = 3;
        long start = System.currentTimeMillis();

        boolean[][] fixed = new boolean[size][size];
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                fixed[r][c] = puzzle[r][c] != 0;
            }
        }

        while (lives > 0) {
            long elapsed = (System.currentTimeMillis() - start) / 1000;
            long remaining = difficulty.timeLimitSeconds - elapsed;
            if (remaining <= 0) {
                System.out.println("\nTime is up! You lost.");
                return;
            }

            System.out.printf("\nDifficulty: %s | Grid: %dx%d | Lives: %d | Time left: %ds%n",
                    difficulty.label, size, size, lives, remaining);
            printBoard(puzzle);
            if (isSolved(puzzle, solution)) {
                System.out.println("Congratulations! You solved the puzzle.");
                return;
            }

            System.out.println("Commands:");
            System.out.println("- set row col value   (example: set 1 3 9)");
            System.out.println("- hint                (costs 1 life)");
            System.out.println("- quit");
            System.out.print("Enter command: ");

            String line = SCANNER.nextLine().trim();
            if (line.equalsIgnoreCase("quit")) {
                System.out.println("Thanks for playing!");
                return;
            }

            if (line.equalsIgnoreCase("hint")) {
                if (lives <= 0) {
                    continue;
                }
                int[] hintCell = findHintCell(puzzle, solution);
                if (hintCell == null) {
                    System.out.println("No hint needed. Puzzle is complete!");
                    continue;
                }
                lives--;
                puzzle[hintCell[0]][hintCell[1]] = solution[hintCell[0]][hintCell[1]];
                System.out.printf("Hint used at row %d, col %d. Life -1.%n", hintCell[0] + 1, hintCell[1] + 1);
                continue;
            }

            String[] parts = line.split("\\s+");
            if (parts.length != 4 || !parts[0].equalsIgnoreCase("set")) {
                System.out.println("Invalid command format.");
                continue;
            }

            try {
                int row = Integer.parseInt(parts[1]) - 1;
                int col = Integer.parseInt(parts[2]) - 1;
                int val = parseValue(parts[3], size);

                if (row < 0 || row >= size || col < 0 || col >= size) {
                    System.out.println("Row/col out of range.");
                    continue;
                }
                if (fixed[row][col]) {
                    System.out.println("You cannot edit a fixed cell.");
                    continue;
                }
                if (val < 1 || val > size) {
                    System.out.println("Value out of range.");
                    continue;
                }

                if (!isMoveLegal(puzzle, row, col, val, boxSize)) {
                    lives--;
                    System.out.println("Illegal move. Life -1.");
                    continue;
                }

                if (solution[row][col] != val) {
                    lives--;
                    System.out.println("Incorrect value. Life -1.");
                    continue;
                }

                puzzle[row][col] = val;
                System.out.println("Move accepted.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid numbers in command.");
            }
        }

        System.out.println("\nNo lives left. Game over!");
    }

    private static int parseValue(String token, int size) {
        if (size == 16) {
            if (token.length() == 1) {
                char ch = Character.toUpperCase(token.charAt(0));
                if (ch >= '1' && ch <= '9') {
                    return ch - '0';
                }
                if (ch >= 'A' && ch <= 'G') {
                    return 10 + (ch - 'A');
                }
            }
            throw new NumberFormatException("Invalid 16x16 value");
        }
        return Integer.parseInt(token);
    }

    private static boolean isMoveLegal(int[][] board, int row, int col, int value, int boxSize) {
        for (int i = 0; i < board.length; i++) {
            if (i != col && board[row][i] == value) return false;
            if (i != row && board[i][col] == value) return false;
        }

        int boxRowStart = (row / boxSize) * boxSize;
        int boxColStart = (col / boxSize) * boxSize;
        for (int r = boxRowStart; r < boxRowStart + boxSize; r++) {
            for (int c = boxColStart; c < boxColStart + boxSize; c++) {
                if ((r != row || c != col) && board[r][c] == value) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int[] findHintCell(int[][] puzzle, int[][] solution) {
        for (int r = 0; r < puzzle.length; r++) {
            for (int c = 0; c < puzzle.length; c++) {
                if (puzzle[r][c] == 0) {
                    return new int[]{r, c};
                }
            }
        }
        return null;
    }

    private static boolean isSolved(int[][] puzzle, int[][] solution) {
        for (int r = 0; r < puzzle.length; r++) {
            for (int c = 0; c < puzzle.length; c++) {
                if (puzzle[r][c] != solution[r][c]) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void printBoard(int[][] board) {
        int size = board.length;
        int boxSize = (int) Math.sqrt(size);

        for (int r = 0; r < size; r++) {
            if (r > 0 && r % boxSize == 0) {
                System.out.println("-".repeat(size * 3 + boxSize - 1));
            }
            for (int c = 0; c < size; c++) {
                if (c > 0 && c % boxSize == 0) {
                    System.out.print("| ");
                }
                System.out.print(formatCell(board[r][c], size) + " ");
            }
            System.out.println();
        }
    }

    private static String formatCell(int val, int size) {
        if (val == 0) return ".";
        if (size == 16 && val >= 10) {
            return String.valueOf((char) ('A' + (val - 10)));
        }
        return Integer.toString(val);
    }

    private static int[][] getPuzzle(Difficulty difficulty) {
        if (difficulty == Difficulty.GRID_16) {
            return copyBoard(PUZZLE_16);
        }
        return switch (difficulty) {
            case EASY -> copyBoard(PUZZLE_EASY);
            case MEDIUM -> copyBoard(PUZZLE_MEDIUM);
            case HARD -> copyBoard(PUZZLE_HARD);
            case EXTREME -> copyBoard(PUZZLE_EXTREME);
            default -> throw new IllegalStateException("Unexpected value: " + difficulty);
        };
    }

    private static int[][] getSolution(Difficulty difficulty) {
        if (difficulty == Difficulty.GRID_16) {
            return copyBoard(SOLUTION_16);
        }
        return copyBoard(SOLUTION_9);
    }

    private static int[][] copyBoard(int[][] src) {
        int[][] result = new int[src.length][src[0].length];
        for (int i = 0; i < src.length; i++) {
            System.arraycopy(src[i], 0, result[i], 0, src[i].length);
        }
        return result;
    }

    private static final int[][] SOLUTION_9 = {
            {5,3,4,6,7,8,9,1,2},
            {6,7,2,1,9,5,3,4,8},
            {1,9,8,3,4,2,5,6,7},
            {8,5,9,7,6,1,4,2,3},
            {4,2,6,8,5,3,7,9,1},
            {7,1,3,9,2,4,8,5,6},
            {9,6,1,5,3,7,2,8,4},
            {2,8,7,4,1,9,6,3,5},
            {3,4,5,2,8,6,1,7,9}
    };

    private static final int[][] PUZZLE_EASY = {
            {5,3,0,6,7,8,9,1,2},
            {6,7,2,1,9,5,3,4,8},
            {1,9,8,3,4,2,5,6,7},
            {8,5,9,7,6,1,4,2,3},
            {4,2,6,8,5,3,7,9,1},
            {7,1,3,9,2,4,8,5,6},
            {9,6,1,5,3,7,2,8,4},
            {2,8,7,4,1,9,6,3,5},
            {3,4,5,2,8,6,1,7,9}
    };

    private static final int[][] PUZZLE_MEDIUM = {
            {5,3,0,6,7,8,0,1,2},
            {6,7,2,1,9,0,3,4,8},
            {1,9,8,3,0,2,5,6,7},
            {8,5,9,7,6,1,4,2,3},
            {4,2,0,8,5,3,7,0,1},
            {7,1,3,9,2,4,8,5,6},
            {9,6,1,5,3,7,2,8,4},
            {2,8,7,4,1,9,6,3,0},
            {3,0,5,2,8,6,1,7,9}
    };

    private static final int[][] PUZZLE_HARD = {
            {5,0,0,6,0,8,0,1,2},
            {6,7,2,0,9,0,3,0,8},
            {1,9,8,3,0,2,0,6,7},
            {0,5,9,7,0,1,4,2,0},
            {4,0,6,0,5,0,7,9,1},
            {7,1,0,9,2,4,8,0,6},
            {9,6,1,0,3,7,0,8,4},
            {2,0,7,4,1,9,6,3,0},
            {3,4,0,2,0,6,1,0,9}
    };

    private static final int[][] PUZZLE_EXTREME = {
            {0,0,0,6,0,8,0,0,2},
            {0,7,0,0,9,0,0,0,8},
            {1,0,8,0,0,2,0,6,0},
            {0,5,0,7,0,0,4,0,0},
            {4,0,0,0,5,0,0,0,1},
            {0,1,0,0,2,4,0,0,6},
            {9,0,1,0,0,0,0,8,0},
            {0,0,7,0,1,0,0,3,0},
            {0,4,0,0,0,6,1,0,9}
    };

    private static final int[][] SOLUTION_16 = {
            {1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16},
            {5,6,7,8,9,10,11,12,13,14,15,16,1,2,3,4},
            {9,10,11,12,13,14,15,16,1,2,3,4,5,6,7,8},
            {13,14,15,16,1,2,3,4,5,6,7,8,9,10,11,12},
            {2,3,4,1,6,7,8,5,10,11,12,9,14,15,16,13},
            {6,7,8,5,10,11,12,9,14,15,16,13,2,3,4,1},
            {10,11,12,9,14,15,16,13,2,3,4,1,6,7,8,5},
            {14,15,16,13,2,3,4,1,6,7,8,5,10,11,12,9},
            {3,4,1,2,7,8,5,6,11,12,9,10,15,16,13,14},
            {7,8,5,6,11,12,9,10,15,16,13,14,3,4,1,2},
            {11,12,9,10,15,16,13,14,3,4,1,2,7,8,5,6},
            {15,16,13,14,3,4,1,2,7,8,5,6,11,12,9,10},
            {4,1,2,3,8,5,6,7,12,9,10,11,16,13,14,15},
            {8,5,6,7,12,9,10,11,16,13,14,15,4,1,2,3},
            {12,9,10,11,16,13,14,15,4,1,2,3,8,5,6,7},
            {16,13,14,15,4,1,2,3,8,5,6,7,12,9,10,11}
    };

    private static final int[][] PUZZLE_16 = {
            {1,0,3,4,5,6,7,0,9,10,0,12,13,14,0,16},
            {0,6,7,8,9,0,11,12,13,14,15,0,1,0,3,4},
            {9,10,0,12,13,14,0,16,1,0,3,4,5,6,0,8},
            {13,14,15,0,1,2,3,0,5,6,7,8,0,10,11,12},
            {2,3,4,0,6,7,8,5,0,11,12,9,14,15,16,0},
            {6,0,8,5,10,11,12,9,14,15,0,13,2,3,4,1},
            {10,11,12,9,0,15,16,13,2,3,4,0,6,7,8,5},
            {0,15,16,13,2,3,0,1,6,7,8,5,10,11,12,0},
            {3,4,1,2,7,0,5,6,11,12,9,10,15,16,0,14},
            {7,8,5,0,11,12,9,10,15,0,13,14,3,4,1,2},
            {11,0,9,10,15,16,13,0,3,4,1,2,7,8,5,6},
            {15,16,13,14,3,4,1,2,0,8,5,6,11,12,9,0},
            {4,1,2,3,8,5,0,7,12,9,10,11,16,13,14,15},
            {8,5,0,7,12,9,10,11,16,13,14,0,4,1,2,3},
            {12,9,10,11,16,0,14,15,4,1,2,3,8,5,6,0},
            {16,13,14,15,0,1,2,3,8,5,6,7,0,9,10,11}
    };
}
