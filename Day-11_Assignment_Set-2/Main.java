
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);

    // Calculate electricity charges using four slabs
    public static double calculateEnergyCharge(int units) {

        double amount = 0;

        if (units <= 100) {
            amount = units * 2;
        } else if (units <= 200) {
            amount = (100 * 2) + (units - 100) * 3;
        } else if (units <= 400) {
            amount = (100 * 2) + (100 * 3)
                    + (units - 200) * 5;
        } else {
            amount = (100 * 2) + (100 * 3)
                    + (200 * 5) + (units - 400) * 7;
        }
        return amount;
    }

    // Get fixed charge using switch expression
    public static double getFixedCharge(String category) {

        return switch (category.toLowerCase()) {
            case "domestic" -> 50;
            case "commercial" -> 150;
            case "industrial" -> 300;
            default -> {
                System.out.println("Invalid category!");
                yield 0;
            }
        };
    }

    // Calculate final bill
    public static double calculateBill(int units, String category, boolean latePayment, boolean onlinePayment) {

        double energyCharge = calculateEnergyCharge(units);
        double fixedCharge = getFixedCharge(category);
        double surcharge = latePayment ? energyCharge * 0.05 : 0;
        double rebate = onlinePayment ? energyCharge * 0.02 : 0;

        // Operator precedence:
        // Multiplication (*) is evaluated before addition (+)
        // and subtraction (-).
        double total = energyCharge + fixedCharge + surcharge - rebate;
        return total;
    }

    // Generate 12-month statement using for loop
    public static void generateStatement(int monthlyUnits) {

        System.out.println("\n------ 12 MONTH ELECTRICITY STATEMENT ------");
        for (int month = 1; month <= 12; month++) {
            double bill = calculateEnergyCharge(monthlyUnits);
            System.out.printf("Month %2d | Units: %4d | Bill: Rs. %.2f%n", month, monthlyUnits, bill);
        }
    }

    // Read meter readings using do-while loop
    public static void readMeterReadings() {

        int reading;
        int totalUnits = 0;

        do {
            System.out.print("Enter meter units (0 to stop): ");
            reading = sc.nextInt();

            if (reading > 0) {
                totalUnits += reading;
            } else if (reading < 0) {
                System.out.println("Invalid reading!");
            }

        } while (reading != 0);

        System.out.println("Total recorded units: " + totalUnits);
    }

    // Demonstrate primitive casting issues
    public static void demonstrateCasting() {

        System.out.println("\n------ PRIMITIVE CASTING ------");
        // 1. Integer division issue
        int a = 5;
        int b = 2;

        double wrongDivision = a / b;
        double correctDivision = (double) a / b;

        System.out.println("Wrong division: " + wrongDivision);
        System.out.println("Correct division: " + correctDivision);

        // 2. Integer overflow
        int max = Integer.MAX_VALUE;
        System.out.println("Overflow result: " + (max + 1));
        long correctValue = (long) Integer.MAX_VALUE + 1;
        System.out.println("Correct long result: " + correctValue);

        // 3. Double to int conversion
        double price = 99.99;
        int wrongPrice = (int) price;
        System.out.println("Double to int: " + wrongPrice);

        // Correct handling using Math.round()
        long correctPrice = Math.round(price);
        System.out.println("Rounded price: " + correctPrice);
    }

    public static void main(String[] args) {

        System.out.println("===== UTILITY BILLING CALCULATOR =====");

        System.out.print("Enter consumer name: ");
        sc.nextLine();

        System.out.print("Enter consumer category: ");
        String category = sc.nextLine();

        System.out.print("Enter consumed units: ");
        int units = sc.nextInt();

        System.out.print("Is payment late? (true/false): ");
        boolean latePayment = sc.nextBoolean();

        System.out.print("Is payment online? (true/false): ");
        boolean onlinePayment = sc.nextBoolean();

        if (units < 0) {
            System.out.println("Invalid units!");
            return;
        }

        double energyCharge = calculateEnergyCharge(units);
        double fixedCharge = getFixedCharge(category);

        if (category.equalsIgnoreCase("domestic") || category.equalsIgnoreCase("commercial") || category.equalsIgnoreCase("industrial")) {

            double finalBill = calculateBill(units, category, latePayment, onlinePayment);

            System.out.println("\n------ BILL DETAILS ------");

            System.out.printf("Energy Charge : Rs. %.2f%n", energyCharge);
            System.out.printf("Fixed Charge  : Rs. %.2f%n", fixedCharge);
            System.out.printf("Surcharge     : Rs. %.2f%n", latePayment ? energyCharge * 0.05 : 0);
            System.out.printf("Online Rebate : Rs. %.2f%n", onlinePayment ? energyCharge * 0.02 : 0);
            System.out.printf("Final Bill    : Rs. %.2f%n", finalBill);

            generateStatement(units);

        } else {
            System.out.println("Cannot generate bill for invalid category.");
        }

        readMeterReadings();
        demonstrateCasting();
    }
}
