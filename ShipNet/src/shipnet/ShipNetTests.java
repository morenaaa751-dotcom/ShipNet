package shipnet;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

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
 * Plain-Java test runner (no JUnit needed). Run the main method;
 * it prints PASS/FAIL for each scenario from the project brief (section 9).
 */
public class ShipNetTests {

    private static int passed = 0;
    private static int failed = 0;

    private interface Action {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        PostOffice office = new PostOffice("Test Office");
        Customer anna = new Customer("Anna Test", "+355 69 000 0001", "anna@example.com",
                new Address("Main Street 1", "Tirana", "1001", "Albania"));
        Customer ben = new Customer("Ben Test", "+355 69 000 0002", "ben@example.com",
                new Address("Side Road 2", "Shkoder", "4001", "Albania"));
        office.addCustomer(anna);
        office.addCustomer(ben);
        Courier c1 = new Courier("T1", "Courier One");
        Courier off = new Courier("T2", "Courier Off");
        off.setOnDuty(false);
        office.addCourier(c1);
        office.addCourier(off);

        // 1. register valid letter and parcel
        Letter letter = office.registerLetter(anna, ben, ServiceLevel.STANDARD, 20, false);
        Parcel parcel = office.registerParcel(ben, anna, ServiceLevel.EXPRESS, 2.0, 10, 10, 10, true);
        check("Register valid letter and parcel", office.getShipmentCount() == 2
                && letter.getTrackingNumber().equals("SN000001")
                && parcel.getTrackingNumber().equals("SN000002"));

        // 2. prices
        check("Letter 20 g standard = 1.00", letter.calculatePrice() == 1.00);
        check("Letter 120 g certified express = (1+1.00+2)*1.5 = 6.00",
                new Letter("X1", anna, ben, ServiceLevel.EXPRESS, 120, true).calculatePrice() == 6.00);
        check("Parcel 2 kg fragile express = (4+3.6+3)*1.5 = 15.90", parcel.calculatePrice() == 15.90);
        check("Parcel uses volumetric weight when larger",
                new Parcel("X2", anna, ben, ServiceLevel.STANDARD, 1.0, 50, 50, 50, false)
                        .getChargeableWeightKg() == 25.0);
        for (ServiceLevel level : ServiceLevel.values()) {
            check("Price grows with service level " + level,
                    parcel.calculatePriceFor(level) == Math.round(parcel.calculateBasePrice()
                            * level.getPriceMultiplier() * 100.0) / 100.0);
        }

        // polymorphic loop over List<Shipment>
        List<Shipment> list = new ArrayList<>();
        list.add(letter);
        list.add(parcel);
        double sum = 0;
        for (Shipment s : list) {
            sum += s.calculatePrice();
        }
        check("Polymorphic loop total equals revenue", Math.abs(sum - office.getTotalRevenue()) < 0.001);

        // 3. tracking
        check("Find existing tracking number (case-insensitive)",
                office.findShipment("sn000001") == letter);
        expectException("Unknown tracking number throws NoSuchElementException",
                NoSuchElementException.class, () -> office.findShipment("NOPE"));

        // 4. courier assignment
        office.assignCourier("SN000001", "T1");
        check("Assign available courier", letter.getCourier() == c1 && c1.getActiveShipments() == 1);
        expectException("Unavailable courier is rejected", IllegalStateException.class,
                () -> office.assignCourier("SN000002", "T2"));
        expectException("Second courier on same shipment is rejected", IllegalStateException.class,
                () -> office.assignCourier("SN000001", "T1"));
        expectException("Unknown courier ID", NoSuchElementException.class,
                () -> office.assignCourier("SN000002", "ZZZ"));

