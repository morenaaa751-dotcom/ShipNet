package shipnet.service;

import java.util.ArrayList;
import java.util.List;

import shipnet.model.Courier;
import shipnet.model.Shipment;

public class PostOffice<Customer> {

    private final List<Shipment> shipments = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<Courier> couriers = new ArrayList<>();

    public boolean addCustomer(Customer customer) {
        if (customer == null || findCustomer(customer.getId()) != null) {
            return false;
        }
        customers.add(customer);
        return true;
    }

    public Customer findCustomer(String id) {
        for (Customer customer : customers) {
            if (customer.getId().equals(id)) {
                return customer;
            }
        }
        return null;
    }

    public boolean addCourier(Courier courier) {
        if (courier == null || couriers.contains(courier)) {
            return false;
        }
        couriers.add(courier);
        return true;
    }

    public boolean registerShipment(Shipment shipment) {
        // contains() uses Shipment.equals, so tracking numbers stay unique
        if (shipment == null || shipments.contains(shipment)) {
            return false;
        }
        shipments.add(shipment);
        return true;
    }

    public Shipment findShipment(String trackingNumber) {
        for (Shipment shipment : shipments) {
            if (shipment.getTrackingNumber().equals(trackingNumber)) {
                return shipment;
            }
        }
        return null;
    }

    public boolean removeShipment(String trackingNumber) {
        Shipment shipment = findShipment(trackingNumber);
        if (shipment == null) {
            return false;
        }
        return shipments.remove(shipment);
    }

    public boolean updateStatus(String trackingNumber, ShipmentStatus status) {
        Shipment shipment = findShipment(trackingNumber);
        if (shipment == null || status == null) {
            return false;
        }
        shipment.updateStatus(status);
        return true;
    }

    public List<Shipment> getShipments() {
        return new ArrayList<>(shipments); // a copy, not the real list
    }

    public List<Shipment> filterByStatus(ShipmentStatus status) {
        List<Shipment> result = new ArrayList<>();
        for (Shipment shipment : shipments) {
            if (shipment.getStatus() == status) {
                result.add(shipment);
            }
        }
        return result;
    }

    public double getTotalPrice() {
        double total = 0;
        for (Shipment shipment : shipments) {
            total += shipment.calculatePrice(); // Letter or Parcel version
        }
        return total;
    }
}