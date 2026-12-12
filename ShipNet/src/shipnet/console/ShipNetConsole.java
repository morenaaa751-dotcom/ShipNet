package shipnet.console;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

import shipnet.enums.ServiceLevel;
import shipnet.enums.ShipmentStatus;
import shipnet.model.Address;
import shipnet.model.Courier;
import shipnet.model.Customer;
import shipnet.model.Letter;
import shipnet.model.Parcel;
import shipnet.model.Shipment;
import shipnet.service.PostOffice;

/**
 * The only class that reads user input and prints to the console.
 * It asks questions, passes the answers to the PostOffice and reports results.
 * All business rules live in the model and service classes.
 * Every answer is read with Scanner.nextLine() and converted afterwards.
 */
public class ShipNetConsole {

    private static final String LINE = "------------------------------------------------------------";

    private final PostOffice postOffice;
    private final Scanner scanner = new Scanner(System.in);

    /** Thrown when the input stream ends (for example Ctrl+D), so the program can stop cleanly. */
    private static class InputClosedException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    public ShipNetConsole(PostOffice postOffice) {
        if (postOffice == null) {
            throw new IllegalArgumentException("Post office is required.");
        }
        this.postOffice = postOffice;
    }

    // =====================================================================
    // Main loop
    // =====================================================================

