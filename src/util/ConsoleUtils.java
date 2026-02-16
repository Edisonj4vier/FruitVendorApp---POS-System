package util;

public class ConsoleUtils {
    private static final int WIDTH = 60;
    private static final String SEPARATOR = "-".repeat(WIDTH);
    private static final String DIVIDER = "-".repeat(WIDTH);

    private ConsoleUtils() {}

    /** Prints a prominent header with double borders. */
    public static void printHeader(String title) {
        System.out.println(SEPARATOR);

        int padding = Math.max(0, (WIDTH - title.length()) / 2);
        System.out.println(" ".repeat(padding) + title);
        System.out.println(SEPARATOR);
    }

    /** Prints a section divider with a label. */
    public static void printSection(String title){
        System.out.println("\n" + DIVIDER);
        System.out.println(" " + title.toUpperCase());
        System.out.println(DIVIDER);
    }

    /** Prints a simple horizontal divider line. */
    public static void printDivider() {
        System.out.println(DIVIDER);
    }

    /** Prints a blank line. */
    public static void blank(){
        System.out.println();
    }
}
