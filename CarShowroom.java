import java.io.*;
import java.util.*;

/**
 * CarShowroom.java
 * Simple console-based Car Showroom Management System.
 * Stores data in a CSV file (cars.csv) for persistence.
 *
 * Features:
 * - Add new car
 * - View all cars
 * - Search by ID or Model
 * - Update car details
 * - Delete car
 * - Export / Import (CSV)
 *
 * Build & Run:
 * javac CarShowroom.java
 * java CarShowroom
 */

class Car {
    int id;
    String make;
    String model;
    int year;
    double price;

    Car(int id, String make, String model, int year, double price) {
        this.id = id;
        this.make = make;
        this.model = model;
        this.year = year;
        this.price = price;
    }

    static Car fromCsv(String line) {
        // id,make,model,year,price
        String[] p = line.split(",", -1);
        if (p.length < 5) return null;
        try {
            int id = Integer.parseInt(p[0]);
            String make = p[1];
            String model = p[2];
            int year = Integer.parseInt(p[3]);
            double price = Double.parseDouble(p[4]);
            return new Car(id, make, model, year, price);
        } catch (Exception e) {
            return null;
        }
    }

    String toCsv() {
        return String.format("%d,%s,%s,%d,%.2f", id, escape(make), escape(model), year, price);
    }

    static String escape(String s) {
        return s.replace(",", " "); // avoid CSV breaking
    }

    @Override
    public String toString() {
        return String.format("ID: %d | %s %s | Year: %d | Price: ₹%.2f", id, make, model, year, price);
    }
}

public class CarShowroom {
    private static final String DATA_FILE = "cars.csv";
    private Map<Integer, Car> cars = new LinkedHashMap<>();
    private Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        CarShowroom app = new CarShowroom();
        app.load();
        app.runMenu();
        app.save();
        System.out.println("Exiting. Data saved to " + DATA_FILE);
    }

    void runMenu() {
        while (true) {
            System.out.println("\n--- Car Showroom Management ---");
            System.out.println("1. Add New Car");
            System.out.println("2. View All Cars");
            System.out.println("3. Search Car");
            System.out.println("4. Update Car");
            System.out.println("5. Delete Car");
            System.out.println("6. Export as CSV");
            System.out.println("7. Import from CSV");
            System.out.println("0. Save & Exit");
            System.out.print("Choose: ");
            String ch = sc.nextLine().trim();
            switch (ch) {
                case "1": addCar(); break;
                case "2": viewAll(); break;
                case "3": searchCar(); break;
                case "4": updateCar(); break;
                case "5": deleteCar(); break;
                case "6": exportCsv(); break;
                case "7": importCsv(); break;
                case "0": return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    void addCar() {
        try {
            int id = nextId();
            System.out.print("Make (e.g., Toyota): ");
            String make = sc.nextLine().trim();
            System.out.print("Model (e.g., Innova): ");
            String model = sc.nextLine().trim();
            System.out.print("Year (e.g., 2022): ");
            int year = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Price (numbers only): ");
            double price = Double.parseDouble(sc.nextLine().trim());
            Car c = new Car(id, make, model, year, price);
            cars.put(id, c);
            System.out.println("Added: " + c);
            save();
        } catch (Exception e) {
            System.out.println("Error adding car. Please enter valid values.");
        }
    }

    void viewAll() {
        if (cars.isEmpty()) {
            System.out.println("No cars available.");
            return;
        }
        System.out.println("\nAll cars:");
        for (Car c : cars.values()) {
            System.out.println(c);
        }
    }

    void searchCar() {
        System.out.println("Search by: 1) ID  2) Model");
        System.out.print("Choose: ");
        String s = sc.nextLine().trim();
        if (s.equals("1")) {
            System.out.print("Enter ID: ");
            try {
                int id = Integer.parseInt(sc.nextLine().trim());
                Car c = cars.get(id);
                System.out.println(c == null ? "Not found." : c);
            } catch (Exception e) { System.out.println("Invalid ID."); }
        } else {
            System.out.print("Enter model keyword: ");
            String kw = sc.nextLine().trim().toLowerCase();
            boolean found = false;
            for (Car c : cars.values()) {
                if (c.model.toLowerCase().contains(kw)) {
                    System.out.println(c);
                    found = true;
                }
            }
            if (!found) System.out.println("No cars match the keyword.");
        }
    }

    void updateCar() {
        System.out.print("Enter ID to update: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            Car c = cars.get(id);
            if (c == null) { System.out.println("Car not found."); return; }
            System.out.println("Current: " + c);
            System.out.print("New Make (leave blank to keep): ");
            String make = sc.nextLine().trim();
            System.out.print("New Model (leave blank to keep): ");
            String model = sc.nextLine().trim();
            System.out.print("New Year (leave blank to keep): ");
            String yearS = sc.nextLine().trim();
            System.out.print("New Price (leave blank to keep): ");
            String priceS = sc.nextLine().trim();

            if (!make.isEmpty()) c.make = make;
            if (!model.isEmpty()) c.model = model;
            if (!yearS.isEmpty()) c.year = Integer.parseInt(yearS);
            if (!priceS.isEmpty()) c.price = Double.parseDouble(priceS);

            cars.put(id, c);
            System.out.println("Updated: " + c);
            save();
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    void deleteCar() {
        System.out.print("Enter ID to delete: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            Car removed = cars.remove(id);
            System.out.println(removed == null ? "No such car." : "Deleted: " + removed);
            save();
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    void exportCsv() {
        System.out.print("Enter filename to export (e.g., export.csv): ");
        String fn = sc.nextLine().trim();
        if (fn.isEmpty()) fn = "export.csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(fn))) {
            for (Car c : cars.values()) pw.println(c.toCsv());
            System.out.println("Exported to " + fn);
        } catch (IOException e) {
            System.out.println("Export failed: " + e.getMessage());
        }
    }

    void importCsv() {
        System.out.print("Enter filename to import (e.g., import.csv): ");
        String fn = sc.nextLine().trim();
        if (fn.isEmpty()) { System.out.println("Filename required."); return; }
        File f = new File(fn);
        if (!f.exists()) { System.out.println("File not found."); return; }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            int count = 0;
            while ((line = br.readLine()) != null) {
                Car c = Car.fromCsv(line);
                if (c != null) { cars.put(c.id, c); count++; }
            }
            System.out.println("Imported " + count + " records.");
            save();
        } catch (IOException e) {
            System.out.println("Import failed: " + e.getMessage());
        }
    }

    int nextId() {
        return cars.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }

    void load() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                Car c = Car.fromCsv(line);
                if (c != null) cars.put(c.id, c);
            }
        } catch (IOException e) {
            System.out.println("Could not load data: " + e.getMessage());
        }
    }

    void save() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (Car c : cars.values()) pw.println(c.toCsv());
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
}
