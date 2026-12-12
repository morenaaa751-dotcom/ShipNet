package shipnet.service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import shipnet.enums.ServiceLevel;
import shipnet.enums.ShipmentStatus;
import shipnet.model.Courier;
import shipnet.model.Customer;
import shipnet.model.Letter;
import shipnet.model.Parcel;
import shipnet.model.Shipment;

/**
 * Coordinates the company: it owns the lists of customers, couriers and
 * shipments and never hands out those lists directly (only copies).
 * It contains business logic only: no input reading and no console output.
 */
public class PostOffice {

    private final String name;
    private final List<Customer> customers = new ArrayList<>();
    private final List<Courier> couriers = new ArrayList<>();
    private final List<Shipment> shipments = new ArrayList<>();
    private int nextTrackingNumber = 1;

    public PostOffice(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Post office name must not be empty.");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    // ----- customers and couriers -----

    public void addCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer is required.");
        }
        customers.add(customer);
    }

    public void addCourier(Courier courier) {
        if (courier == null) {
            throw new IllegalArgumentException("Courier is required.");
        }
        for (Courier existing : couriers) {
            if (existing.getCourierId().equals(courier.getCourierId())) {
                throw new IllegalArgumentException(
                        "A courier with ID " + courier.getCourierId() + " already exists.");
            }
        }
        couriers.add(courier);
    }

    /** Returns a copy, so callers cannot change the internal list. */
    public List<Customer> getCustomers() {
        return new ArrayList<>(customers);
    }

    public List<Courier> getCouriers() {
        return new ArrayList<>(couriers);
    }

    public List<Courier> getAvailableCouriers() {
        List<Courier> result = new ArrayList<>();
        for (Courier courier : couriers) {
            if (courier.isAvailable()) {
                result.add(courier);
            }
        }
        return result;
    }

    // ----- registering shipments -----

    public Letter registerLetter(Customer sender, Customer receiver, ServiceLevel serviceLevel,
                                 int weightGrams, boolean certified) {
        requireKnownCustomer(sender, "Sender");
        requireKnownCustomer(receiver, "Receiver");
        Letter letter = new Letter(generateTrackingNumber(), sender, receiver, serviceLevel,
                weightGrams, certified);
        shipments.add(letter);
        nextTrackingNumber++; // only used up when registration succeeded
        return letter;
    }

    public Parcel registerParcel(Customer sender, Customer receiver, ServiceLevel serviceLevel,
                                 double weightKg, int lengthCm, int widthCm, int heightCm,
                                 boolean fragile) {
        requireKnownCustomer(sender, "Sender");
        requireKnownCustomer(receiver, "Receiver");
        Parcel parcel = new Parcel(generateTrackingNumber(), sender, receiver, serviceLevel,
                weightKg, lengthCm, widthCm, heightCm, fragile);
        shipments.add(parcel);
        nextTrackingNumber++;
        return parcel;
    }

    // ----- searching -----

    /** Finds a shipment by tracking number (case-insensitive) or throws NoSuchElementException. */
    public Shipment findShipment(String trackingNumber) {
        String wanted = trackingNumber == null ? "" : trackingNumber.trim();
        for (Shipment shipment : shipments) {
            if (shipment.getTrackingNumber().equalsIgnoreCase(wanted)) {
                return shipment;
            }
        }
        throw new NoSuchElementException("No shipment found with tracking number '" + wanted + "'.");
    }

    public Courier findCourier(String courierId) {
        String wanted = courierId == null ? "" : courierId.trim();
        for (Courier courier : couriers) {
            if (courier.getCourierId().equalsIgnoreCase(wanted)) {
                return courier;
            }
        }
        throw new NoSuchElementException("No courier found with ID '" + wanted + "'.");
    }

    // ----- operations delegated to the shipment / courier that own the data -----

    public void assignCourier(String trackingNumber, String courierId) {
        Shipment shipment = findShipment(trackingNumber);
        Courier courier = findCourier(courierId);
        shipment.assignCourier(courier);
    }

    public void updateStatus(String trackingNumber, ShipmentStatus newStatus) {
        findShipment(trackingNumber).updateStatus(newStatus);
    }

    // ----- reports -----

    public List<Shipment> getAllShipments() {
        return new ArrayList<>(shipments);
    }

    public List<Shipment> getShipmentsByStatus(ShipmentStatus status) {
        List<Shipment> result = new ArrayList<>();
        for (Shipment shipment : shipments) {
            if (shipment.getStatus() == status) {
                result.add(shipment);
            }
        }
        return result;
    }

    public int getShipmentCount() {
        return shipments.size();
    }

    /**
     * Polymorphic loop: the list holds Shipment objects, and calculatePrice()
     * runs the Letter or Parcel version without any instanceof check.
     */
    public double getTotalRevenue() {
        double total = 0;
        for (Shipment shipment : shipments) {
            total += shipment.calculatePrice();
        }
        return Math.round(total * 100.0) / 100.0;
    }

    /** Revenue of one shipment type, e.g. "Letter" or "Parcel". Again uses polymorphism. */
    public double getRevenueByType(String typeName) {
        double total = 0;
        for (Shipment shipment : shipments) {
            if (shipment.getTypeName().equals(typeName)) {
                total += shipment.calculatePrice();
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }

    // ----- private helpers -----

    private String generateTrackingNumber() {
        return String.format("SN%06d", nextTrackingNumber);
    }

    private void requireKnownCustomer(Customer customer, String role) {
        if (customer == null) {
            throw new IllegalArgumentException(role + " is required.");
        }
        if (!customers.contains(customer)) {
            throw new IllegalArgumentException(role + " is not a registered customer.");
        }
    }
}