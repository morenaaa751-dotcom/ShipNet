
# PROJECT CARD

## Team

**Team name:** NEX (Next step in technology)

| Name | GitHub username |
|------|-----------------|
| Morena | morenaaa751-dotcom|
| Melisa | Meli0122 |
| Helios |          |

**Repository:** https://github.com/morenaa751-dotcom/ShipNet

## The idea

**What the program does, in two sentences:**

ShipNet is a postal management system developed in Java that allows post office clerks to register letters and parcels, calculate delivery prices, update shipment statuses and track shipments. It manages shipment information and provides a simple way to monitor deliveries until they reach their destination.

**Who uses it, and what they want to get done:**

Post office clerks use the program to register shipments, calculate their prices, update delivery statuses, track shipments using tracking numbers and view all registered shipments.

## Classes

| Class | What it is responsible for |
|---|---|
| `Customer` | Stores customer information, such as ID, name, phone number and address. |
| `Address` | Stores the city, street and building number of a customer or shipment. |
| `Courier` | Stores courier information and manages their availability for deliveries. |
| `Shipment` (abstract) | Stores common shipment details, such as tracking number, sender, recipient, weight and delivery status. |
| `Letter` | Extends Shipment and calculates the delivery price for letters based on their weight and registered-mail fee. |
| `Parcel` | Extends Shipment and calculates the delivery price for parcels based on their weight, size and fragile-package fee. |
| `PostOffice` | Manages customers, couriers and shipments, including registration, tracking and status updates. |
| `ConsoleMenu` | Displays the program menu and allows employees to choose different operations. |
| `Main` | Starts the program and connects the main system components. |
| `ShipmentStatus` (enum) | Defines the possible shipment statuses, such as registered, in transit, out for delivery and delivered. |

## Relationships

- **Inheritance:** Abstract class `Shipment` has two subclasses, `Letter` and `Parcel`. Both implement `calculatePrice()` differently. Letter calculates its price based on weight and a registered-mail fee, while Parcel considers weight, size and a fragile-package surcharge.

- **Ownership:** `PostOffice` holds a list of `Shipment` objects and is responsible for adding, removing and updating shipments in that list.

- **Enum – `ServiceLevel`:** Defines the available delivery services: `STANDARD`, `EXPRESS` and `OVERNIGHT`. Each service has a price multiplier and estimated delivery time in days.

- **Enum – `ShipmentStatus`:** Defines the possible shipment statuses: `REGISTERED`, `IN_TRANSIT`, `OUT_FOR_DELIVERY`, `DELIVERED` and `RETURNED`. Each status has a display label.

## Menu

1. Register a shipment (letter or parcel).
2. Show the price of a shipment.
3. Update a shipment's status.
4. Track a shipment using its tracking number.
5. List all shipments or filter them by status.

## Sprint 2

The program will allow employees to register customers and shipments, assign couriers, calculate delivery prices and update shipment statuses.

## Who builds what first

| Member | The part they build first |
|--------|---------------------------|
| Morena | `Customer`, `PostOffice`  |
| Melisa | `Shipment` (abstract), `Letter`, `Parcel`  |
| Helios | `ShipmentStatus`and `ServiceLevel`. |
## Class Diagram

```mermaid
classDiagram
    Shipment <|-- Letter
    Shipment <|-- Parcel
    PostOffice o-- Shipment
    PostOffice o-- Customer
    PostOffice o-- Courier
    Customer --> Address
    Shipment --> Customer : sender, recipient
    Shipment --> ShipmentStatus
    Shipment --> ServiceLevel
    ConsoleMenu --> PostOffice
    Main ..> PostOffice
    Main ..> ConsoleMenu

    class Customer {
        -String id
        -String name
        -String phone
        -Address address
        +getId() String
        +getName() String
        +setPhone(String phone) void
        +setAddress(Address address) void
    }
    class Address {
        -String city
        -String street
        -String buildingNumber
        +getCity() String
        +getStreet() String
        +getBuildingNumber() String
    }
    class Courier {
        -String id
        -String name
        -boolean available
        +getName() String
        +isAvailable() boolean
        +setAvailable(boolean available) void
    }
    class Shipment {
        <<abstract>>
        -String trackingNumber
        -Customer sender
        -Customer recipient
        -double weight
        -ServiceLevel serviceLevel
        -ShipmentStatus status
        +getTrackingNumber() String
        +getStatus() ShipmentStatus
        +updateStatus(ShipmentStatus status) void
        +calculatePrice()* double
        +equals(Object other) boolean
        +hashCode() int
    }
    class Letter {
        -boolean registered
        +isRegistered() boolean
        +calculatePrice() double
    }
    class Parcel {
        -double size
        -boolean fragile
        +isFragile() boolean
        +calculatePrice() double
    }
    class PostOffice {
        -List~Shipment~ shipments
        -List~Customer~ customers
        -List~Courier~ couriers
        +addCustomer(Customer customer) void
        +addCourier(Courier courier) void
        +registerShipment(Shipment shipment) void
        +findShipment(String trackingNumber) Shipment
        +updateStatus(String trackingNumber, ShipmentStatus status) boolean
        +getShipments() List~Shipment~
        +filterByStatus(ShipmentStatus status) List~Shipment~
    }
    class ConsoleMenu {
        -PostOffice postOffice
        -Scanner scanner
        +start() void
        -registerShipment() void
        -showPrice() void
        -updateStatus() void
        -trackShipment() void
        -listShipments() void
    }
    class Main {
        +main(String[] args)$ void
    }
    class ShipmentStatus {
        <<enumeration>>
        REGISTERED
        IN_TRANSIT
        OUT_FOR_DELIVERY
        DELIVERED
        RETURNED
        -String label
        +getLabel() String
    }
    class ServiceLevel {
        <<enumeration>>
        STANDARD
        EXPRESS
        OVERNIGHT
        -double priceMultiplier
        -int deliveryDays
        +getPriceMultiplier() double
        +getDeliveryDays() int
    }
```
