class PaymentException extends Exception {

    public PaymentException(String message) {
        super(message);
    }
}

class ValidationException extends PaymentException {

    public ValidationException(String message) {
        super(message);
    }
}

class ReconciliationException extends PaymentException {

    public ReconciliationException(String message) {
        super(message);
    }
}

public class PaymentExceptionDemo {

    public static void processPayment(double amount,
                                      double expectedAmount) throws PaymentException {

        if (amount <= 0) {
            throw new ValidationException(
                    "Invalid payment amount");
        }

        if (amount != expectedAmount) {
            throw new ReconciliationException(
                    "Payment amount does not match expected amount");
        }

        System.out.println("Payment successful");
    }

    public static void main(String[] args) {

        double[] amounts = {1500, -500, 2000, 0, 1500};
        double expectedAmount = 1500;

        for (double amount : amounts) {

            System.out.println("Payment amount: " + amount);

            try {
                processPayment(amount, expectedAmount);

            } catch (ValidationException e) {
                System.out.println("Validation Error: "
                        + e.getMessage());

            } catch (ReconciliationException e) {
                System.out.println("Reconciliation Error: "
                        + e.getMessage());

            } catch (PaymentException e) {
                System.out.println("Payment Error: "
                        + e.getMessage());
            }

            System.out.println();
        }
    }
}