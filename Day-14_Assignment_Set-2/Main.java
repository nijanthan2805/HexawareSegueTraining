
import java.util.*;

// Interface for objects having an ID
interface Identifiable {
    String getId();
}

// Product class using Comparable
class Product implements Identifiable, Comparable<Product> {
    String sku;
    String name;
    String category;
    int stock;

    Product(String sku, String name, String category, int stock)
    {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.stock = stock;
    }

    public String getId()
    {
        return sku;
    }

    public int getStock()
    {
        return stock;
    }

    public void setStock(int stock)
    {
        this.stock = stock;
    }

    // Natural sorting: category, stock descending, name
    public int compareTo(Product p)
    {
        int result = this.category.compareTo(p.category);

        if (result == 0)
        {
            result = Integer.compare(p.stock, this.stock);
        }

        if (result == 0)
        {
            result = this.name.compareTo(p.name);
        }

        return result;
    }

    public String toString()
    {
        return sku + " | " + name + " | " + category
                + " | Stock: " + stock;
    }
}

// Supplier class
class Supplier implements Identifiable
{
    String supplierId;
    String supplierName;

    Supplier(String supplierId, String supplierName)
    {
        this.supplierId = supplierId;
        this.supplierName = supplierName;
    }

    public String getId()
    {
        return supplierId;
    }

    public String toString()
    {
        return supplierId + " | " + supplierName;
    }
}

// Generic Repository with bounded type parameter
class Repository<T extends Identifiable>
{
    ArrayList<T> items = new ArrayList<>();

    void add(T item)
    {
        items.add(item);
    }

    T findById(String id)
    {
        for (T item : items)
        {
            if (item.getId().equals(id))
            {
                return item;
            }
        }

        return null;
    }

    void display()
    {
        for (T item : items)
        {
            System.out.println(item);
        }
    }
}

// Main class
public class Main {
    static HashMap<String, Product> inventory = new HashMap<>();

    static ArrayDeque<String> activityLog = new ArrayDeque<>();

    // Maintain only the latest 10 activities
    static void addActivity(String activity)
    {
        if (activityLog.size() == 10)
        {
            activityLog.removeFirst();
        }

        activityLog.addLast(activity);
    }

    // Add product
    static void addProduct(Product p)
    {
        if (inventory.containsKey(p.sku))
        {
            System.out.println("Product already exists!");
        }
        else
        {
            inventory.put(p.sku, p);

            addActivity("Added: " + p.name);

            System.out.println("Product added: " + p.name);
        }
    }

    // Update product stock
    static void updateStock(String sku, int newStock)
    {
        Product p = inventory.get(sku);

        if (p != null)
        {
            int oldStock = p.stock;

            p.setStock(newStock);

            addActivity("Updated: " + p.name
                    + " (" + oldStock + " to " + newStock + ")");

            System.out.println("Stock updated successfully!");
        }
        else
        {
            System.out.println("Product not found!");
        }
    }

    // Remove product
    static void removeProduct(String sku)
    {
        Product p = inventory.remove(sku);

        if (p != null)
        {
            addActivity("Removed: " + p.name);

            System.out.println("Product removed: " + p.name);
        }
        else
        {
            System.out.println("Product not found!");
        }
    }

    // Display all products
    static void displayInventory()
    {
        System.out.println("\n--- INVENTORY ---");

        for (Product p : inventory.values())
        {
            System.out.println(p);
        }
    }

    // Display low-stock products
    static void lowStockProducts(int limit)
    {
        System.out.println("\n--- LOW STOCK PRODUCTS ---");

        for (Product p : inventory.values())
        {
            if (p.stock <= limit)
            {
                System.out.println(p);
            }
        }
    }

    // Sort using Comparable
    static void sortUsingComparable()
    {
        ArrayList<Product> products =
                new ArrayList<>(inventory.values());

        Collections.sort(products);

        System.out.println("\n--- SORT USING COMPARABLE ---");

        for (Product p : products)
        {
            System.out.println(p);
        }
    }

    // Sort using Comparator
    static void sortUsingComparator()
    {
        ArrayList<Product> products =
                new ArrayList<>(inventory.values());

        Comparator<Product> stockOrder =
                Comparator.comparingInt(Product::getStock)
                        .reversed()
                        .thenComparing(p -> p.name);

        products.sort(stockOrder);

        System.out.println("\n--- SORT USING COMPARATOR ---");

        for (Product p : products)
        {
            System.out.println(p);
        }
    }

    // Display recent activities
    static void displayActivityLog()
    {
        System.out.println("\n--- LAST 10 STOCK MOVEMENTS ---");

        for (String activity : activityLog)
        {
            System.out.println(activity);
        }
    }

    public static void main(String[] args)
    {
        // TASK 1: HASHMAP INVENTORY MANAGEMENT

        System.out.println("===== TASK 1: INVENTORY MANAGEMENT =====");

        addProduct(new Product("P101", "Laptop", "Electronics", 20));
        addProduct(new Product("P102", "Mouse", "Accessories", 3));
        addProduct(new Product("P103", "Keyboard", "Accessories", 15));
        addProduct(new Product("P104", "Monitor", "Electronics", 4));
        addProduct(new Product("P105", "Printer", "Electronics", 10));

        displayInventory();

        // Update stock
        updateStock("P101", 25);

        // Remove product
        removeProduct("P105");

        // Low stock listing
        lowStockProducts(5);


        // TASK 2: COMPARABLE AND COMPARATOR

        System.out.println("\n===== TASK 2: SORTING =====");

        sortUsingComparable();

        sortUsingComparator();


        // TASK 3: ARRAYDEQUE ACTIVITY LOG

        System.out.println("\n===== TASK 3: ACTIVITY LOG =====");

        // Add 11 more stock movements
        for (int i = 1; i <= 11; i++)
        {
            updateStock("P101", 25 + i);
        }

        displayActivityLog();


        // TASK 4: GENERIC REPOSITORY

        System.out.println("\n===== TASK 4: GENERIC REPOSITORY =====");

        Repository<Product> productRepo = new Repository<>();

        productRepo.add(new Product("P201", "Mobile", "Electronics", 30));
        productRepo.add(new Product("P202", "Tablet", "Electronics", 15));

        System.out.println("\nProduct Repository:");

        productRepo.display();

        Product foundProduct = productRepo.findById("P201");

        System.out.println("\nSearched Product: " + foundProduct);


        Repository<Supplier> supplierRepo = new Repository<>();

        supplierRepo.add(new Supplier("S101", "ABC Suppliers"));
        supplierRepo.add(new Supplier("S102", "XYZ Traders"));

        System.out.println("\nSupplier Repository:");

        supplierRepo.display();

        Supplier foundSupplier = supplierRepo.findById("S101");

        System.out.println("\nSearched Supplier: " + foundSupplier);


        // TASK 5: WRAPPER CLASSES

        System.out.println("\n===== TASK 5: WRAPPER CLASSES =====");

        // Autoboxing
        int a = 50;

        Integer b = a;

        System.out.println("Autoboxing: " + b);

        // Unboxing
        Integer c = 100;

        int d = c;

        System.out.println("Unboxing: " + d);

        // Integer cache
        Integer num1 = 100;
        Integer num2 = 100;

        Integer num3 = 200;
        Integer num4 = 200;

        System.out.println("100 using == : " + (num1 == num2));

        System.out.println("200 using == : " + (num3 == num4));

        // equals() comparison
        System.out.println("200 using equals(): "
                + num3.equals(num4));

        System.out.println("\n===== PROGRAM COMPLETED =====");
    }
}