package shipnet.model;

import shipnet.service.ShipmentStatus;

public abstract class Shipment {

    private final String trackingNumber;
    private final Customer sender;
    private final Customer recipient;
    private final double weight; // kg
    private final ServiceLevel serviceLevel;
    private ShipmentStatus status = ShipmentStatus.REGISTERED;

    protected Shipment(String trackingNumber, Customer sender, Customer recipient,
                       double weight, ServiceLevel serviceLevel) {
        if (trackingNumber == null || trackingNumber.isBlank()) {
            throw new IllegalArgumentException("Tracking number cannot be empty.");
        }
        if (sender == null || recipient == null || serviceLevel == null) {
            throw new IllegalArgumentException("Sender, recipient and service are required.");
        }
        if (!Double.isFinite(weight) || weight <= 0) {
            throw new IllegalArgumentException("Weight must be positive.");
        }
        this.trackingNumber = trackingNumber;
        this.sender = sender;
        this.recipient = recipient;
        this.weight = weight;
        this.serviceLevel = serviceLevel;
    }

    public abstract double calculatePrice(); // Letter and Parcel write this

    public String getTrackingNumber() { return trackingNumber; }
    public Customer getSender() { return sender; }
    public Customer getRecipient() { return recipient; }
    public double getWeight() { return weight; }
    public ServiceLevel getServiceLevel() { return serviceLevel; }
    public ShipmentStatus getStatus() { return status; }

    public void updateStatus(ShipmentStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status is required.");
        }
        this.status = status;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Shipment)) return false;
        return trackingNumber.equals(((Shipment) other).trackingNumber);
    }

    @Override
    public int hashCode() {
        return trackingNumber.hashCode();
    }
}