    public void run() {
        System.out.println("============================================================");
        System.out.println("  SHIPNET - Shipment Management System");
        System.out.println("  " + postOffice.getName());
        System.out.println("============================================================");
        boolean running = true;
        try {
            while (running) {
                printMenu();
                String choice = readLine("Choose an option: ");
                try {
                    running = handleChoice(choice);
                } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
            System.out.println("Goodbye!");
        } catch (InputClosedException e) {
            System.out.println();
            System.out.println("Input closed. Goodbye!");
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== MAIN MENU =====");
        System.out.println(" 1. Register a letter");
        System.out.println(" 2. Register a parcel");
        System.out.println(" 3. Calculate price of a shipment");
        System.out.println(" 4. Assign a courier");
        System.out.println(" 5. Update shipment status");
        System.out.println(" 6. Track a shipment");
        System.out.println(" 7. List all shipments");
        System.out.println(" 8. List couriers");
        System.out.println(" 9. List customers");
        System.out.println("10. Add a customer");
        System.out.println("11. Add a courier");
        System.out.println("12. Revenue report");
        System.out.println(" 0. Quit");
    }

    /** Returns false when the user wants to quit. */
    private boolean handleChoice(String choice) {
        switch (choice.trim()) {
            case "1":
                registerLetter();
                break;
            case "2":
                registerParcel();
                break;
            case "3":
                calculatePrice();
                break;
            case "4":
                assignCourier();
                break;
            case "5":
                updateStatus();
                break;
            case "6":
                trackShipment();
                break;
            case "7":
                listShipments();
                break;
            case "8":
                listCouriers();
                break;
            case "9":
                listCustomers();
                break;
            case "10":
                addCustomer();
                break;
            case "11":
                addCourier();
                break;
            case "12":
                revenueReport();
                break;
            case "0":
                return false;
            default:
                System.out.println("'" + choice.trim() + "' is not a menu option. "
                        + "Please enter a number from 0 to 12.");
        }
        return true;
    }

    // =====================================================================
    // Menu actions
    // =====================================================================

    private void registerLetter() {
        System.out.println();
        System.out.println("--- Register a letter ---");
        Customer sender = chooseCustomer("Sender");
        Customer receiver = chooseCustomer("Receiver");
        ServiceLevel level = chooseServiceLevel();
        int weight = readInt("Weight in grams (1-" + Letter.MAX_WEIGHT_GRAMS + "): ");
        boolean certified = readYesNo("Certified (registered) letter? (y/n): ");

        Letter letter = postOffice.registerLetter(sender, receiver, level, weight, certified);
        System.out.println();
        System.out.println("Letter registered.");
        printRegistrationSummary(letter);
    }

    private void registerParcel() {
        System.out.println();
        System.out.println("--- Register a parcel ---");
        Customer sender = chooseCustomer("Sender");
        Customer receiver = chooseCustomer("Receiver");
        ServiceLevel level = chooseServiceLevel();
        double weight = readDouble("Weight in kg (max " + Parcel.MAX_WEIGHT_KG + "): ");
        int length = readInt("Length in cm (max " + Parcel.MAX_SIDE_CM + "): ");
        int width = readInt("Width in cm (max " + Parcel.MAX_SIDE_CM + "): ");
        int height = readInt("Height in cm (max " + Parcel.MAX_SIDE_CM + "): ");
        boolean fragile = readYesNo("Fragile? (y/n): ");

        Parcel parcel = postOffice.registerParcel(sender, receiver, level, weight,
                length, width, height, fragile);
        System.out.println();
        System.out.println("Parcel registered.");
        printRegistrationSummary(parcel);
    }

    private void printRegistrationSummary(Shipment shipment) {
        System.out.println(LINE);
        System.out.println("Tracking number : " + shipment.getTrackingNumber());
        System.out.println("Details         : " + shipment.getTypeName() + ", " + shipment.getDetails());
        System.out.println("From -> To      : " + shipment.getSender().getName()
                + " -> " + shipment.getReceiver().getName());
        System.out.println("Service         : " + shipment.getServiceLevel());
        System.out.println("Price           : " + money(shipment.calculatePrice()));
        System.out.println("Status          : " + shipment.getStatus());
        System.out.println(LINE);
    }

    private void calculatePrice() {
        System.out.println();
        System.out.println("--- Calculate price ---");
        Shipment shipment = postOffice.findShipment(readLine("Tracking number: "));
        System.out.println(LINE);
        System.out.println(shipment.getTrackingNumber() + " - " + shipment.getTypeName()
                + " (" + shipment.getDetails() + ")");
        System.out.println("Base price: " + money(shipment.calculateBasePrice()));
        System.out.println();
        System.out.println(String.format("%-12s %-11s %-10s %s", "Service", "Multiplier", "Days", "Price"));
        for (ServiceLevel level : ServiceLevel.values()) {
            String marker = level == shipment.getServiceLevel() ? "  <- selected" : "";
            System.out.println(String.format(Locale.US, "%-12s x%-10.2f %-10d %s%s",
                    level.getLabel(), level.getPriceMultiplier(), level.getEstimatedDays(),
                    money(shipment.calculatePriceFor(level)), marker));
        }
        System.out.println(LINE);
    }

    private void assignCourier() {
        System.out.println();
        System.out.println("--- Assign a courier ---");
        Shipment shipment = postOffice.findShipment(readLine("Tracking number: "));
        List<Courier> couriers = postOffice.getCouriers();
        if (couriers.isEmpty()) {
            System.out.println("There are no couriers yet. Add one first (option 11).");
            return;
        }
        printCourierTable(couriers);
        int number = readIntInRange("Choose courier number (1-" + couriers.size() + "): ",
                1, couriers.size());
        Courier courier = couriers.get(number - 1);

        postOffice.assignCourier(shipment.getTrackingNumber(), courier.getCourierId());
        System.out.println("Courier " + courier.getName() + " (" + courier.getCourierId()
                + ") assigned to shipment " + shipment.getTrackingNumber() + ".");
    }

    private void updateStatus() {
        System.out.println();
        System.out.println("--- Update shipment status ---");
        Shipment shipment = postOffice.findShipment(readLine("Tracking number: "));
        System.out.println("Current status: " + shipment.getStatus());
        ShipmentStatus[] statuses = ShipmentStatus.values();
        for (int i = 0; i < statuses.length; i++) {
            System.out.println("  " + (i + 1) + ". " + statuses[i]);
        }
        int number = readIntInRange("Choose new status (1-" + statuses.length + "): ",
                1, statuses.length);
        ShipmentStatus newStatus = statuses[number - 1];

        ShipmentStatus oldStatus = shipment.getStatus();
        postOffice.updateStatus(shipment.getTrackingNumber(), newStatus);
        System.out.println("Status of " + shipment.getTrackingNumber() + " changed: "
                + oldStatus + " -> " + shipment.getStatus() + ".");
    }

    private void trackShipment() {
        System.out.println();
        System.out.println("--- Track a shipment ---");
        Shipment shipment = postOffice.findShipment(readLine("Tracking number: "));
        System.out.println(LINE);
        System.out.println("Tracking number : " + shipment.getTrackingNumber());
        System.out.println("Type            : " + shipment.getTypeName() + " (" + shipment.getDetails() + ")");
        System.out.println("Sender          : " + shipment.getSender().getName()
                + ", " + shipment.getSender().getAddress());
        System.out.println("Receiver        : " + shipment.getReceiver().getName()
                + ", " + shipment.getReceiver().getAddress());
        System.out.println("Service         : " + shipment.getServiceLevel()
                + " (about " + shipment.getServiceLevel().getEstimatedDays() + " day(s))");
        System.out.println("Price           : " + money(shipment.calculatePrice()));
        System.out.println("Courier         : "
                + (shipment.getCourier() == null ? "not assigned yet" : shipment.getCourier().toString()));
        System.out.println("Registered      : " + shipment.getRegistrationDate());
        System.out.println("Expected by     : " + shipment.getEstimatedDeliveryDate());
        System.out.println("STATUS          : " + shipment.getStatus());
        System.out.println(LINE);
    }

    private void listShipments() {
        System.out.println();
        System.out.println("--- All shipments ---");
        List<Shipment> shipments = postOffice.getAllShipments();
        if (shipments.isEmpty()) {
            System.out.println("No shipments registered yet.");
            return;
        }
        System.out.println(String.format("%-9s %-7s %-16s %-16s %-10s %-17s %s",
                "Tracking", "Type", "From", "To", "Service", "Status", "Price"));
        for (Shipment shipment : shipments) {
            System.out.println(String.format("%-9s %-7s %-16s %-16s %-10s %-17s %s",
                    shipment.getTrackingNumber(), shipment.getTypeName(),
                    fit(shipment.getSender().getName(), 16), fit(shipment.getReceiver().getName(), 16),
                    shipment.getServiceLevel(), shipment.getStatus(),
                    money(shipment.calculatePrice())));
        }
        System.out.println("Total: " + shipments.size() + " shipment(s).");
    }

    private void listCouriers() {
        System.out.println();
        System.out.println("--- Couriers ---");
        List<Courier> couriers = postOffice.getCouriers();
        if (couriers.isEmpty()) {
            System.out.println("No couriers yet.");
            return;
        }
        printCourierTable(couriers);
    }

    private void printCourierTable(List<Courier> couriers) {
        System.out.println(String.format("%-4s %-6s %-18s %-9s %-8s %s",
                "No.", "ID", "Name", "On duty", "Active", "Available"));
        for (int i = 0; i < couriers.size(); i++) {
            Courier c = couriers.get(i);
            System.out.println(String.format("%-4d %-6s %-18s %-9s %-8s %s",
                    i + 1, c.getCourierId(), fit(c.getName(), 18), c.isOnDuty() ? "yes" : "no",
                    c.getActiveShipments() + "/" + Courier.MAX_ACTIVE_SHIPMENTS,
                    c.isAvailable() ? "yes" : "no"));
        }
    }

    private void listCustomers() {
        System.out.println();
        System.out.println("--- Customers ---");
        List<Customer> customers = postOffice.getCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers yet.");
            return;
        }
        printCustomerList(customers);
    }

    private void printCustomerList(List<Customer> customers) {
        for (int i = 0; i < customers.size(); i++) {
            Customer c = customers.get(i);
            System.out.println(String.format("%2d. %-16s %s", i + 1, c.getName(),
                    c.getAddress().getCity() + ", " + c.getAddress().getCountry()));
        }
    }

    private void addCustomer() {
        System.out.println();
        System.out.println("--- Add a customer ---");
        String name = readLine("Full name: ");
        String phone = readLine("Phone: ");
        String email = readLine("Email: ");
        String street = readLine("Street and number: ");
        String city = readLine("City: ");
        String postalCode = readLine("Postal code: ");
        String country = readLine("Country: ");

        Customer customer = new Customer(name, phone, email,
                new Address(street, city, postalCode, country));
        postOffice.addCustomer(customer);
        System.out.println("Customer " + customer.getName() + " added.");
    }

    private void addCourier() {
        System.out.println();
        System.out.println("--- Add a courier ---");
        String id = readLine("Courier ID (e.g. C04): ");
        String name = readLine("Courier name: ");
        Courier courier = new Courier(id, name);
        postOffice.addCourier(courier);
        System.out.println("Courier " + courier + " added.");
    }

    private void revenueReport() {
        System.out.println();
        System.out.println("--- Revenue report ---");
        System.out.println("Shipments registered : " + postOffice.getShipmentCount());
        System.out.println("Letter revenue       : " + money(postOffice.getRevenueByType("Letter")));
        System.out.println("Parcel revenue       : " + money(postOffice.getRevenueByType("Parcel")));
        System.out.println("Total revenue        : " + money(postOffice.getTotalRevenue()));
        System.out.println();
        System.out.println("Shipments by status:");
        for (ShipmentStatus status : ShipmentStatus.values()) {
            System.out.println(String.format("  %-17s %d", status,
                    postOffice.getShipmentsByStatus(status).size()));
        }
    }

    // =====================================================================
    // Choosing from lists
    // =====================================================================

    private Customer chooseCustomer(String role) {
        List<Customer> customers = postOffice.getCustomers();
        if (customers.isEmpty()) {
            throw new IllegalStateException("There are no customers yet. Add one first (option 10).");
        }
        System.out.println(role + " - choose a customer:");
        printCustomerList(customers);
        int number = readIntInRange(role + " number (1-" + customers.size() + "): ",
                1, customers.size());
        return customers.get(number - 1);
    }

    private ServiceLevel chooseServiceLevel() {
        ServiceLevel[] levels = ServiceLevel.values();
        System.out.println("Service level:");
        for (int i = 0; i < levels.length; i++) {
            System.out.println(String.format(Locale.US, "  %d. %-10s (price x%.2f, about %d day(s))",
                    i + 1, levels[i].getLabel(), levels[i].getPriceMultiplier(),
                    levels[i].getEstimatedDays()));
        }
        int number = readIntInRange("Choose service level (1-" + levels.length + "): ",
                1, levels.length);
        return levels[number - 1];
    }

    // =====================================================================
    // Safe input helpers: always nextLine(), then convert; ask again on bad input
    // =====================================================================

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new InputClosedException();
        }
        return scanner.nextLine();
    }

    private int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt).trim();
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("'" + text + "' is not a whole number. Please try again.");
            }
        }
    }

    private int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            String text = readLine(prompt).trim();
            try {
                double value = Double.parseDouble(text.replace(',', '.'));
                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    throw new NumberFormatException();
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("'" + text + "' is not a valid number. Please try again.");
            }
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            String text = readLine(prompt).trim().toLowerCase();
            if (text.equals("y") || text.equals("yes")) {
                return true;
            }
            if (text.equals("n") || text.equals("no")) {
                return false;
            }
            System.out.println("Please answer y or n.");
        }
    }

    // =====================================================================
    // Formatting helpers
    // =====================================================================

    private static String money(double amount) {
        return String.format(Locale.US, "%.2f EUR", amount);
    }

    private static String fit(String text, int width) {
        return text.length() <= width ? text : text.substring(0, width - 1) + ".";
    }
}