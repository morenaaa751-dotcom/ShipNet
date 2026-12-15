
# **PROJECT CARD**

**Team name: NEX**

| Name | GitHub username |
|---|---|
| Morena Dokolli | [morenaaa751-dotcom](https://github.com/morenaaa751-dotcom) |
| Melisa Dashja | [Melii012](https://github.com/Melii012) |
| Helios | — |

**Repository:** (https://github.com/morenaaa751-dotcom/ShipNet)

---

## The Idea

**What the program does, in two sentences:**

ShipNet is a Java-based shipment management system that simulates the daily operations of a courier company. It allows employees to register customers and shipments, calculate delivery prices, assign couriers, update shipment statuses and track deliveries.

**Who uses it, and what they want to get done:**

Courier company employees or clerks use the system to organize customer information, register letters and parcels, manage deliveries and track shipments.

---

## Classes

| Class | What it is responsible for |
|---|---|
| `Address` | Stores customer address information. |
| `Customer` | Represents a person who can send or receive shipments. |
| `Courier` | Represents a delivery employee. |
| `Shipment` | Abstract parent class containing common shipment information and behavior. |
| `Letter` | Represents a letter and implements its own price calculation. |
| `Parcel` | Represents a parcel and implements its own price calculation. |
| `PostOffice` | Manages shipments and couriers, including registration, searching and assignments. |

---

## Relationships

- **Hierarchy:** Abstract class `Shipment` with subclasses `Letter` and `Parcel`.
  - Overridden method: `calculatePrice()`.

- **Owns a list:** `PostOffice` holds a `List<Shipment>` and a `List<Courier>`. It is responsible for managing these lists through its own methods.

- **Enum:** `ServiceLevel` with the constants `STANDARD`, `EXPRESS` and `OVERNIGHT`, each carrying a delivery price multiplier.

- **Additional enum:** `ShipmentStatus` with the constants `REGISTERED`, `IN_TRANSIT`, `OUT_FOR_DELIVERY`, `DELIVERED` and `RETURNED`.

---


## Menu

The program will provide the following actions:

1. Register a new shipment (Letter or Parcel).
2. Display all registered shipments.
3. Track a shipment using its tracking number.
4. Assign a courier to a shipment.
5. Update a shipment's delivery status.
6. Calculate and display shipment prices.
7. Exit the program.

---

## Sprint 2

The finished program will include more complete shipment management, improved validation and error handling, and additional functionality to make the system more practical and user-friendly.

---

## Who Builds What First

| Member | The part they build first |
|---|---|
| Morena Dokolli | `Customer`, `Address` and `Courier` classes |
| Melisa Dashja | `Shipment`, `Letter` and `Parcel`, `ShipmentStatus` classes |
| Helios | `PostOffice` and `ServiceLevel`  |

---
