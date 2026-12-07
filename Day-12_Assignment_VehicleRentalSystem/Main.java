
import java.util.Locale;

public class Main {

    // 1. Enum
    enum VehicleType {
        CAR(1500),
        BIKE(500),
        VAN(2500);

        private double dailyRate;

        VehicleType(double dailyRate) {
            this.dailyRate = dailyRate;
        }

        public double getDailyRate() {
            return dailyRate;
        }
    }

    // 2. Interface
    interface Insurable {
        double calculateInsurance();
    }

    // 3. Abstract class
    static abstract class Vehicle {

        private String registrationNumber;
        private VehicleType type;

        public Vehicle(String registrationNumber, VehicleType type) {

            if (registrationNumber == null ||
                    registrationNumber.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Invalid Registration Number");
            }

            this.registrationNumber =
                    registrationNumber.trim().toUpperCase(Locale.ROOT);

            this.type = type;
        }

        public String getRegistrationNumber() {
            return registrationNumber;
        }

        public VehicleType getType() {
            return type;
        }

        public double getDailyRate() {
            return type.getDailyRate();
        }

        public abstract double lateFee(int days);
    }

    // 4. Car class
    static class Car extends Vehicle implements Insurable {

        public Car(String registrationNumber) {
            super(registrationNumber, VehicleType.CAR);
        }

        @Override
        public double lateFee(int days) {
            return days * 300;
        }

        @Override
        public double calculateInsurance() {
            return 800;
        }
    }

    // 5. Bike class
    static class Bike extends Vehicle {

        public Bike(String registrationNumber) {
            super(registrationNumber, VehicleType.BIKE);
        }

        @Override
        public double lateFee(int days) {
            return days * 100;
        }
    }

    // 6. Van class
    static class Van extends Vehicle implements Insurable {

        public Van(String registrationNumber) {
            super(registrationNumber, VehicleType.VAN);
        }

        @Override
        public double lateFee(int days) {
            return days * 500;
        }

        @Override
        public double calculateInsurance() {
            return 1200;
        }
    }

    // 7. Customer class
    static class Customer {

        private int customerId;
        private String name;

        public Customer(int customerId, String name) {
            if (customerId <= 0 ||
                    name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Invalid customer details");
            }

            this.customerId = customerId;
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public int getCustomerId() {
            return customerId;
        }
    }

    // 8. Rental class - HAS-A relationship
    static class Rental {

        private Vehicle vehicle;
        private Customer customer;

        public Rental(Vehicle vehicle, Customer customer) {
            if (vehicle == null || customer == null) {
                throw new IllegalArgumentException("Invalid rental details");
            }

            this.vehicle = vehicle;
            this.customer = customer;
        }

        public double calculateRentalAmount(
                int daysUsed, int lateDays) {

            if (daysUsed <= 0 || lateDays < 0) {
                throw new IllegalArgumentException("Invalid number of days");
            }

            double rent =
                    vehicle.getDailyRate() * daysUsed;

            double fee =
                    vehicle.lateFee(lateDays);

            return rent + fee;
        }

        public Vehicle getVehicle() {
            return vehicle;
        }

        public Customer getCustomer() {
            return customer;
        }
    }

    // 9. Rental Service
    static class RentalService {

        public double getAmount(
                Rental rental, int days, int lateDays) {

            return rental.calculateRentalAmount(days, lateDays);
        }
    }

    // 10. Billing Service
    static class BillingService {

        public void printBill(
                Rental rental, int days,
                int lateDays, double amount) {

            System.out.println("\n========== RENTAL BILL ==========");
            System.out.println("Customer : " +
                    rental.getCustomer().getName());

            System.out.println("Vehicle  : " +
                    rental.getVehicle().getType());

            System.out.println("Reg No   : " +
                    rental.getVehicle().getRegistrationNumber());

            System.out.println("Days Used: " + days);
            System.out.println("Late Days: " + lateDays);

            System.out.printf("Total    : Rs. %.2f%n", amount);

            System.out.println("=================================");
        }
    }

    // 11. Receipt Printer
    static class ReceiptPrinter {

        public void printThankYou() {
            System.out.println(
                    "Thank you for choosing our rental service!");
        }
    }

    // 12. Main method
    public static void main(String[] args) {

        Customer customer =
                new Customer(101, "Arun");

        Vehicle car =
                new Car("TN01AB1234");

        Vehicle bike =
                new Bike("TN02CD5678");

        Vehicle van =
                new Van("TN03EF9012");

        Rental carRental =
                new Rental(car, customer);

        Rental bikeRental =
                new Rental(bike, customer);

        Rental vanRental =
                new Rental(van, customer);

        RentalService rentalService =
                new RentalService();

        BillingService billingService =
                new BillingService();

        ReceiptPrinter receiptPrinter =
                new ReceiptPrinter();

        double carAmount =
                rentalService.getAmount(carRental, 3, 1);

        double bikeAmount =
                rentalService.getAmount(bikeRental, 2, 2);

        double vanAmount =
                rentalService.getAmount(vanRental, 2, 1);

        billingService.printBill(
                carRental, 3, 1, carAmount);

        billingService.printBill(
                bikeRental, 2, 2, bikeAmount);

        billingService.printBill(
                vanRental, 2, 1, vanAmount);

        // Interface demonstration
        System.out.println("\n========== INSURANCE ==========");

        if (car instanceof Insurable) {
            System.out.println("Car Insurance: Rs. " +
                    ((Insurable) car).calculateInsurance());
        }

        if (van instanceof Insurable) {
            System.out.println("Van Insurance: Rs. " +
                    ((Insurable) van).calculateInsurance());
        }

        System.out.println("Bike Insurance: Not available");

        receiptPrinter.printThankYou();
    }
}