# 🏨 Grand Azure Hotel Management System

A full-featured **JavaFX** desktop application for hotel management, built with **Maven**.

---

## 📁 Project Structure

```
HotelManagementSystem/
├── pom.xml                          ← Maven build file
├── src/
│   └── main/
│       └── java/com/hotel/
│           ├── MainApp.java              ← JavaFX Application entry point
│           ├── model/
│           │   ├── Room.java             ← Room entity (type, status, amenities)
│           │   ├── Guest.java            ← Guest entity
│           │   └── Booking.java          ← Booking entity with date/billing logic
│           ├── service/
│           │   └── HotelService.java     ← Business logic layer
│           ├── controller/
│           │   └── MainController.java   ← All UI screens & navigation
│           └── util/
│               └── FileStorage.java      ← Persistent file I/O (Java Serialization)
└── README.md
```

---

## ✅ Features

### Core (Lab 9)
| Feature | Details |
|---|---|
| **Add Room** | Room number, type (Single/Double/Suite/Deluxe), floor, price, amenities |
| **View Rooms** | Filterable table with status, type, amenities |
| **Book Room** | Guest details + room + check-in/out dates + advance payment |
| **Check-In / Check-Out** | Status management with auto room release on checkout |

### Bonus (Full Marks)
| Feature | Details |
|---|---|
| **Persistent Storage** | Java Object Serialization saves rooms, bookings, guests to `~/HotelMS_Data/` |
| **Billing Management** | Invoice preview on screen + export to `.txt` file with GST calculation |
| **Maven Build** | `pom.xml` with `javafx-maven-plugin`, `maven-compiler-plugin` |
| **Rich UI/UX** | Dark luxury theme, sidebar nav, stat cards, pie chart, bar chart |
| **Multiple Screens** | Dashboard, Rooms, New Booking, Bookings, Check-In/Out, Billing, Guests |

---

## 🚀 How to Run

### Prerequisites
- Java 17+
- Maven 3.8+

### Steps
```bash
# 1. Navigate to project root
cd HotelManagementSystem

# 2. Build and run
mvn javafx:run

# OR compile then run
mvn clean package
java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -jar target/HotelManagementSystem-1.0.0.jar
```

---

## 📊 Screens

1. **Dashboard** — Stat cards (total/available/occupied rooms, revenue), pie chart, bar chart, recent bookings
2. **Room Management** — Add, edit, delete rooms; filter by type or status
3. **New Booking** — Full guest info form + room selector + date pickers + advance payment + auto total calculator
4. **Bookings List** — All bookings with color-coded status filter
5. **Check-In / Check-Out** — Quick dropdowns to check in confirmed bookings or check out and generate bill
6. **Billing** — Invoice preview + save to file + revenue summary with GST
7. **Guest Directory** — All registered guests table

---

## 💾 Data Persistence

All data is saved to `~/HotelMS_Data/` (your home directory):
- `rooms.dat` — All room records
- `bookings.dat` — All bookings
- `guests.dat` — All guest records
- `Bill_BKXXXXX.txt` — Text invoices generated on checkout

---

## 🎨 Design Highlights

- Dark luxury theme: Deep navy + crimson-gold accents
- Custom styled TableView, ComboBox, TextField, DatePicker
- Hover animations on nav buttons
- Color-coded booking status (yellow=confirmed, green=checked-in, grey=checked-out, red=cancelled)
- Charts: PieChart for room status, BarChart for room distribution
