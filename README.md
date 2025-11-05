# 💊 PharmaTrack

### Real-Time Pharmacy Stock Availability and Reservation System

**Built using Java Swing, JDBC, and MySQL**

---

## 📘 Overview

**PharmaTrack** is a desktop-based pharmacy management and medicine reservation system that allows users to **check real-time medicine availability**, **reserve medicines**, and **manage pharmacy inventory**.

It is designed using **Java Swing** for the user interface, **JDBC** for database connectivity, and **MySQL** for secure and reliable data storage.

---

## ⚙️ Key Features

### 👤 User Features

* **Login System** – Secure user authentication using MySQL database.
* **Medicine Search** – Users can search for available medicines across registered pharmacies.
* **Real-Time Availability** – Displays current stock quantity of each medicine.
* **Medicine Reservation** – Users can reserve medicines for pickup to avoid unavailability.
* **Profile Management** – Allows users to manage their account details.

### 🧾 Manager / Admin Features

* **Pharmacy Registration** – Managers can register new pharmacies into the system.
* **Add Medicine Stock** – Add and update medicine information (name, quantity, expiry, etc.).
* **Inventory Management** – View and modify current inventory levels.
* **Manager Setup** – Manage login details and pharmacy credentials.

---

## 🏗️ Project Structure

```
PharmaTrack/
│
├── app/
│   ├── DBUtil.java                  # Handles database connectivity (JDBC to MySQL)
│   └── PharmaTrackApp.java          # Main entry point for launching the application
│
├── components/
│   ├── GradientButton.java          # Custom styled Swing button with gradient effects
│   └── ThemedComponentFactory.java  # Factory for consistent UI themes and styling
│
├── data/
│   ├── AppModel.java                # Core data model connecting backend and UI
│   ├── InventoryManager.java        # Handles CRUD operations on medicine stock
│   ├── ManagerData.java             # Stores manager information and pharmacy details
│   └── Medicine.java                # Data class for medicine entities
│
└── views/
    ├── AppShellPanel.java           # Main shell or container panel
    ├── LoginPanel.java              # User/Manager login interface
    ├── ManagerSetupPanel.java       # Panel for manager setup and registration
    ├── MedicineSearchPanel.java     # UI for searching and viewing medicines
    ├── PharmacyRegistrationPanel.java # Register a new pharmacy
    ├── ProfilePanel.java            # User profile management interface
    └── ReservationPanel.java        # Reserve available medicines
```

---

## 🧩 System Workflow

1. **Login Phase:**

   * Users or managers log in using valid credentials.
   * The system validates the login using MySQL through `DBUtil.java`.

2. **User Role:**

   * After login, users can search for medicines, view available stock, and reserve required items.
   * Reservation details are stored in the database for pickup management.

3. **Manager Role:**

   * Managers can register their pharmacy using `PharmacyRegistrationPanel.java`.
   * They can add, update, or delete medicine records through `InventoryManager.java`.
   * Ensures that medicine availability is updated in real time for users.

4. **Database Interaction:**

   * All operations (login, search, add stock, reserve medicine) use JDBC queries handled by `DBUtil.java`.
   * Data persistence and integrity are maintained using MySQL.

---

## 🧠 Technologies Used

* **Programming Language:** Java
* **GUI Framework:** Java Swing
* **Database:** MySQL
* **Connectivity:** JDBC
* **IDE:** IntelliJ IDEA / NetBeans / Eclipse

---

## 🚀 How to Run

1. Clone or download the repository.
2. Import the project into your Java IDE.
3. Configure the MySQL database using the script in `DBUtil.java`.
4. Run `PharmaTrackApp.java` to start the application.

---

## 🧑‍💻 Future Enhancements

* Add user notification system for reservation confirmation.
* Include analytics for stock tracking and expiry alerts.
* Multi-pharmacy search and location-based results.

---

## 📄 License

This project is developed for educational and demonstration purposes.
Free to modify and extend with proper attribution.

---
