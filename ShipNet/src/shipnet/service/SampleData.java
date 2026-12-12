package shipnet.service;

import shipnet.enums.ServiceLevel;
import shipnet.enums.ShipmentStatus;
import shipnet.model.Address;
import shipnet.model.Courier;
import shipnet.model.Customer;
import shipnet.model.Shipment;

/**
 * Fills a PostOffice with invented demo data so the menu has something to show
 * as soon as the program starts. All people and addresses are fictional.
 */
public final class SampleData {

    private SampleData() {
    }

    public static void populate(PostOffice office) {
        Customer elira = new Customer("Elira Hoxha", "+355 69 123 4567", "elira.hoxha@example.com",
                new Address("Rruga Kole Idromeno 12", "Shkoder", "4001", "Albania"));
        Customer arben = new Customer("Arben Dervishi", "+355 68 234 5678", "arben.d@example.com",
                new Address("Bulevardi Zogu I 45", "Tirana", "1001", "Albania"));
        Customer marta = new Customer("Marta Rossi", "+39 06 1234 5678", "marta.rossi@example.com",
                new Address("Via Roma 10", "Rome", "00184", "Italy"));
        Customer luca = new Customer("Luca Meier", "+41 44 123 45 67", "luca.meier@example.com",
                new Address("Bahnhofstrasse 5", "Zurich", "8001", "Switzerland"));
        Customer sara = new Customer("Sara Kelmendi", "+355 67 345 6789", "sara.k@example.com",
                new Address("Rruga e Durresit 8", "Tirana", "1019", "Albania"));
        office.addCustomer(elira);
        office.addCustomer(arben);
        office.addCustomer(marta);
        office.addCustomer(luca);
        office.addCustomer(sara);

        Courier besnik = new Courier("C01", "Besnik Gjoni");
        Courier drita = new Courier("C02", "Drita Leka");
        Courier ilir = new Courier("C03", "Ilir Marku");
        ilir.setOnDuty(false); // lets the demo show an unavailable courier
        office.addCourier(besnik);
        office.addCourier(drita);
        office.addCourier(ilir);

        // SN000001: letter, only registered
        office.registerLetter(elira, arben, ServiceLevel.STANDARD, 45, false);

        // SN000002: parcel, in transit with courier C01
        Shipment inTransit = office.registerParcel(arben, marta, ServiceLevel.EXPRESS,
                2.5, 40, 30, 20, true);
        office.assignCourier(inTransit.getTrackingNumber(), "C01");
        office.updateStatus(inTransit.getTrackingNumber(), ShipmentStatus.IN_TRANSIT);

        // SN000003: parcel, delivered by courier C02
        Shipment delivered = office.registerParcel(sara, luca, ServiceLevel.OVERNIGHT,
                1.2, 25, 20, 10, false);
        office.assignCourier(delivered.getTrackingNumber(), "C02");
        office.updateStatus(delivered.getTrackingNumber(), ShipmentStatus.IN_TRANSIT);
        office.updateStatus(delivered.getTrackingNumber(), ShipmentStatus.OUT_FOR_DELIVERY);
        office.updateStatus(delivered.getTrackingNumber(), ShipmentStatus.DELIVERED);

        // SN000004: certified letter, returned to the sender
        Shipment returned = office.registerLetter(marta, elira, ServiceLevel.EXPRESS, 120, true);
        office.assignCourier(returned.getTrackingNumber(), "C02");
        office.updateStatus(returned.getTrackingNumber(), ShipmentStatus.IN_TRANSIT);
        office.updateStatus(returned.getTrackingNumber(), ShipmentStatus.RETURNED);

        // SN000005: large parcel, only registered
        office.registerParcel(luca, sara, ServiceLevel.STANDARD, 8.0, 60, 40, 40, false);
    }
}