import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
public class Main {
    static Scanner scanner = new Scanner(System.in);
    static Random random = new Random();

    public static void main(String[] args) {
        Integer fixedWordIndex = parseFixedWordIndex(args);
        ArrayList<String> words = loadWords("words.txt");
        if (words.isEmpty()) {
            words.addAll(List.of("java", "string", "algorithm", "method", "array", "object"));
        }
        boolean play = true;
        while (play) {
            int difficulty = getDifficulty();
            String word = selectWord(words, fixedWordIndex).toLowerCase();
            ArrayList<Character> wordState = new ArrayList<>();
            ArrayList<Character> guessedLetters = new ArrayList<>();
            for (int i = 0; i < word.length(); i++) {
                wordState.add('_');
            }
            int wrongGuesses = 0;
            int maxAttempts = difficulty;
            boolean gaveUp = false;
            System.out.println("\n************************");
            System.out.println("Welcome to Java Hangman!");
            System.out.println("************************");
            while (wrongGuesses < maxAttempts && !isWordSolved(wordState)) {
                System.out.print(getHangmanArt(wrongGuesses, maxAttempts));
                System.out.println("\nWord: " + getWordProgress(wordState));
                System.out.println("Guessed letters: " + getGuessedLetters(guessedLetters));
                System.out.println("Attempts left: " + getRemainingAttempts(wrongGuesses, maxAttempts));
                System.out.print("\nGuess a letter (or ? for hint, ! to quit): ");
                if (!scanner.hasNext()) {
                    break;
                }
                String input = scanner.next().toLowerCase();
                if (input.equals("!")) {
                    giveUp(word);
                    gaveUp = true;
                    break;
                }
                if (input.equals("?")) {
                    getHint(word, wordState, guessedLetters);
                    continue;
                }
                if (!isValidGuess(input)) {
                    System.out.println("Enter only one letter!");
                    continue;
                }
                char guess = input.charAt(0);
                if (isAlreadyGuessed(guessedLetters, guess)) {
                    System.out.println("You already guessed this letter!");
                    continue;
                }
                guessedLetters.add(guess);
                if (word.indexOf(guess) >= 0) {
                    System.out.println("Correct guess!");
                    revealLetterInWord(word, wordState, guess);
                } else {
                    wrongGuesses++;
                    System.out.println("Wrong guess!");
                }
            }
            if (isWordSolved(wordState)) {
                System.out.println("YOU WIN!");
                System.out.println("The word was: " + word);
            } else if (!gaveUp && wrongGuesses >= maxAttempts) {
                System.out.print(getHangmanArt(maxAttempts, maxAttempts));
                System.out.println("GAME OVER!");
                System.out.println("The word was: " + word);
            }
            play = playAgain();
        }
        System.out.println("Thanks for playing!");
        scanner.close();
    }

    static Integer parseFixedWordIndex(String[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        try {
            int idx = Integer.parseInt(args[0]);
            return idx >= 0 ? idx : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static String selectWord(ArrayList<String> words, Integer fixedWordIndex) {
        if (fixedWordIndex != null) {
            return words.get(fixedWordIndex % words.size());
        }
        return getRandomWord(words);
    }

    static ArrayList<String> loadWords(String filePath) {
        ArrayList<String> words = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    words.add(line.trim());
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading words! Using default word list.");
        }
        return words;
    }

    static String getRandomWord(ArrayList<String> words) {
        return words.get(random.nextInt(words.size()));
    }

    static boolean isValidGuess(String input) {
        return input.length() == 1 && Character.isLetter(input.charAt(0));
    }

    static boolean isAlreadyGuessed(ArrayList<Character> guessedLetters, char guess) {
        return guessedLetters.contains(guess);
    }

    static int getRemainingAttempts(int wrong, int max) {
        return Math.max(0, max - wrong);
    }

    static String getGuessedLetters(ArrayList<Character> guessedLetters) {
        return guessedLetters.toString();
    }

    static String getWordProgress(ArrayList<Character> wordState) {
        StringBuilder result = new StringBuilder();
        for (char c : wordState) {
            result.append(c).append(" ");
        }
        return result.toString();
    }

    static boolean isWordSolved(ArrayList<Character> wordState) {
        return !wordState.contains('_');
    }

    static void revealLetterInWord(String word, ArrayList<Character> wordState, char letter) {
        for (int i = 0; i < word.length(); i++) {
            if (word.charAt(i) == letter) {
                wordState.set(i, letter);
            }
        }
    }

    static void getHint(String word, ArrayList<Character> wordState, ArrayList<Character> guessedLetters) {
        ArrayList<Integer> hiddenPositions = new ArrayList<>();
        for (int i = 0; i < word.length(); i++) {
            if (wordState.get(i) == '_') {
                hiddenPositions.add(i);
            }
        }
        if (hiddenPositions.isEmpty()) {
            System.out.println("No hints needed!");
            return;
        }
        int position = hiddenPositions.get(random.nextInt(hiddenPositions.size()));
        char hint = word.charAt(position);
        revealLetterInWord(word, wordState, hint);
        if (!guessedLetters.contains(hint)) {
            guessedLetters.add(hint);
        }
        System.out.println("Hint! The letter is: " + hint);
    }

    static void giveUp(String word) {
        System.out.println("You gave up!");
        System.out.println("The word was: " + word);
    }

    static boolean playAgain() {
        System.out.print("\nDo you want to play again? (yes/no): ");
        if (!scanner.hasNext()) {
            return false;
        }
        return scanner.next().equalsIgnoreCase("yes");
    }

    static int getDifficulty() {
        System.out.println("\nChoose difficulty:");
        System.out.println("1. Easy (10 attempts)");
        System.out.println("2. Medium (6 attempts)");
        System.out.println("3. Hard (4 attempts)");
        int choice;
        while (true) {
            System.out.print("Your choice: ");
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                if (choice >= 1 && choice <= 3) {
                    break;
                }
            } else if (scanner.hasNext()) {
                scanner.next();
            } else {
                return 6;
            }
            System.out.println("Invalid choice! Try again.");
        }
        return switch (choice) {
            case 1 -> 10;
            case 2 -> 6;
            case 3 -> 4;
            default -> 6;
        };
    }

    static int mapWrongGuessesToStage(int wrongGuesses, int maxAttempts) {
        if (wrongGuesses <= 0 || maxAttempts <= 0) {
            return 0;
        }
        if (wrongGuesses >= maxAttempts) {
            return 6;
        }
        int stage = (int) Math.ceil((wrongGuesses * 6.0) / maxAttempts);
        return Math.min(5, Math.max(1, stage));
    }

    static String getHangmanArt(int wrongGuesses, int maxAttempts) {
        int stage = mapWrongGuessesToStage(wrongGuesses, maxAttempts);
        return switch (stage) {
            case 0 -> """
                    
                    
                    
                    
                    """;
            case 1 -> """
                     o
                    
                    
                    """;
            case 2 -> """
                     o
                     |
                    
                    """;
            case 3 -> """
                     o
                    /|
                    
                    """;
            case 4 -> """
                     o
                    /|\\
                    
                    """;
            case 5 -> """
                     o
                    /|\\
                    /
                    """;
            default -> """
                     o
                    /|\\
                    / \\
                    """;
        };
    }
}
