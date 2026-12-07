class InvalidAmountException extends Exception {

    public InvalidAmountException(String message) {
        super(message);
    }

    public InvalidAmountException(String message, Throwable cause) {
        super(message, cause);
    }
}

public class PaymentValidation {

    public static double validateAmount(String amount)
            throws InvalidAmountException {

        try {
            double value = Double.parseDouble(amount);

            if (value <= 0) {
                throw new InvalidAmountException(
                        "Amount must be greater than zero");
            }

            return value;

        } catch (NumberFormatException e) {
            throw new InvalidAmountException(
                    "Invalid amount format", e);
        }
    }

    public static void main(String[] args) {

        String[][] payments = {
                {"P101", "UPI", "1500"},
                {"P102", "Credit Card", "2500"},
                {"P103", "UPI", "-500"},
                {"P104", "Net Banking", "abc"},
                {"P105", "Credit Card", "0"},
                {"P106", "UPI", "3500"},
                {"P107", "Net Banking", "4500"}
        };

        for (String[] payment : payments) {

            try {
                double amount = validateAmount(payment[2]);

                System.out.println(payment[0] + " | "
                        + payment[1] + " | " + amount
                        + " | Success");

            } catch (InvalidAmountException e) {

                System.out.println(payment[0] + " | Failed: "
                        + e.getMessage());

                if (e.getCause() != null) {
                    System.out.println("Original cause: "
                            + e.getCause());
                    //	Returns the original exception that caused it
                }
            }
        }
    }
}