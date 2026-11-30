import java.io.Serializable;

/**
 * Represents one club-owned boat, including its purchase price and the
 * maintenance expenses recorded for it. Boat objects can be serialized so
 * the fleet can be saved between runs.
 */
public class Boat implements Serializable {
    /** Serialization for csv files*/
    private static final long serialVersionUID = 1L;

    /** The kind of boat. */
    private BoatType type;
    /** The boat's name. */
    private String name;
    /** The year the boat was manufactured. */
    private int year;
    /** The boat's make or model. */
    private String makeModel;
    /** The boat's length in feet. */
    private int length;
    /** The purchase price in dollars. */
    private double purchasePrice;
    /** The accumulated maintenance expenses in dollars. */
    private double expenses;

    /**
     * Creates a boat with its supplied details and zero maintenance expenses.
     *
     * @param type sailing or power
     * @param name the boat's name
     * @param year year of manufacture
     * @param makeModel the make or model
     * @param length length in feet
     * @param purchasePrice purchase price in dollars
     */
    public Boat(BoatType type, String name, int year, String makeModel,
                int length, double purchasePrice) {
        this.type = type;
        this.name = name;
        this.year = year;
        this.makeModel = makeModel;
        this.length = length;
        this.purchasePrice = purchasePrice;
        this.expenses = 0.0;
    }

    /**
     * Gets the name used to identify the boat.
     * @return the boat's name
     */
    public String getName() { return name; }
    /**
     * Gets the price paid for the boat.
     * @return the purchase price in dollars
     */
    public double getPurchasePrice() { return purchasePrice; }
    /**
     * Gets the recorded maintenance spending.
     * @return the total maintenance expenses in dollars
     */
    public double getExpenses() { return expenses; }

    /**
     * Adds an approved amount to the boat's maintenance expenses.
     * The caller is responsible for checking the remaining budget first.
     *
     * @param amount the approved expense in dollars
     */
    public void addExpense(double amount) {
        expenses += amount;
    }

    /** @return a formatted row containing the boat's details and expenses */
    @Override
    public String toString() {
        return String.format("    %-7s %-20s %4d %-10s %3d' : Paid $ %9.2f : Spent $ %8.2f",
                type, name, year, makeModel, length, purchasePrice, expenses);
    }
}
