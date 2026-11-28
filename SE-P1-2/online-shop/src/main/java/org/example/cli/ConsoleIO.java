package org.example.cli;

import java.util.List;
import java.util.OptionalInt;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.IntConsumer;

public class ConsoleIO {

    private static final int EXIT_CHOICE = 0;

    private final Scanner scanner;

    public ConsoleIO(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt + ": ");
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        return readNumber(prompt, Integer::valueOf);
    }

    public long readLong(String prompt) {
        return readNumber(prompt, Long::valueOf);
    }

    public OptionalInt readOptionalInt(String prompt) {
        return readNumber(prompt + " (Enter to skip)", text -> text.isEmpty()
                ? OptionalInt.empty()
                : OptionalInt.of(Integer.parseInt(text)));
    }

    public boolean confirm(String prompt) {
        return readLine(prompt + " (y/n)").equalsIgnoreCase("y");
    }

    public <T> T chooseOption(String prompt, T[] options, Function<T, String> labelOf) {
        for (int i = 0; i < options.length; i++) {
            printLine((i + 1) + ". " + labelOf.apply(options[i]));
        }
        int optionNumber = readInt(prompt);
        if (optionNumber < 1 || optionNumber > options.length) {
            throw new IllegalArgumentException("Please choose one of the listed options");
        }
        return options[optionNumber - 1];
    }

    public void printLine(String message) {
        System.out.println(message);
    }

    public void printHeader(String title) {
        printLine("");
        printLine("=== " + title + " ===");
    }

    public void printList(List<String> items, String emptyMessage) {
        if (items.isEmpty()) {
            printLine(emptyMessage);
            return;
        }
        items.forEach(this::printLine);
    }

    public void printUnknownOption() {
        printLine("Unknown option.");
    }

    public void runAction(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            printLine("Error: " + e.getMessage());
        }
    }

    public void runMenu(Runnable printMenu, IntConsumer handleChoice) {
        while (true) {
            printMenu.run();
            int choice = readInt("Choice");
            if (choice == EXIT_CHOICE) {
                return;
            }
            runAction(() -> handleChoice.accept(choice));
        }
    }

    private <T> T readNumber(String prompt, Function<String, T> parser) {
        while (true) {
            String text = readLine(prompt);
            try {
                return parser.apply(text);
            } catch (NumberFormatException e) {
                printLine("Please enter a whole number.");
            }
        }
    }
}
