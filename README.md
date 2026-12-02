
# Project card

## Team

**Team name:** Parcel Pointers

| Name | GitHub username |
|------|-----------------|
| Morena | [Add GitHub username] |
| Melisa | [Add GitHub username] |

**Repository:** https://github.com/morenaa751-dotcom/ShipNet

## The idea

**What the program does, in two sentences:**

ShipNet is a postal management system developed in Java that allows post office clerks to register letters and parcels, calculate delivery prices, update shipment statuses and track shipments. It manages shipment information and provides a simple way to monitor deliveries until they reach their destination.

**Who uses it, and what they want to get done:**

Post office clerks use the program to register shipments, calculate their prices, update delivery statuses, track shipments using tracking numbers and view all registered shipments.

## Classes

| Class | What it is responsible for, in one sentence |
|-------|---------------------------------------------|
| `Shipment` (abstract) | Stores common shipment information, including tracking number, sender, recipient, weight and status. |
| `PostOffice` | Manages the shipment list and handles shipment registration, status updates and tracking. |
| `Letter` | Extends Shipment and calculates the price based on weight and registered-mail fee. |
| `Parcel` | Extends Shipment and calculates the price based on weight, size and fragile surcharge. |
| `Customer` | Stores customer information, including name, address and phone number. |

## Relationships

- **Hierarchy:** Abstract class `Shipment` with subclasses `Letter` and `Parcel`. The method each subclass does differently: `calculatePrice()`. Letter calculates its price using weight and a registered-mail fee, while Parcel considers weight, size and a fragile surcharge.

- **Owns a list:** `PostOffice` holds a list of `Shipment` objects and is the only class that adds, removes or updates items in that list.

- **Enum:** `ServiceLevel` with the constants `STANDARD`, `EXPRESS` and `OVERNIGHT`, each carrying a price multiplier and estimated delivery days.

- **Enum:** `ShipmentStatus` with the constants `REGISTERED`, `IN_TRANSIT`, `OUT_FOR_DELIVERY`, `DELIVERED` and `RETURNED`, each carrying a display label.

## Menu

1. Register a shipment (letter or parcel).
2. Show the price of a shipment.
3. Update a shipment's status.
4. Track a shipment using its tracking number.
5. List all shipments or filter them by status.

## Sprint 2

The program will be extended to save all registered shipments to a file and load them automatically when the program starts.

## Who builds what first

| Member | The part they build first |
|--------|---------------------------|
| Morena | `Customer`, `PostOffice` and `ShipmentStatus`. |
| Melisa | `Shipment` (abstract), `Letter`, `Parcel` and `ServiceLevel`. |
