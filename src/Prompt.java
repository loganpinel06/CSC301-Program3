//Foundation AI Generated
//Personally, went through to understand and tweak

import java.util.Scanner;

//Small helper for reading user input in the terminal.
//Every question shows a default in [brackets]; pressing Enter accepts it.
//Invalid input is explained and asked again instead of crashing the program.
public final class Prompt {
    private final Scanner scanner;

    public Prompt(Scanner scanner) {
        this.scanner = scanner;
    }

    //asks for a whole number from min to max
    public int readInt(String question, int defaultValue, int min, int max) {
        while (true) {
            String line = readLine(question + " [" + defaultValue + "]: ");
            if (line.isEmpty()) {
                return defaultValue;
            }
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  \"" + line + "\" isn't a whole number.");
            }
        }
    }

    //asks for any whole number that fits in a long (used for random seeds)
    public long readLong(String question, long defaultValue) {
        while (true) {
            String line = readLine(question + " [" + defaultValue + "]: ");
            if (line.isEmpty()) {
                return defaultValue;
            }
            try {
                return Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.println("  \"" + line + "\" isn't a whole number.");
            }
        }
    }

    //asks a yes/no question; accepts y, yes, n, no (any capitalization)
    public boolean readYesNo(String question, boolean defaultValue) {
        while (true) {
            String line = readLine(question + (defaultValue ? " [Y/n]: " : " [y/N]: ")).toLowerCase();
            if (line.isEmpty()) {
                return defaultValue;
            }
            if (line.equals("y") || line.equals("yes")) {
                return true;
            }
            if (line.equals("n") || line.equals("no")) {
                return false;
            }
            System.out.println("  Please answer y or n.");
        }
    }

    //prints the question and returns the trimmed answer ("" if the user just pressed Enter).
    //If input ends (Ctrl+D, or a closed pipe) there is nothing left to ask, so the program exits.
    public String readLine(String question) {
        System.out.print(question);
        if (!scanner.hasNextLine()) {
            System.out.println();
            System.out.println("Input closed, exiting.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }
}
