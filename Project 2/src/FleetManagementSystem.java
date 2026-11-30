import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Runs the console menu for the club's fleet. It loads boats from a CSV file
 * or saved database, handles user requests, and saves the fleet on exit.
 */
public class FleetManagementSystem {

    /** Menu option to print the fleet's boat records*/
    private static final char PRINT_COMMAND     = 'p';
    /** Menu option to add a boat to the fleet*/
    private static final char ADD_COMMAND       = 'a';
    /** Menu option to spend on a boat maintenance*/
    private static final char EXPENSE_COMMAND   = 'e';
    /** Menu option to remove a boat from the fleet' records*/
    private static final char REMOVE_COMMAND    = 'r';
    /** Menu option to exit the program. */
    private static final char SENTINEL_COMMAND  = 'x';
    /** Constant for exception handling*/
    private static final int ERROR_VALUE        = -1;


    /**
     * Loads the fleet and runs the menu until the user exits. If a filename is
     * supplied, it loads that CSV file; otherwise it loads FleetData.db.
     *
     * @param args optional command-line arguments; the first is the CSV filename
     */
    public static void main(String[] args) {
        ArrayList<Boat> fleet;
        if (args.length > 0) {
            fleet = readCsv(args[0]);
        } else {
            fleet = readDatabase();
        }
        if (fleet == null) {
            return;
        }

        Scanner keyboard = new Scanner(System.in);
        System.out.println("Welcome to the Fleet Management System");
        System.out.println("--------------------------------------");
        char choice = ' ';
        while (choice != SENTINEL_COMMAND) {
            System.out.print("\n(P)rint, (A)dd, (R)emove, (E)xpense, e(X)it : ");
            String input = keyboard.nextLine().trim().toLowerCase();
            if (input.length() == 1) {
                choice = input.charAt(0);
            } else {
                choice = ' ';
            }
            switch (choice) {
                case PRINT_COMMAND:
                    printFleet(fleet);
                    break;
                case ADD_COMMAND:
                    System.out.print("Please enter the new boat CSV data          : ");
                    fleet.add(makeBoat(keyboard.nextLine()));
                    break;
                case REMOVE_COMMAND: {
                    System.out.print("Which boat do you want to remove?           : ");
                    String name = keyboard.nextLine();
                    int index = findBoat(fleet, name);
                    if (index == ERROR_VALUE) {
                        System.out.println("Cannot find boat " + name);
                    } else {
                        fleet.remove(index);
                    }
                    break;
                }
                case EXPENSE_COMMAND: {
                    System.out.print("Which boat do you want to spend on?         : ");
                    String name = keyboard.nextLine();
                    int index = findBoat(fleet, name);
                    if (index == ERROR_VALUE) {
                        System.out.println("Cannot find boat " + name);
                    } else {
                        Boat boat = fleet.get(index);
                        System.out.print("How much do you want to spend?              : ");
                        double amount = Double.parseDouble(keyboard.nextLine());
                        double remaining = boat.getPurchasePrice() - boat.getExpenses();
                        if (amount < 0) {
                            System.out.println("The expense cannot be negative.");
                        } else if (amount <= remaining) {
                            boat.addExpense(amount);
                            System.out.printf("Expense authorized, $%.2f spent.%n", boat.getExpenses());
                        } else {
                            System.out.printf("Expense not permitted, only $%.2f left to spend.%n", remaining);
                        }
                    }
                    break;
                }
                case SENTINEL_COMMAND:
                    break;
                default:
                    System.out.println("Invalid menu option, try again");
                    break;
            }
        }
        saveDatabase(fleet);
        System.out.println("\nExiting the Fleet Management System");
    }

    /**
     * Creates a boat from a correctly formatted six-field CSV record. The
     * fields are type, name, year, make/model, length, and purchase price.
     *
     * @param line the comma-separated boat details
     * @return a new boat with zero maintenance expenses
     */
    public static Boat makeBoat(String line) {
        String[] fields = line.split(",");
        BoatType type = BoatType.valueOf(fields[0].trim().toUpperCase());
        String name = fields[1].trim();
        int year = Integer.parseInt(fields[2].trim());
        String makeModel = fields[3].trim();
        int length = Integer.parseInt(fields[4].trim());
        double price = Double.parseDouble(fields[5].trim());
        return new Boat(type, name, year, makeModel, length, price);
    }

    /**
     * Searches the fleet for the first boat with the given name, ignoring case.
     *
     * @param fleet the boats to search
     * @param name the requested boat name
     * @return the matching index, or -1 when no boat is found
     */
    public static int findBoat(ArrayList<Boat> fleet, String name) {
        for (int i = 0; i < fleet.size(); i++) {
            if (fleet.get(i).getName().equalsIgnoreCase(name.trim())) {
                return i;
            }
        }
        return ERROR_VALUE;
    }

    /**
     * Prints each boat followed by total purchase prices and expenses.
     *
     * @param fleet the boats to include in the report
     */
    public static void printFleet(ArrayList<Boat> fleet) {
        double totalPaid = 0.0;
        double totalSpent = 0.0;
        System.out.println("\nFleet report:");
        for (int i = 0; i < fleet.size(); i++) {
            Boat boat = fleet.get(i);
            System.out.println(boat);
            totalPaid += boat.getPurchasePrice();
            totalSpent += boat.getExpenses();
        }
        System.out.printf("    %-47s : Paid $ %9.2f : Spent $ %8.2f%n", "Total", totalPaid, totalSpent);
    }

    /**
     * Reads correctly formatted boat records from a CSV file. Blank lines are
     * skipped. If the file cannot be read, an error is displayed.
     *
     * @param filename path to the starting CSV file
     * @return the loaded fleet, or null if the file could not be read
     */
    public static ArrayList<Boat> readCsv(String filename) {
        ArrayList<Boat> fleet = new ArrayList<Boat>();
        try {
            Scanner inputFile = new Scanner(new File(filename));
            while (inputFile.hasNextLine()) {
                String line = inputFile.nextLine();
                if (!line.trim().isEmpty()) {
                    fleet.add(makeBoat(line));
                }
            }
            inputFile.close();
            return fleet;
        } catch (IOException e) {
            System.out.println("Could not read CSV file: " + filename);
            return null;
        }
    }

    /**
     * Reads the serialized fleet from FleetData.db in the working directory.
     * An error is displayed if the saved data cannot be read.
     *
     * @return the restored fleet, or null if it could not be read
     */
    public static ArrayList<Boat> readDatabase() {
        try {
            ObjectInputStream input = new ObjectInputStream(new FileInputStream("FleetData.db"));
            Object saved = input.readObject();
            input.close();
            ArrayList<Boat> fleet = (ArrayList<Boat>) saved;
            return fleet;
        } catch (IOException e) {
            System.out.println("Could not read FleetData.db. Run first with a CSV filename.");
        } catch (ClassNotFoundException e) {
            System.out.println("Could not read the saved boat data.");
        }
        return null;
    }

    /**
     * Serializes the fleet to FleetData.db in the working directory. An error
     * is displayed if the file cannot be written.
     *
     * @param fleet the boats and expenses to save
     */
    public static void saveDatabase(ArrayList<Boat> fleet) {
        try {
            ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream("FleetData.db"));
            output.writeObject(fleet);
            output.close();
        } catch (IOException e) {
            System.out.println("Could not save FleetData.db: " + e.getMessage());
        }
    }
}
