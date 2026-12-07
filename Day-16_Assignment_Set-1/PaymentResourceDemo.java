import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

class AuditWriter implements AutoCloseable {
    // class that allows objects to be automatically closed
    public AuditWriter() {
        System.out.println("Audit Writer opened");
    }

    public void write(String message) {
        System.out.println("Audit: " + message);
    }

    @Override
    public void close() {
        System.out.println("Audit Writer closed");
    }
}

public class PaymentResourceDemo {

    public static void main(String[] args) {

        String payments = "P101,UPI,1500\n"
                + "P102,Credit Card,2500\n"
                + "P103,Net Banking,3500\n"
                + "P104,UPI,4500\n"
                + "P105,Credit Card,5000";

        try (
                BufferedReader reader = new BufferedReader(
                        //Try-with-resources is a feature in Java that automatically closes resources after their usage

                        new StringReader(payments)) {

                    @Override
                    public void close() throws IOException {
                        super.close();
                        System.out.println("BufferedReader closed");
                    }
                };

                AuditWriter audit = new AuditWriter()
        ) {
            String line;

            while ((line = reader.readLine()) != null) {
                audit.write(line);
            }

        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}