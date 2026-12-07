import java.util.*;
import java.util.stream.Collectors;

class Payment {
    private String paymentId;
    private String mode;
    private double amount;
    private String status;
    private String errorType;

    public Payment(String paymentId, String mode, double amount,
                   String status, String errorType) {
        this.paymentId = paymentId;
        this.mode = mode;
        this.amount = amount;
        this.status = status;
        this.errorType = errorType;
    }

    public String getMode() {
        return mode;
    }

    public double getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public String getErrorType() {
        return errorType;
    }
}

public class PaymentAnalytics {
    public static void main(String[] args) {

        List<Payment> payments = Arrays.asList(
                new Payment("P101", "UPI", 1500, "Success", "None"),
                new Payment("P102", "Credit Card", 2500, "Success", "None"),
                new Payment("P103", "UPI", -500, "Failed", "Invalid Amount"),
                new Payment("P104", "Net Banking", 0, "Failed", "Invalid Format"),
                new Payment("P105", "Credit Card", 0, "Failed", "Invalid Amount"),
                new Payment("P106", "UPI", 3500, "Success", "None"),
                new Payment("P107", "Net Banking", 4500, "Success", "None")
        );

        // 1. Count failures per error type
        System.out.println("Failures per error type:");

        Map<String, Long> failureCount = payments.stream()
                .filter(p -> p.getStatus().equals("Failed"))
                .collect(Collectors.groupingBy(
                        p -> p.getErrorType(), Collectors.counting()));

        failureCount.forEach((type, count) ->
                System.out.println(type + ": " + count));

        // 2. Total successful payment amount per mode
        System.out.println("\nTotal amount per payment mode:");

        Map<String, Double> totalAmount = payments.stream()
                .filter(p -> p.getStatus().equals("Success"))
                .collect(Collectors.groupingBy(
                        p -> p.getMode(),
                        Collectors.summingDouble(p -> p.getAmount())));

        totalAmount.forEach((mode, amount) ->
                System.out.println(mode + ": " + amount));
    }
}