        // 5. status updates
        expectException("IN_TRANSIT without courier is rejected", IllegalStateException.class,
                () -> office.updateStatus("SN000002", ShipmentStatus.IN_TRANSIT));
        office.updateStatus("SN000001", ShipmentStatus.IN_TRANSIT);
        office.updateStatus("SN000001", ShipmentStatus.OUT_FOR_DELIVERY);
        office.updateStatus("SN000001", ShipmentStatus.DELIVERED);
        check("Valid status chain ends DELIVERED and frees courier",
                letter.getStatus() == ShipmentStatus.DELIVERED && c1.getActiveShipments() == 0);
        expectException("Invalid status change DELIVERED -> IN_TRANSIT", IllegalStateException.class,
                () -> office.updateStatus("SN000001", ShipmentStatus.IN_TRANSIT));
        expectException("REGISTERED -> DELIVERED skips steps", IllegalStateException.class,
                () -> office.updateStatus("SN000002", ShipmentStatus.DELIVERED));

        // 6. invalid data
        expectException("Missing sender", IllegalArgumentException.class,
                () -> office.registerLetter(null, ben, ServiceLevel.STANDARD, 10, false));
        expectException("Sender not a registered customer", IllegalArgumentException.class,
                () -> office.registerLetter(new Customer("Ghost", "+355 69 111 1111", "g@example.com",
                        new Address("A 1", "B", "1", "C")), ben, ServiceLevel.STANDARD, 10, false));
        expectException("Sender equals receiver", IllegalArgumentException.class,
                () -> office.registerLetter(anna, anna, ServiceLevel.STANDARD, 10, false));
        expectException("Letter weight 0", IllegalArgumentException.class,
                () -> office.registerLetter(anna, ben, ServiceLevel.STANDARD, 0, false));
        expectException("Parcel weight negative", IllegalArgumentException.class,
                () -> office.registerParcel(anna, ben, ServiceLevel.STANDARD, -1, 10, 10, 10, false));
        expectException("Parcel weight NaN", IllegalArgumentException.class,
                () -> office.registerParcel(anna, ben, ServiceLevel.STANDARD, Double.NaN, 10, 10, 10, false));
        expectException("Parcel dimension 0", IllegalArgumentException.class,
                () -> office.registerParcel(anna, ben, ServiceLevel.STANDARD, 1, 0, 10, 10, false));
        expectException("Missing service level", IllegalArgumentException.class,
                () -> office.registerLetter(anna, ben, null, 10, false));
        expectException("Bad email", IllegalArgumentException.class,
                () -> new Customer("X", "+355 69 123 4567", "not-an-email",
                        new Address("A", "B", "1", "C")));
        expectException("Bad phone setter", IllegalArgumentException.class, () -> anna.setPhone("abc"));
        expectException("Empty address field", IllegalArgumentException.class,
                () -> new Address(" ", "B", "1", "C"));
        expectException("Duplicate courier ID", IllegalArgumentException.class,
                () -> office.addCourier(new Courier("t1", "Clone")));
        check("Failed registrations did not use tracking numbers",
                office.registerLetter(anna, ben, ServiceLevel.STANDARD, 10, false)
                        .getTrackingNumber().equals("SN000003"));

        // 7. encapsulation and equals/hashCode
        List<Shipment> copy = office.getAllShipments();
        copy.clear();
        check("getAllShipments returns a defensive copy", office.getShipmentCount() == 3);
        Letter same = new Letter("SN000001", anna, ben, ServiceLevel.OVERNIGHT, 99, true);
        check("equals/hashCode use tracking number only",
                same.equals(letter) && same.hashCode() == letter.hashCode()
                        && !letter.equals(parcel));
        check("Enum constants carry values",
                ServiceLevel.OVERNIGHT.getPriceMultiplier() == 2.5
                        && ServiceLevel.OVERNIGHT.getEstimatedDays() == 1);

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    private static void expectException(String name, Class<? extends Exception> type, Action action) {
        try {
            action.run();
            check(name + " (no exception thrown)", false);
        } catch (Exception e) {
            check(name, type.isInstance(e));
        }
    }
}