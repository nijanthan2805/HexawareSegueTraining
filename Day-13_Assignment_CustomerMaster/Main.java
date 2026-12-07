
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.Locale;

// Task 5: Marker Interface
interface Auditable
{
    // No methods inside a marker interface
}

// Task 1: Customer Class
class Customer implements Auditable
{
    String name;
    String email;

    Customer(String name, String email)
    {
        this.name = name.trim();
        this.email = email.trim().toLowerCase(Locale.ROOT);
    }

    // Compare customers using normalized email
    @Override
    public boolean equals(Object obj)
    {
        if (this == obj)
        {
            return true;
        }

        if (!(obj instanceof Customer))
        {
            return false;
        }

        Customer other = (Customer) obj;

        return email.equals(other.email);
    }

    // Generate hash code using email
    @Override
    public int hashCode()
    {
        return Objects.hash(email);
    }

    // Display customer details
    @Override
    public String toString()
    {
        return "Customer Name: " + name +
                ", Email: " + email;
    }
}

// Task 2: Record
record CustomerRecord(String email)
{
    CustomerRecord
    {
        email = email.trim().toLowerCase(Locale.ROOT);
    }
}

// Task 4: Notifier Interface
interface Notifier
{
    // Abstract method
    void sendNotification(String message);

    // Default method
    default void displayStatus()
    {
        System.out.println("Notification service is active.");
    }

    // Static helper method
    static boolean validateEmail(String email)
    {
        return email.contains("@") && email.contains(".");
    }
}

// Email Notification
class EmailNotifier implements Notifier
{
    @Override
    public void sendNotification(String message)
    {
        System.out.println("Email Notification: " + message);
    }
}

// SMS Notification
class SmsNotifier implements Notifier
{
    @Override
    public void sendNotification(String message)
    {
        System.out.println("SMS Notification: " + message);
    }
}

// Task 5: Functional Interface
@FunctionalInterface
interface CustomerFormatter
{
    String format(String name);
}

// Main Class
public class Main {
    public static void main(String[] args)
    {
        // TASK 1: Customer Deduplication
        System.out.println("===== TASK 1: CUSTOMER DEDUPLICATION =====");

        Set<Customer> customers = new HashSet<>();

        customers.add(new Customer("Arun", "ARUN@gmail.com"));
        customers.add(new Customer("Bala", "bala@gmail.com"));
        customers.add(new Customer("Arun Kumar", "arun@gmail.com"));
        customers.add(new Customer("David", "david@gmail.com"));

        System.out.println("Total unique customers: " + customers.size());

        for (Customer c : customers)
        {
            System.out.println(c);
        }

        // TASK 2: Record
        System.out.println("\n===== TASK 2: RECORD =====");

        CustomerRecord r1 = new CustomerRecord("ARUN@gmail.com");
        CustomerRecord r2 = new CustomerRecord(" arun@gmail.com ");

        System.out.println("Record 1: " + r1);
        System.out.println("Record 2: " + r2);

        System.out.println("Records equal: " + r1.equals(r2));
        System.out.println("Same hash code: " +
                (r1.hashCode() == r2.hashCode()));

        // TASK 3: STRING CLEANING
        System.out.println("\n===== TASK 3: STRING CLEANING =====");

        String fullName = "  JAYAPRAKASH S  ";

        // Remove extra spaces
        String trimmedName = fullName.trim();

        // Convert to lowercase
        String normalizedName = trimmedName.toLowerCase(Locale.ROOT);

        // Split full name
        String[] nameParts = trimmedName.split("\\s+");

        // Mask phone number
        String phone = "9876543210";
        String maskedPhone = "******" +
                phone.substring(phone.length() - 4);

        System.out.println("Original Name: [" + fullName + "]");
        System.out.println("Trimmed Name: " + trimmedName);
        System.out.println("Normalized Name: " + normalizedName);

        System.out.println("First Name: " + nameParts[0]);
        System.out.println("Last Name: " + nameParts[1]);

        System.out.println("Original Phone: " + phone);
        System.out.println("Masked Phone: " + maskedPhone);

        // String Immutability
        String original = "Java";
        String changed = original.concat(" Programming");

        System.out.println("Original String: " + original);
        System.out.println("New String: " + changed);

        // String Constant Pool
        String s1 = "Java";
        String s2 = "Java";
        String s3 = new String("Java");

        System.out.println("\nString Constant Pool:");

        System.out.println("s1 == s2: " + (s1 == s2));
        System.out.println("s1 == s3: " + (s1 == s3));
        System.out.println("s1.equals(s3): " + s1.equals(s3));

        // TASK 4: NOTIFIER INTERFACE
        System.out.println("\n===== TASK 4: NOTIFIER =====");

        Notifier email = new EmailNotifier();
        Notifier sms = new SmsNotifier();

        email.sendNotification("Welcome to our CRM system.");
        email.displayStatus();

        sms.sendNotification("Your customer account is created.");
        sms.displayStatus();

        // Static helper method
        String emailAddress = "customer@gmail.com";

        System.out.println("Email Valid: " +
                Notifier.validateEmail(emailAddress));

        // TASK 5: MARKER INTERFACE
        System.out.println("\n===== TASK 5: MARKER INTERFACE =====");

        Customer c1 = new Customer("Arun", "arun@gmail.com");

        if (c1 instanceof Auditable)
        {
            System.out.println("Customer supports auditing.");
        }

        // Functional Interface using Lambda
        System.out.println("\n===== FUNCTIONAL INTERFACE =====");

        CustomerFormatter formatter =
                name -> "Welcome, " + name + "!";

        System.out.println(formatter.format("Jayaprakash"));

        System.out.println("\n===== PROGRAM COMPLETED =====");
    }
}